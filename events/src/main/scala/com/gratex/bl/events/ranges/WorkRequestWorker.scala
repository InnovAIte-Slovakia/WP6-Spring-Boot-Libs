package com.gratex.bl.events.ranges

import com.gratex.bl.events.EventSystem
import com.gratex.bl.events.log.LoggedActor
import com.gratex.bl.events.ranges.WorkRequestCoordinator.{Interrupt, NodeTimeout, Timeout, timeout}
import com.gratex.bl.events.ranges.WorkRequestWorker.*
import com.gratex.bl.interfaces.cron.{InitBatchNode, InterruptException, Stoppable}
import com.gratex.bl.interfaces.ranges.{BatchCoordinator, Pause, WeightRange}
import com.gratex.bl.observability.ObservabilityUtils
import org.apache.pekko.actor.{ActorRef, Address, PoisonPill, ReceiveTimeout}

import java.io
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.locks.ReentrantLock
import java.util.function.Consumer
import scala.collection.mutable
//import com.gratex.opentracing.SpanX

import scala.concurrent.duration.Duration
//import com.gratex.bl.monitor.StateImpl
import com.gratex.bl.scope.ExecutionScopeRunnable
import com.gratex.bl.utils.Pair
import org.springframework.context.ApplicationContext
//import com.gratex.opentracing.TracerX
import com.gratex.bl.events.handler.EventQueue

import scala.concurrent.duration.*
import scala.util.control.NonFatal

object WorkRequestWorker{
  val cpu2 = 1.max(Runtime.getRuntime.availableProcessors() * 2)

  @volatile
  var appCtx: Option[ApplicationContext] = None

  def setApplicationContext(ac:ApplicationContext):Unit={
    appCtx = Some(ac)
  }

  case class Init(handler:String, noOfTreads:Int, maxWeight:Int, timeout:FiniteDuration, params:io.Serializable, tid:String, adr:Address)
  case class Enqueue(data:Any)
  //case object Complete
  case class Next(done: Option[Any], next:Boolean, adr:Address)
  case object Stop

  case object Cancel
  case class Done(data:Any, dataWeight:Int)
  case class AllDone(adr:Address)

  val workers = mutable.ListBuffer[WorkRequestWorker]()

  def state():java.util.List[java.util.Map[String, Object]] = {
    val res = new java.util.ArrayList[java.util.Map[String, Object]]()
    workers.synchronized {
      for(w <- workers){
        val e = new java.util.HashMap[String, Object]()
        res.add(e)
        val h = w.handler.get.getClass.getSimpleName
        e.put("handler", h.substring(0, 1).toLowerCase+h.substring(1) )
        e.put("activeThreads", w.getActiveTreads())
      }
    }
    res
  }

  def add(w:WorkRequestWorker): Unit = {
    workers.synchronized {
      workers.append(w)
    }
  }

  def remove(w: WorkRequestWorker): Unit = {
    workers.synchronized {
      val i = workers.indexOf(w)
      if(i != -1) workers.remove(i)
    }
  }

//  var test:Option[WorkRequestWorker] = None
}

class WorkRequestWorker extends LoggedActor{
//  WorkRequestWorker.test = Some(this)

  context.setReceiveTimeout(WorkRequestCoordinator.timeout)

  var handler:Option[Consumer[Any]] = None
  var params:Option[io.Serializable] = None

  var coordinator:Option[ActorRef] = None
  var selfAdr: Option[Address] = None
  var tid: String = null

  var running = 0
  var processed = 0

  var stopped = false

  var noOfTreads = WorkRequestWorker.cpu2
  var maxWeight = -1
  var currentWeight = 0

  var nm:Option[String] = None

  val lock = new ReentrantLock()
  val activeLock = new Object
  var lockedCount = 0
  var activeTreads = 0

  var timOut:Option[FiniteDuration] = None

  def getActiveTreads():java.lang.Integer = {
    activeLock.synchronized {
      activeTreads
    }
  }

  override def postStop(): Unit = {
    super.postStop()
    WorkRequestWorker.remove(this)
  }

  override def preStart(): Unit = {
    super.preStart()
    WorkRequestWorker.add(this)
  }

  override def receive = traceReceive {
    case Init(cls, noTh, weight, to, dt, td, a) =>

      selfAdr = Some(a)
      context.setReceiveTimeout(to)
      timOut = Some(to)

      if(noTh > 0){
        noOfTreads = noTh
//        if(weight > 0){
//          maxWeight = weight * noTh
//        }
      }

      tid = td
      val consumer = WorkRequestWorker.appCtx.get.getBean(cls).asInstanceOf[Consumer[Any]]
      consumer match {
        case i : InitBatchNode =>
          i.initBatchNode()
        case _ =>
      }

      handler = Some(consumer)
      coordinator = Some(sender())
      params = Option(dt)
      nm = Option(cls)
      next(None)

      log.info("noOfTreads["+tid+"] = "+noOfTreads)

    case Enqueue(data) =>
      processed += 1

      var weightTest = true
      var dataWeight = -1

      if(maxWeight > 0){
        data match{
          case r: WeightRange[_] =>
            dataWeight = r.weight()
            if(dataWeight > 0){
              if(currentWeight + dataWeight > maxWeight){
                weightTest = false
              }
            }
          case _ =>
        }
      }

      if( (!lock.isLocked) && ( running <= 1 || ( weightTest && EventQueue.circuitBreaker.memory() ) ) ){
        requested = false
        if(dataWeight > 0) {
          currentWeight += dataWeight
        }

        val dw = dataWeight
        val h = handler.get
        val a = self

        EventSystem.workerPool.get.submit(new TimeoutingRunnable(timOut.get) {
          override def timedRun(): Unit = {
            //  Metrics.withSpan("batch-"+nm.getOrElse("???")+"-"+tid, (_: Span) =>

            activeLock.synchronized {
              activeTreads += 1
              activeLock.notifyAll()
            }

            var locked = false

            try {
              //StateImpl.current.set(tid)
              var pause: Option[BatchCoordinator[_, _]] = None
              for(p <- params) pause = Some(new BatchCoordinator(data, p, () => {
                activeLock.synchronized {
                  lockedCount += 1
                  activeLock.notifyAll()
                }

                locked = true
                lock.lock()

                activeLock.synchronized {
                  while (activeTreads > lockedCount) {
//                    println(" ::< " + activeTreads + " " + lockedCount)
                    activeLock.wait()
//                    println(" ::> " + activeTreads + " " + lockedCount)
                  }
                }

              }))

              WorkRequest.LOGGER.info("Started parallel page processing for: " + tid + " range: " + data + " params: " + params)
              h.accept(pause.getOrElse(data))
              WorkRequest.LOGGER.info("Completed parallel page processing for: " + tid + " range: " + data + " params: " + params)
            } catch {
              case NonFatal(exc) =>
                WorkRequest.LOGGER.warn(exc.getMessage, exc)
                exc match {
                  case ie: InterruptException =>
                    a ! Interrupt(ie)
                  case _ =>
                }
            } finally {

              activeLock.synchronized {
                if (locked) {
                  lock.unlock()
                  lockedCount -= 1
                }

                activeTreads -= 1
                activeLock.notifyAll()
              }

              a ! Done(data, dw)
              //StateImpl.current.remove()
            }
            //  )
          }
        })

        if (!stopped && running < noOfTreads && (processed > noOfTreads || running <= 1) ) next(None)
      } else {
        val ed = Enqueue(data)
        val delay = 10.seconds

        EventSystem.system.scheduler.scheduleOnce(delay, self, ed)(EventSystem.system.dispatcher)
      }

    case Cancel =>
      if(handler.isDefined) {
        handler.get match {
          case s: Stoppable =>
            EventSystem.workerPool.get.submit(new ExecutionScopeRunnable {
              override def doRun(): Unit = {
                s.stop()
              }
            })
          case _ =>
        }
      }

    case i : Interrupt =>
      for (c <- coordinator) c ! i

    case Done(data:Any, dw:Int) =>
      //for(c <- coordinator) c ! Complete
      running -= 1
      if(dw > 0){
        currentWeight -= dw
      }

      if(stopped){
        for (c <- coordinator) c ! Next(Some(data), false, selfAdr.get)
        doStop()
      }else next(Some(data))

    case Stop =>
      requested = false

      stopped = true
      running -= 1

      doStop()

    // ak prent timeout-ol skonci
    case Timeout =>
      self ! PoisonPill

    case ReceiveTimeout =>
      for(c <- coordinator) c ! NodeTimeout(selfAdr.get)
      self ! PoisonPill
  }

  var requested = false

  def next(data:Option[Any]):Unit={
    if(!requested) {
      for (c <- coordinator) {
        requested = true
        running += 1

        c ! Next(data, true, selfAdr.get)
      }
    }else if(data.isDefined){
      for (c <- coordinator){
        c ! Next(data, false, selfAdr.get)
      }
    }
  }

  def doStop():Unit={

    if(running == 0){
      if(handler.isDefined) {
        handler.get match {
          case i: InitBatchNode =>
            i.destroyBatchNode()
          case _ =>
        }
      }

      coordinator.get ! AllDone(selfAdr.get)
      self ! PoisonPill
    }
  }

}
