/* package com.gratex.bl.events.mongo

import java.util
import com.gratex.bl.interfaces.events.{EndpointRef, EvalEventSource, EventRef}
import com.mongodb.client.MongoDatabase
import com.mongodb.client.model.Filters

import java.time.{LocalDateTime, ZoneId, ZoneOffset}
import scala.jdk.CollectionConverters.*

class TestEvalEventSource(db:MongoDatabase, override val componentId:String) extends EvalEventSource{

  override def pull(t: LocalDateTime, n: Int, running:util.Set[EndpointRef]): util.List[EventRef] = {
    val exc = running.asScala

    val res = new util.ArrayList[EventRef]()
    var hasMore = false

    val fnd = db.getCollection(componentId).find(Filters.elemMatch("events", Filters.and(
        Filters.eq("active", true),
        Filters.lt("created", java.util.Date.from(t.toInstant(ZoneOffset.UTC )))
      )
    )).iterator()
    try{
      while (res.size() < n && fnd.hasNext){
        hasMore = true
        val d = EvalDbEntity(fnd.next())
        if(!exc.exists{ r =>
            d.entityId == r.getEndpointId && componentId == r.getComponentId
          }) for(e <- d.events if e.active) res.add(new EventRef(d.entityId, e.eventId))
      }
      if(hasMore) res else null
    }finally {
      fnd.close()
    }
  }

  override def eval(event: EventRef, created:LocalDateTime, realtime:Boolean):Unit={
    val col = db.getCollection(componentId)
    val d = col.find(Filters.and(
      Filters.eq("entityId", event.getEndpointId),
      Filters.elemMatch("events", Filters.and(
        Filters.eq("active", true),
        Filters.eq("eventId", event.getParams.toString.toLong)
      ))
    )).first()

    if(d != null) {
      val en = EvalDbEntity(d)

      var done = false
      for (e <- en.events if e.active && e.eventId == event.getParams) {
        en.d.get("actual").asInstanceOf[util.List[String]].add(e.code)
        done = true
      }

      if (done) {
        val nd = en.remove(event.getParams.toString)
        col.replaceOne(Filters.and(
          Filters.eq("entityId", en.entityId),
          Filters.eq("version", en.version.toLong)
        ), nd)
      }
    }

  }
}
*/