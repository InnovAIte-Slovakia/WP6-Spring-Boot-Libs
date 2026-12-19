/* package com.gratex.bl.events.handler.scheduler

import java.util.concurrent.ConcurrentHashMap

import com.gratex.bl.interfaces.events.{EventComponent, EventSink, EventSinkSource}

import scala.util.control.NonFatal

object EventCleaner extends RunCheck{
  val sources = new ConcurrentHashMap[String, EventComponent]()

  def apply(s:EventComponent):Unit={
    val id = s.componentId()
    if(id == null || id.trim.isEmpty) throw new RuntimeException("undefined id for: "+s)

    val old = sources.put(id, s)
    if(old != null) throw new RuntimeException("duplicate id for: "+s+" "+old)
  }

  def apply():Boolean = run{
    import scala.jdk.CollectionConverters._
    for(s <- sources.values().asScala) s match {
      case es: EventSink =>
        es.clean{ e =>
          try {
            sources.get(e.getComponentId) match {
              case src : EventSinkSource => src.remove(e)
            }
            true
          }catch {
            case NonFatal(exc) =>
              log.error("eventClean:"+e+"=>"+ exc.getMessage, exc)
              false
          }
        }
      case _ : EventSinkSource => // ignore
    }
  }

}
*/