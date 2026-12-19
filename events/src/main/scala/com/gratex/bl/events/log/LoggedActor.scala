package com.gratex.bl.events.log

import com.gratex.bl.observability.ObservabilityUtils
import org.apache.pekko.actor.{Actor, ActorLogging}
import org.slf4j.LoggerFactory

trait LoggedActor extends Actor { // with ActorLogging{
  val log = LoggerFactory.getLogger(classOf[LoggedActor])

  val logPrefix = getClass.getSimpleName+":"

  override def preStart(): Unit = {
    //ObservabilityUtils.intCounter("actor-"+getClass.getSimpleName+"-active").increment()
    log.info("Starting actor")
  }

  override def postStop(): Unit ={
    //ObservabilityUtils.intCounter("actor-"+getClass.getSimpleName+"-active").decrement()
    log.info("Stopping actor")
  }

  def traceReceive(f: Actor.Receive): Actor.Receive = {
    case msg =>
   //   println(logPrefix+msg)
      if(log.isDebugEnabled) {
        log.debug(logPrefix + msg)
      }
      f(msg)
  }
}
