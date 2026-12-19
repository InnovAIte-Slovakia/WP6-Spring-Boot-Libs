/* package com.gratex.bl.events.mongo

import java.util
import java.util.function.Predicate

import com.gratex.bl.interfaces.events.{ComponentEventRef, EventSink, SinkEventRef}
import com.mongodb.client.MongoDatabase
import com.mongodb.client.model.Filters
import org.bson.Document
import java.time.LocalDateTime

class TestSinkEventDst(db:MongoDatabase, override val componentId:String) extends EventSink{

  override def eval(event: SinkEventRef, created:LocalDateTime, realtime:Boolean):Unit={
    val col = db.getCollection(componentId)
    val d = col.find( Filters.eq("entityId", event.getSinkEntityId) ).first()

    if(d != null) {
      val en = SinkDstDbEntity(d)

      //TODO: lookup na kod event-u refactor na helper method
      val evCol = db.getCollection(event.getComponentId)
      val evDoc = evCol.find(Filters.and(
        Filters.eq("entityId", event.getEndpointId),
        Filters.elemMatch("events", Filters.and(
          Filters.eq("active", true),
          Filters.eq("componentId", componentId),
          Filters.eq("entityId", en.entityId),
          Filters.eq("eventId", event.getParams.toString.toLong)
        ))
      )).first()

      val evEn = SinkSrcDbEntity(evDoc)

      var done = false
      for (e <- evEn.events if e.active && e.eventId == event.getParams && e.componentId == componentId && e.entityId == en.entityId ) {
        en.d.get("actual").asInstanceOf[util.List[String]].add(e.code)
        done = true
      }

      if (done) {
        val nd = en.add(SinkDstDbEntity.DstDbEvent(event.getComponentId, event.getEndpointId, event.getParams))
        col.replaceOne(Filters.and(
          Filters.eq("entityId", en.entityId),
          Filters.eq("version", en.version.toLong)
        ), nd)
      }

    }
  }

  override def remove(event: SinkEventRef):Unit={
    val col = db.getCollection(componentId)
    val d = col.find(Filters.and(
      Filters.eq("entityId", event.getSinkEntityId),
      Filters.elemMatch("eventState", Filters.and(
        Filters.eq("componentId", event.getComponentId),
        Filters.eq("entityId", event.getEndpointId),
        Filters.eq("eventId", event.getParams.toString.toLong)
      ))
    )).first()

    if(d != null) {
      val en = SinkDstDbEntity(d)

      val nd = en.remove(event.getComponentId, event.getEndpointId, event.getParams)
      col.replaceOne(Filters.and(
        Filters.eq("entityId", en.entityId),
        Filters.eq("version", en.version.toLong)
      ), nd)
    }
  }

  override def clean(delete: Predicate[ComponentEventRef]):Unit={
    val col = db.getCollection(componentId)
    val d = col.find( Filters.and(
        Filters.exists("eventState", true),
        Filters.not( Filters.size("eventState", 0) )
      ))

    val c = d.iterator()
    try{
      while(c.hasNext){
        val d = c.next()
        val en = SinkDstDbEntity(d)

        var changed:Option[Document] = None
        for(e <- en.events){
          if( delete.test(new ComponentEventRef(e.componentId, e.entityId, e.eventId)) ){
            changed = Some(en.remove(e, changed))
          }
        }

        if(changed.isDefined) {
          val nd = en.remove(changed.get)

          col.replaceOne(Filters.and(
            Filters.eq("entityId", en.entityId),
            Filters.eq("version", en.version.toLong)
          ), nd)
        }

      }
    }finally {
      c.close()
    }

  }

}
*/