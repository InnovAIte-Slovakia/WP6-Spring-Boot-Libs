package com.gratex.bl.events.ranges

import com.gratex.bl.events.EventSystem
import com.gratex.bl.events.EventSystem.{state, system}
import com.gratex.bl.events.cluster.ClusterState
import com.gratex.bl.events.cluster.ClusterState.*
import com.gratex.bl.events.log.LoggedActor
import com.gratex.bl.events.ranges.WorkRequestCoordinator.{CompletableFutureQueue, Interrupt, NodeTimeout, Timeout}
import com.gratex.bl.events.ranges.WorkRequestWorker.*
import com.gratex.bl.interfaces.cron.{BatchTimeoutException, CompletableFutureWithProgress, InterruptException, ProgressListener}
import com.gratex.bl.interfaces.ranges.Interval
import org.apache.pekko.actor.{ActorRef, ActorSelection, Address, PoisonPill, Props, ReceiveTimeout}

import java.util.concurrent.Callable
import java.util.concurrent.atomic.AtomicInteger
import java.util.function.Consumer
import java.{io, util}
import scala.collection.mutable
import scala.concurrent.duration.{Duration, FiniteDuration}
//import com.gratex.bl.monitor.StateImpl
import com.gratex.bl.scope.ExecutionScopeRunnable

import java.util.UUID
import scala.collection.mutable

class CompletableFutureWithProgressImpl[T <: Comparable[T]](pgSize:Int, noTreads:Int, weight:Int, hndlr:String, tid:String) extends CompletableFutureWithProgress[T]{
  val inQueue = new AtomicInteger()
  val doneCount = new AtomicInteger()

  @volatile
  var ref: Option[ActorRef] = None

  override def queued(): Int = inQueue.get()
  override def done(): Int = doneCount.get()

  @volatile
  var queueSize = 0

  override def size(): Int = queueSize
  override def pageSize(): Int = pgSize
  override def maxWeight(): Int = weight

  override def handler(): String = hndlr

  override def noOfTreads(): Int = noTreads

  override def id(): String = tid

  def onDone(o:Any):Unit = {
    doneCount.incrementAndGet()

    val l = onDoneListener.synchronized{
      onDoneListener.toArray(new Array[Consumer[Object]](0))
    }

    EventSystem.workerPool.get.submit(new ExecutionScopeRunnable(){
      override protected def doRun(): Unit = {
        for(i <- l) i.accept(o.asInstanceOf[AnyRef])
      }
    })

  }

  def init(stack: mutable.Stack[T]): Unit = {
    inQueue.set(stack.size)
    queueSize = stack.size

    val l = onDoneListener.synchronized {
      onDoneListener.toArray(new Array[ProgressListener[T]](0))
    }

    val al = java.util.Arrays.asList(stack.toArray[Comparable[_]].asInstanceOf[Array[T]] : _*)
    for(i <- l){
      i.init(al)
    }

  }

}

object WorkRequestCoordinator{
  case object Timeout
  case class NodeTimeout(adr:Address)

  import scala.concurrent.duration.*
  val timeout = 12.hour

  def apply[T <: Comparable[T]](data: java.lang.Iterable[_ <:T], noOfTreads:Int, duration:java.time.Duration, handler: String, params:io.Serializable)= {
    val tid = UUID.randomUUID()

    val pgSize = data match {
      case i: Interval[_] => i.pageSize()
      case _ => 1
    }

    val weight = data match {
      case i: Interval[_] => i.maxWeight()
      case _ => -1
    }

    val id = tid.toString
    val cf = new CompletableFutureQueue(handler, new CompletableFutureWithProgressImpl[T](pgSize, noOfTreads, weight, handler, id), tid)
    queued.synchronized {
      queued.add(cf)
    }

    import scala.concurrent.duration.*
    val to = if(duration == null) timeout else duration.toMillis.millis

    import scala.jdk.CollectionConverters.*

    val al = new util.ArrayList[T]()
    data.forEach( e => al.add(e) )

    var sqrt = Math.sqrt( al.size() ).toInt
    if(sqrt == 0) sqrt = 1

    val ints = new Array[ mutable.ArrayBuffer[T] ](sqrt)
    for(i <- 0 until sqrt) ints(i) = new mutable.ArrayBuffer[T](sqrt + 1)

    var i = 0
    al.forEach{ e =>
      ints(i).addOne(e)
      i += 1
      if(i == sqrt) i = 0
    }

    val dt = new mutable.Stack[T](al.size())
    for(j <- 0 until sqrt) dt.addAll(ints(j))

    val ref = EventSystem.system.actorOf(Props{ new WorkRequestCoordinator(dt, noOfTreads, weight, to, params, cf, id) })

    val delay = 60.seconds
    EventSystem.system.scheduler.scheduleAtFixedRate(delay, delay, ref, Tick)(EventSystem.system.dispatcher)

    cf.future.ref = Some( ref )
    cf.future
  }

  class CompletableFutureQueue[T <: Comparable[T]](val handler: String, val future:CompletableFutureWithProgressImpl[T], val id:UUID){

    def complete():Unit = {
      try {
        future.complete(null)
      }finally {
        remove(id)
      }
    }

    def completeExceptionally(t:Throwable):Unit = {
      try {
        future.completeExceptionally(t)
      }finally {
        remove(id)
      }
    }

  }

  val queued = new util.ArrayList[CompletableFutureQueue[_]]()

  def remove(uid:UUID):Unit = {
    import scala.jdk.CollectionConverters.*

    queued.synchronized {
      var ind:Option[Int] = None
      var i = 0

      for (j <- queued.asScala if ind.isEmpty) {
        if (j.id == uid) ind = Some(i)
        i += 1
      }

      for (k <- ind) queued.remove(k)
    }
  }

  def doStop(handler:String):Unit = {
    import scala.jdk.CollectionConverters.*
    var l:List[CompletableFutureQueue[_]] = Nil
    queued.synchronized {
      for (i <- queued.asScala if i.handler == handler) l = i :: l
    }
    if(l.nonEmpty) {
      for (i <- l) {
        val rf = i.future.ref
        for (a <- rf) a ! Interrupt( new InterruptException("Stopped") )
      }
      /* EventSystem.workerPool.submit(new ExecutionScopeRunnable() {
        override def doRun(): Unit = {
          for (i <- l){
            i.completeExceptionally(exc)
          }
        }
      }) */
    }
  }

  def stopAll(handler:String):Unit = {
    EventSystem.state ! StopAll(handler)
  }

  def list(): util.List[CompletableFutureWithProgress[_]] = {
    val l = new util.ArrayList[CompletableFutureWithProgress[_]]()

    import scala.jdk.CollectionConverters.*
    queued.synchronized {
      for(i <- queued.asScala) l.add(i.future)
    }
    l
  }

  case class Interrupt(data:InterruptException)
}

class WorkRequestCoordinator[T <: Comparable[T]](val stack:mutable.Stack[T], noOfTreads:Int, weight:Int, timeout:FiniteDuration, params:io.Serializable, cf:CompletableFutureQueue[T], tid:String) extends LoggedActor{
  context.setReceiveTimeout(timeout)
  var lastMessage = System.currentTimeMillis()

  // val stack = mutable.Stack[T](data:_*)
  var error: Option[InterruptException] = None

  override def preStart():Unit={
    super.preStart()
    WorkRequest.LOGGER.info("started "+cf.handler+"/"+tid+" "+params)
    cf.future.init(stack)

    EventSystem.state ! Members
  }

  val state = mutable.Map[Address, State]()

  class State(adr:Address){
    var ref:Option[ActorSelection] = None
    var done = false

    def created(n:String):Unit={
      val a = context.system.actorSelection(adr.toString + "/user/"+n)
      ref = Some(a)
      a ! Init(cf.handler, noOfTreads, weight, timeout, params, tid, adr)
    }

    def next():Unit={
      if (ref.isDefined) {
        val a = ref.get

        if (stack.isEmpty) {
          a ! Stop
          ref = None
        } else {
          a ! Enqueue(stack.pop())
          cf.future.inQueue.set(stack.size)
        }
      }
    }

  }

  def lookup(a:Address) = {
    val s = state.get(a)
    if(s.isDefined) s.get
    else{
      val ns = new State(a)
      state(a) = ns
      ns
    }
  }

  var first = true

  override def receive = traceReceive {
    case Members(members, _) =>
      if(first) {
        first = false

        for (m <- members) {
          state(m) = new State(m)
          val c = Create(classOf[WorkRequestWorker].getName, m)
          context.system.actorSelection(m.toString + "/user/" + ClusterState.name) ! c
        }
      }else {
        var n:List[Address] = Nil
        for(m <- state.keys if !members.contains(m) ) n = m :: n
        if(n.nonEmpty) self ! Interrupt( new InterruptException("missing member: "+n) )
      }

    case Created(nm, a) =>
      lastMessage = System.currentTimeMillis()

      lookup(a).created(nm)

    case Next(done: Option[Any], next:Boolean, adr:Address) =>
      lastMessage = System.currentTimeMillis()

      if(done.isDefined) {
        cf.future.onDone(done.get)
      }

      if(next){
        if (cf.future.isCancelled || cf.future.isCompletedExceptionally){
          if(stack.nonEmpty) {
            if(error.isEmpty) error = Some( new InterruptException("Canceled") )
            stack.clear()

            for (s <- state; a <- s._2.ref) {
              a ! Cancel
            }
          }
        }
        lookup(adr).next()
      }

//    case Complete =>

    case AllDone(adr) =>
      lastMessage = System.currentTimeMillis()

      lookup(adr).done = true
      if(state.values.forall(_.done)){
        EventSystem.workerPool.get.submit(new ExecutionScopeRunnable{
          override protected def doRun(): Unit = {
            if(error.isDefined) cf.completeExceptionally(error.get)
            else cf.complete()
          }
        })

        self ! PoisonPill
      }

      WorkRequest.LOGGER.info("completed "+cf.handler+"/"+tid+" "+params)

    case Interrupt(r) =>
      lastMessage = System.currentTimeMillis()

      if(error.isEmpty) error = Some(r)
      stack.clear()

      for (s <- state; a <- s._2.ref) {
        a ! Cancel
      }

    case Tick =>
      if(System.currentTimeMillis() - lastMessage > timeout.toMillis) {
        self ! PoisonPill
      }else{
        EventSystem.state ! Members
      }

    case NodeTimeout(adr) =>
      lookup(adr).ref = None
      self ! Timeout

    case Timeout => // after worker get ReceiveTimeout
      //lookup(sender().path.address).ref = None
      if(state.values.forall(_.ref.isEmpty)){
        try {
          EventSystem.workerPool.get.submit(new ExecutionScopeRunnable {
            override protected def doRun(): Unit = {
              cf.completeExceptionally(new BatchTimeoutException("Timeout"))
            }
          })
        }finally {
          self ! PoisonPill
        }
      }

    case ReceiveTimeout =>
      for(a <- state.values.flatMap(_.ref)) a ! Timeout
      try {
        EventSystem.workerPool.get.submit(new ExecutionScopeRunnable {
          override protected def doRun(): Unit = {
            cf.completeExceptionally(new BatchTimeoutException("ReceiveTimeout"))
          }
        })
      }finally {
        self ! PoisonPill
      }

  }

}
