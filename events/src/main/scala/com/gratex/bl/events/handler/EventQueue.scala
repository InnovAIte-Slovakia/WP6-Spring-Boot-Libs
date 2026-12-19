package com.gratex.bl.events.handler

import com.gratex.bl.events.handler.scheduler.QueueMonitor.Executed
import com.gratex.bl.events.{AkkaEventService, CircuitBreaker, EventSystem}
import com.gratex.bl.observability.{ObservabilityProvider, ObservabilityUtils}
import com.gratex.bl.scope.ExecutionScopeRunnable
import org.slf4j.event.Level

import java.util
import java.util.PriorityQueue
import java.util.concurrent.atomic.AtomicInteger
//import com.gratex.opentracing.TracerX
import org.slf4j.LoggerFactory

object EventQueue extends Runnable{
  val log = LoggerFactory.getLogger(classOf[AkkaEventService])

  /** max parallel running threads */
  val cpu2x = 2 * Runtime.getRuntime.availableProcessors()

  /** z ineho pc sa moze poslat: freeLimitMax - queue.size  */
  val freeLimitMax = cpu2x * 4

  val lock = new Object
  val queue = new PriorityQueue[Event]((o1: Event, o2: Event) => {
    if (o1.realTime && !o2.realTime) -1
    else if (!o1.realTime && o2.realTime) 1
    else o1.created.compareTo(o2.created)
  })

  @volatile
  var runningCount:Option[AtomicInteger] = None

  @volatile
  var queueSize: Option[AtomicInteger] = None

  def register(mr: ObservabilityProvider) : Unit = {
    if(mr != null) {
      runningCount = Some(new AtomicInteger())
      queueSize = Some(new AtomicInteger())
    }
  }

  //val runningQueue = ConcurrentHashMap.newKeySet[Event]()

  def queued: Int = lock.synchronized {
    queue.size()
  }

  def queuedLog: String = {
    val sb = new StringBuilder()
    var n = 0
    lock.synchronized {
      val it = queue.iterator()
      while (it.hasNext) {
        val e = it.next()
        n += 1

        if (sb.nonEmpty) sb ++= ", "
        sb ++= e.toString
      }
    }
    "[" + n + "/" + running.get() + ":" + sb.toString() + "]"
  }

  /** remove all from scheduler */
  def removeScheduled():Unit={
    lock.synchronized {
      queue.removeIf(!_.realTime)
    }
    for(i <- queueSize) i.set(queued)
  }

  def add(e:Event):Unit={
    lock.synchronized {
      if (queue.add(e)){
        for(i <- queueSize) i.set(queued)
        run()
      }
    }
  }

  @volatile
  var circuitBreaker = new CircuitBreaker()

  def setCircuitBreaker(cb:CircuitBreaker):Unit={
    circuitBreaker = cb
  }

  val running = new AtomicInteger()

  def poll(active:Int):Option[(Event, CircuitBreaker.Test)] = lock.synchronized{
    val ar = queue.toArray(new Array[Event](0))
    util.Arrays.sort(ar, queue.comparator())

    var ret : Option[(Event, CircuitBreaker.Test)] = None
    var break = false

    val it = ar.iterator
    while (it.hasNext && !break) {
      val e = it.next()

      val res = circuitBreaker.test(active, e.ref)
      if(res == CircuitBreaker.Test.Accept || res == CircuitBreaker.Test.AcceptNext){
        if(queue.remove(e)){
          for(i <- queueSize) i.set(queued)
          ret = Some((e, res))
          break = true
        }
      }else if(res == CircuitBreaker.Test.SkipAll){
        break = true
      }
    }

    ret
  }

  def runningDecrement():Unit = {
    val c = running.decrementAndGet()
    for(i <- runningCount) i.set(c)
    if(c == 0 && queued > 0) run()
  }

  def runNext(): Unit = run()

  override def run():Unit={
    if(EventSystem.closing) return

    val cb = circuitBreaker

    val active = running.incrementAndGet()
    for(i <- runningCount) i.set(active)
    var e = poll(active - 1)
    if (e.isDefined){

      try {
        EventSystem.workerPool.get.submit(new Runnable {
          override def run(): Unit = {
            try {
              while (e.isDefined) {

                val eRef = e.get._1.ref
                //val eSink = e.get._1.sinkEventRef().map(_._2).orNull
                //runningQueue.add(e)

                try {
                  val wt = cb.waitDuration(eRef)
                  if (wt != null) {
                    new ExecutionScopeRunnable(() => {
                //      Metrics.span("sleep").addEvent(""+wt.toMillis)
                      Thread.sleep(wt.toMillis)
                    }).run()
                  }

                  EventExecutor(e.get._1)
                  cb.add(true, eRef, null)
                } catch {
                  case exc: Throwable =>
                    log.error("eventQueue:" + e + "=>" + exc.getMessage, exc)
                    cb.add(false, eRef, exc)
                }

                //runningQueue.remove(e)
                EventSystem.queueMonitor ! Executed(e.get._1)

                e = poll(running.get())
                if (e.isDefined && e.get._2 == CircuitBreaker.Test.AcceptNext) {
                  runNext()
                }

              }
            }finally {
              runningDecrement()
            }
          }
        })
      } catch {
        case exc: Throwable =>
          log.error("eventQueue submit:" + e + "=>" + exc.getMessage, exc)

          val eRef = e.get._1.ref
          //val eSink = e.get._1.sinkEventRef().map(_._2).orNull
          cb.add(false, eRef, exc)

          EventSystem.queueMonitor ! Executed(e.get._1)
          runningDecrement()
      }

    }else{ runningDecrement() }
  }

}
