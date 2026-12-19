package com.gratex.bl.events.handler.scheduler

import com.gratex.bl.events.EventSystem
import com.gratex.bl.events.EventSystem.Trace
import com.gratex.bl.events.handler.Event
import com.gratex.bl.events.handler.scheduler.EventScheduler.*
import com.gratex.bl.events.handler.scheduler.QueueMonitor.{Check, ReInit}
import com.gratex.bl.events.log.{LoggedActor, StopActorPhase}
import com.gratex.bl.interfaces.events.{EventRef, RealTimeEventFilter}
import com.gratex.bl.observability.ObservabilityUtils
import org.apache.pekko.actor.{Actor, ActorSelection, Address}

import java.time.temporal.ChronoUnit
import java.time.{LocalDateTime, ZoneId}
import java.util
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import scala.collection.mutable
import scala.concurrent.duration.*
import scala.jdk.CollectionConverters.*
import scala.util.control.NonFatal

object EventScheduler{
  val name = "scheduler"

  @volatile
  var filter: RealTimeEventFilter = new RealTimeEventFilter {
    override def test(event: EventRef, running: util.List[EventRef]): Boolean = true
  }

  def setFilter(f:RealTimeEventFilter):Unit={
    filter = f
  }

  case class Notify(members: List[Address], serverMembers:List[Address], master:Address)
  case object Clear

  case class Complete(event: Event)

  case class ToProcess(hasMore:Boolean, events:List[Event])

  case class Register(event:Event)

  case class Next(node: Address)

}

class EventScheduler extends LoggedActor{
  val maxLen = 100
  val minLen = 10

  var running:Option[UUID] = None

  private val queuedEvents = new util.LinkedList[Event]()
  private val runningEvents = new util.LinkedList[Event]()

  private val delayedEvents = new util.LinkedList[Event]()

  private val nodes = new util.LinkedList[Address]()
  private var hasMore:Boolean = false

  def updateRunningCount():Unit = {
    ObservabilityUtils.intGauge( ObservabilityUtils.name("_events_running"), java.util.Map.of("component", "EventScheduler"), runningEvents.size() )
  }

  def updateQueuedCount():Unit = {
    ObservabilityUtils.intGauge( ObservabilityUtils.name("_events_queued"), java.util.Map.of("component", "EventScheduler"), queuedEvents.size() )
    updatePoolSize()
  }

  def updatePoolSize():Unit = {
    ObservabilityUtils.intGauge( ObservabilityUtils.name("_events_pool_size"), java.util.Map.of("component", "EventScheduler"), delayedEvents.size() + queuedEvents.size() )
  }

  def removeEvent(e:Event):Unit = {
    runningEvents.removeIf{ i =>
      e.component == i.component && e.ref.getBeanName == i.ref.getBeanName && e.ref.getEntityIds == i.ref.getEntityIds
    }

    updateRunningCount()
  }

  def pull():Unit = {
    val t = LocalDateTime.now( ZoneId.of("UTC").normalized()  )
    for(x <- Seq(queuedEvents,runningEvents) ){
      x.removeIf { e =>
        val min = Math.abs(ChronoUnit.SECONDS.between(e.created, t)) / 60
        min > 60 //TODO: handling of lost communication in cluster by timeout
      }
    }
    val n = maxLen - queuedEvents.size()
    if(n > minLen){
      val x = queuedEvents.asScala.toList.map(_.ref)
      val y = runningEvents.asScala.toList.map(_.ref)
      EventReader.apply(n, x ++ y)
    }
  }

  def send():Unit = {
    while(!nodes.isEmpty && !queuedEvents.isEmpty){
      val n = nodes.removeFirst()
      val e = queuedEvents.removeFirst()
      runningEvents.add(e)
      queueMonitor(n) ! e

      updateRunningCount()
      updateQueuedCount()
    }
    if(hasMore){
      pull()
    }
  }

  def next(n: Address): Unit = {
    nodes.add(n)
    send()
  }

  def addEvent(e:Event):Unit = {
    if(queuedEvents.size() < maxLen && runningEvents.size() < maxLen ){
      if(filter.test(e.ref, queuedEvents.asScala.map(_.ref).asJava) && filter.test(e.ref, runningEvents.asScala.map(_.ref).asJava) ){
        queuedEvents.add(e)

        updateQueuedCount()
      }else if(e.realTime && queuedEvents.size() + delayedEvents.size() < maxLen ){
        delayedEvents.add(e)

        updatePoolSize()
      }
    }
    send()

  }

  def reset(): Unit = {
    // runningEvents.clear()
    delayedEvents.clear()
    queuedEvents.clear()
    nodes.clear()
    hasMore = false
  }

  override def receive: Actor.Receive = traceReceive {
    case Notify(members, serverMembers, master) =>
      // ak sa pridal nod treba ho reinicializovat
      if(running.isDefined){
        for(a <- serverMembers){
          queueMonitor(a) ! ReInit(master, a, running.get)
        }

        pull()
      }else{
        running = Some(UUID.randomUUID())

        for(a <- members if a != master) eventScheduler(a) ! Clear
      }

    case Clear =>
      running = None
      reset()

    case Register(e) =>
      val original = hasMore
      hasMore = false
      addEvent(e)
      hasMore = original

    case ToProcess(hm, events) =>
      hasMore = false
      for(e <- events) addEvent(e)
      hasMore = hm

    case Complete(e) =>
      removeEvent(e)

      val original = hasMore
      hasMore = false

      val delayed = new util.LinkedList[Event](delayedEvents)
      delayedEvents.clear()

      var x = delayed.poll()
      while (x != null){
        addEvent(x)
        x = delayed.poll()
      }

      hasMore = original

    case Check(e) =>
      if(filter.test(e.ref, queuedEvents.asScala.map(_.ref).asJava) && filter.test(e.ref, runningEvents.asScala.map(_.ref).asJava) ){
        runningEvents.add(e)
        sender() ! false

        updateRunningCount()
      }else{
        sender() ! true
      }

    case Next(a) =>
      next(a)

    case Trace =>
      val sb = new mutable.StringBuilder()
      sb ++= "queuedEvents : "+ queuedEvents
      sb ++= "nodes size : "+ nodes.size()

      sender() ! Trace(sb.toString())

    case StopActorPhase(sap) =>
      log.info(sap)
      sender() ! None

  }

  def queueMonitor(a:Address) : ActorSelection = context.system.actorSelection(a.toString + "/user/"+QueueMonitor.name)

  def eventScheduler(a:Address) : ActorSelection = context.system.actorSelection(a.toString + "/user/"+EventScheduler.name)

}
