package com.gratex.bl.events.managmet

import org.apache.pekko.actor.ActorSystem
import org.apache.pekko.cluster.Cluster
import org.slf4j.LoggerFactory
import org.springframework.boot.availability.{LivenessState, ReadinessState}

import scala.concurrent.Future

class SpringReadyCheck(system: ActorSystem) extends (() => Future[Boolean]) {
  private val log = LoggerFactory.getLogger(getClass)
  // val cluster = Cluster(system)

  override def apply(): Future[Boolean] = {
    val s = SpringAvailabilityState.state
    if(s == null){
      Future.successful(true)
    }else{
      val l = s.getReadinessState == ReadinessState.ACCEPTING_TRAFFIC
      if(log.isDebugEnabled) log.debug("SpringReadyCheck:"+l)
      Future.successful(l)
    }
  }
}
