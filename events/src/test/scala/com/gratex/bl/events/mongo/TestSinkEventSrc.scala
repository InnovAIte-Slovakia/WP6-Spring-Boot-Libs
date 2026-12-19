/* package com.gratex.bl.events.mongo

import java.util
import com.gratex.bl.interfaces.events.{EndpointRef, EventRef, EventSinkSource, SinkEventRef}
import com.mongodb.client.MongoDatabase
import com.mongodb.client.model.Filters

import java.time.{LocalDateTime, ZoneId, ZoneOffset}
import scala.jdk.CollectionConverters.*

class TestSinkEventSrc(db:MongoDatabase, override val componentId:String) extends EventSinkSource{

  override def pull(t: LocalDateTime, n: Int, running:util.Set[EndpointRef]) = {
    val exc = running.asScala

    val res = new util.ArrayList[SinkEventRef]()
    var hasMore = false

    val fnd = db.getCollection(componentId).find(Filters.elemMatch("events", Filters.and(
      Filters.eq("active", true),
      Filters.lt("created", util.Date.from(t.toInstant(ZoneOffset.UTC)) )
    )
    )).iterator()
    try{
      while (res.size() < n && fnd.hasNext){
        hasMore = true

        val d = SinkSrcDbEntity(fnd.next())
        if(!exc.exists{ r =>
            r.getComponentId == componentId && r.getEndpointId == d.entityId
          }) for(e <- d.events if e.active && !exc.exists{ r =>
              r.getComponentId == e.componentId && r.getEndpointId == e.entityId
            }) res.add(new SinkEventRef(d.entityId, e.eventId, e.componentId, e.entityId))
      }
      if(hasMore) res else null
    }finally {
      fnd.close()
    }
  }

  override def remove(event: EventRef) = {
    val col = db.getCollection(componentId)
    val d = col.find(Filters.and(
      Filters.eq("entityId", event.getEndpointId),
      Filters.elemMatch("events", Filters.and(
        Filters.eq("active", true),
        Filters.eq("eventId", event.getParams.toString.toLong)
      ))
    )).first()

    if(d != null) {
      val en = SinkSrcDbEntity(d)

      val nd = en.remove(event.getParams)
      col.replaceOne(Filters.and(
        Filters.eq("entityId", en.entityId),
        Filters.eq("version", en.version.toLong)
      ), nd)
    }
  }

}
*/