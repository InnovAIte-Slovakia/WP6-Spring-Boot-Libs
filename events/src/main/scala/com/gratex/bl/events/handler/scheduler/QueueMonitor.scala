package com.gratex.bl.events.handler.scheduler

import com.gratex.bl.events.EventSystem.Trace
import com.gratex.bl.events.handler.scheduler.EventScheduler.{Complete, Next, Register}
import com.gratex.bl.events.handler.scheduler.QueueMonitor.{Check, Executed, Queue, ReInit}
import com.gratex.bl.events.handler.{Event, EventQueue}
import com.gratex.bl.events.log.{LoggedActor, StopActorPhase}
import com.gratex.bl.events.{AkkaRole, EventSystem}
import com.gratex.bl.interfaces.events.{EvalEventSource, EventRef}
import org.apache.pekko.actor.{Actor, ActorSelection, Address}
import org.apache.pekko.pattern.ask

import java.time.{LocalDateTime, ZoneId}
import java.util.UUID
import scala.collection.mutable

object QueueMonitor{
  val name = "queueMonitor"

  case class ReInit(master:Address, node: Address, uuid:UUID)

  case class Executed(e:Event)
  case class Queue(e:Event)

  case class Check(e:Event)

  def add(s: EvalEventSource, er: EventRef):Unit={
    val t = LocalDateTime.now( ZoneId.of("UTC").normalized()  )
    val e = Event(s.componentId(), er, t, true)
    EventSystem.log.info("RealTimeEvent sending "+e)
    EventSystem.queueMonitor ! Queue(e)
  }

}

class QueueMonitor extends LoggedActor{

  var schedulerRef:Option[ReInit] = None

  var reqCount: Int = 0

  override def preStart():Unit={
    super.preStart()
    schedulerRef = None
  }

  override def receive : Actor.Receive = traceReceive{
    case Check(ev) =>
      val snd = sender()

      if(schedulerRef.isEmpty){
        snd ! None
      }else{
        val m = eventScheduler(schedulerRef.get.master)
        snd ! Some(m)
      }

    case re: ReInit =>
      println()
      schedulerRef match {
        case Some(s) =>
          if(s.uuid != re.uuid) {
            schedulerRef = Some(re)
            reqCount = 0
          }else{
            while (reqCount < EventQueue.cpu2x) {
              eventScheduler(s.master) ! Next(s.node)
              reqCount += 1
            }
          }
        case None =>
          schedulerRef = Some(re)
          reqCount = 0
      }

    case Executed(e) =>
      for(s <- schedulerRef){
        eventScheduler(s.master) ! Complete(e)

        reqCount -= 1
        while(reqCount < EventQueue.cpu2x){
          eventScheduler(s.master) ! Next(s.node)
          reqCount += 1
        }
      }

    case e:Event =>
      EventQueue.add(e)

    case Queue(e) =>
      for(s <- schedulerRef){
        eventScheduler(s.master) ! Register(e)
      }

    case Trace =>
      val sb = new mutable.StringBuilder()
      sb ++= ("scheduler:" + schedulerRef+ "\n")
      sb ++= ("queued:" + EventQueue.queuedLog + "\n")

      sender() ! Trace(sb.toString())

    case StopActorPhase(sap) =>
      log.info(sap)
      sender() ! None
  }

  def eventScheduler(ard:Address) : ActorSelection = context.system.actorSelection(ard.toString + "/user/"+EventScheduler.name)

}
