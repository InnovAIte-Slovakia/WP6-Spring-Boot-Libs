package com.gratex.bl.events.handler.scheduler

import com.gratex.bl.events.EventSystem
import com.gratex.bl.events.handler.Event
import com.gratex.bl.events.handler.scheduler.EventScheduler.ToProcess
import com.gratex.bl.interfaces.events.{EventRef, EventSource}
import com.gratex.bl.observability.ObservabilityUtils
import com.gratex.bl.scope.ExecutionScopeRunnable

import java.time.{LocalDateTime, ZoneId}
import java.util.concurrent.ConcurrentHashMap
//import com.gratex.opentracing.TracerX

import scala.collection.mutable

object EventReader extends RunCheck{
  val sources = new ConcurrentHashMap[String, EventSource]()

  def apply(s:EventSource):Unit={
    val id = s.componentId()
    if(id == null || id.trim.isEmpty)
      throw new RuntimeException("undefined id for: "+s)

    val old = sources.put(id, s)
    if(old != null) throw new RuntimeException("duplicate id for: "+s+" "+old)
  }

  /** return true if successful */
  def apply(n:Int, exclude:List[EventRef]): Boolean = run{
    import scala.jdk.CollectionConverters.*

    val events = mutable.ListBuffer[Event]()
    var hasMore = false


    new ExecutionScopeRunnable(){
      override protected def doRun(): Unit = {
        //val tracer = TracerX.get("event")

        val tim = LocalDateTime.now( ZoneId.of("UTC").normalized()  ).minusSeconds(EventSystem.realTimeWindow + EventSystem.delayWindow)

        for(s <- sources.asScala if events.size < n){

          //     val span = Metrics.span("event-pull-" + s._1)
          try {
            val ev = s._2.pull(tim, n - events.size, exclude.asJava)
            if(ev != null){
              //span.setAttribute("event.refcount", ev.size())
              hasMore = true
              for(e <-ev.asScala ) {
                events += Event(s._1, e, tim, false)
              }
            }
          } catch {
            case ex: Throwable =>
              //       span.addEvent(ex)
              throw ex
          } /*finally {
            span.end()
          }*/
        }
      }
    }.run()

    EventSystem.scheduler ! ToProcess(hasMore, events.toList)
  }

}
