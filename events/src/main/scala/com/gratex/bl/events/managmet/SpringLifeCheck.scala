package com.gratex.bl.events.managmet

import com.gratex.bl.events.EventSystem
import com.gratex.bl.events.quartz.Quartz
import com.gratex.bl.events.ranges.TimeoutingRunnable
import org.apache.pekko.actor.ActorSystem
import org.apache.pekko.cluster.Cluster
import org.slf4j.LoggerFactory
import org.springframework.boot.availability.LivenessState

import scala.concurrent.Future

class SpringLifeCheck(system: ActorSystem) extends (() => Future[Boolean]) {
  private val log = LoggerFactory.getLogger(getClass)
  // val cluster = Cluster(system)
  private val startTime = System.currentTimeMillis()

  override def apply(): Future[Boolean] = {
    val s = SpringAvailabilityState.state
    if(s == null){
      Future.successful(true)
    }else{
      var l = s.getLivenessState == LivenessState.CORRECT

      /* if(EventSystem.workerPool.isShutdown || EventSystem.systemWorkerPool.isTerminated){
        log.warn("SpringLifeCheck:systemWorkerPool:"+EventSystem.systemWorkerPool.isShutdown+"/"+EventSystem.systemWorkerPool.isTerminated)
        l = false
      } */

      if(TimeoutingRunnable.isDown()){
        log.warn("SpringLifeCheck:timeout")
        l = false
      }

      if (EventSystem.workerPool.get.isShutdown || EventSystem.workerPool.get.isTerminated) {
        log.warn("SpringLifeCheck:workerPool:"+EventSystem.workerPool.get.isShutdown+"/"+EventSystem.workerPool.get.isTerminated)
        l = false
      }

      val t = Quartz.lastTick()
      if(t == 0){
        if(System.currentTimeMillis() - startTime > 5 * 60 * 1000){
          log.warn("SpringLifeCheck:timeout:"+startTime+":0")
          l = false
        }
      }else{
        if (System.currentTimeMillis() - t > 5 * 60 * 1000) {
          log.warn("SpringLifeCheck:timeout:" + startTime + ":" + t)
          l = false
        }
      }

      if(log.isDebugEnabled) log.debug("SpringLifeCheck:"+l)
      Future.successful(l)
    }
  }

}
