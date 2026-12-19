package com.gratex.bl.events.quartz

import com.gratex.bl.events.cluster.ClusterState.RunJob
import com.gratex.bl.events.{AkkaEventService, AkkaRole, EventSystem}
import com.gratex.bl.interfaces.cron.CronTask
import com.gratex.bl.interfaces.events.BackgroundProcessing
import org.slf4j.LoggerFactory

import java.util.concurrent.CompletableFuture
import java.util.{Date, TimeZone, UUID}
import scala.concurrent.Future
import scala.util.{Failure, Success}

object Quartz {
  val log = LoggerFactory.getLogger(classOf[AkkaEventService])

  val lock = new Object

  val jobsLock = new Object
  var jobs:List[CronJob] = Nil

  var time:Long = 0
  var isSet:Option[Boolean] = None

  def lastTick() = lock.synchronized { time }
  def lastTickSet() = lock.synchronized { isSet }

  /** reset by 0 */
  def apply(set:Boolean, actTime:Long):Unit={
    lock.synchronized {
      isSet = Some(set)

      if (set) time = actTime
      else {
        if (time > 0){
          if(BackgroundProcessing.process()) {
            run(time, actTime)
          }
        }
        time = actTime
      }
    }
  }

  def run(from:Long, to:Long):Unit={
    if(EventSystem.closing) return

    implicit val exe = EventSystem.workerPool.get
    Future{
      val j = jobsLock.synchronized{ jobs }

      val f = new Date(from); val t = new Date(to)
      for(i <- j) i(f, t)
    }.onComplete{
      case Success(_) => // ignore
      case Failure(err) => log.error("cron=>"+err.getMessage, err)
    }
  }

  def list():java.util.List[CronTask] = {
    import scala.jdk.CollectionConverters.*
    jobs.map(_.task).asJava
  }

  def add(id:String, cron:String, tz:TimeZone, r: CronTask):Boolean = add(CronJob(id, cron, tz, r))

  /** return true ak bol pridany */
  def add(j:CronJob) = jobsLock.synchronized{
    val c = !jobs.exists(i => i == j || i.id == j.id)
    if(c) jobs = j :: jobs
    c
  }

  def remove(id:String):Unit={
    jobsLock.synchronized{
      jobs = jobs.filter(_.id != id)
    }
  }

  def run(id:String):Unit={
    val j = jobs.find(_.id == id)
    if(j.isEmpty) throw new RuntimeException("task "+id+" is not registered")
    j.get.task.run()
  }

  def runAsync(id:String): CompletableFuture[Void] = {
    val j = jobs.find(_.id == id)
    if(j.isEmpty) throw new RuntimeException("task "+id+" is not registered")
    val r = j.get

    val cf = new CompletableFuture[Void]

    implicit val exe = EventSystem.workerPool.get
    Future{
      r.task.run()
    }.onComplete{
      case Success(_) =>
        cf.complete(null)
      case Failure(err) =>
        log.error(r.id+"=>"+err.getMessage, err)
        cf.completeExceptionally(err)
    }

    cf
  }

  val runningAsync = new java.util.HashMap[String, (Long, CompletableFuture[Void])]()

  def complete(uuid:String, exc:Throwable):Unit = {
    val r = runningAsync.synchronized {
      val tmp = runningAsync.remove(uuid)
      cleanUp(System.currentTimeMillis())
      tmp
    }

    if(r != null){
      if(exc == null) {
        r._2.complete(null)
      }else{
        r._2.completeExceptionally(exc)
      }
    }else{
      log.warn("job with "+uuid+" not found")
    }
  }

  def cleanUp(tim:Long):Unit={
    import scala.jdk.CollectionConverters.*

    val toRemove = runningAsync.entrySet().asScala.filter { i =>
      tim - i.getValue._1 > 3 * 60 * 60 * 1000
    }.map(_.getKey)

    for (k <- toRemove) runningAsync.remove(k)
  }

  def async(id:String): CompletableFuture[Void] = {
    if(EventSystem.akkaRole == AkkaRole.server){
      runAsync(id)
    }else {
      val tim = System.currentTimeMillis()
      val uuid = UUID.randomUUID().toString
      val cf = new CompletableFuture[Void]

      runningAsync.synchronized {
        cleanUp(tim)
        runningAsync.put(uuid, (tim, cf))
      }

      EventSystem.state ! RunJob(id, uuid)
      cf
    }
  }



}
