package com.gratex.bl.events.mongo

import com.gratex.bl.events.mongo.SinkSrcDbEntity.SrcDbEvent
import org.bson.Document

import java.time.{LocalDateTime, ZoneId}
import java.{io, util}
import scala.jdk.CollectionConverters.*

/* {
    "_id" : ObjectId("59c4c6a1e0db7f7bd74998d9"),
    "entityId" : "1",
    "events" : [
        {
            "active" : true,
            "created" : ISODate("2017-09-25T07:00:00.000Z"),
            "eventId" : NumberLong(5),

            "componentId": "sinkEventDst",
            "entityId": "3",

            "code" : "run >> 1:2"
        }
    ],
    "version" : 1
} */
object SinkSrcDbEntity{
  case class SrcDbEvent(active: Boolean, created:LocalDateTime, eventId: io.Serializable, code: String, componentId:String, entityId:String)

  def apply(d:Document): SinkSrcDbEntity = SinkSrcDbEntity(
    d.get("entityId").toString,
    d.get("events").asInstanceOf[util.List[util.Map[String,Any]]].asScala.map { e =>
      SrcDbEvent(e.get("active").asInstanceOf[Boolean], LocalDateTime.ofInstant(e.get("created").asInstanceOf[util.Date].toInstant, ZoneId.of("UTC").normalized()),
        e.get("eventId").asInstanceOf[io.Serializable], e.get("code").toString, e.get("componentId").toString, e.get("entityId").toString)
    }.toList,
    d.get("version").toString,
    d
  )
}

case class SinkSrcDbEntity(entityId:String, events:List[SrcDbEvent], version:String, d:Document) {

  def remove(eventId:io.Serializable) = {
    val n = new Document(d)
    n.put("version", java.lang.Long.valueOf(version.toLong + 1))
    val ne = new util.ArrayList[util.Map[String,Any]]()
    for(e <- d.get("events").asInstanceOf[util.List[util.Map[String,Any]]].asScala){
      if(e.get("eventId").toString != eventId.toString) ne.add(e)
    }
    n.put("events", ne)
    n
  }

}
