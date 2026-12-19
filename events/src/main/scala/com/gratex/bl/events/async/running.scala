package com.gratex.bl.events.async

import org.apache.pekko.actor.ActorSelection

case object GetRunning

case class RunningNodes(members: List[ActorSelection])

case object GetRunningId

case class RunningIds(empty:Boolean, ids: Set[String])

