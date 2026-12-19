package com.gratex.bl.events.mongo

import com.gratex.bl.events.mongo.EvalDbEntity.DbEvent
import org.bson.Document

import java.time.{LocalDateTime, ZoneId}
import java.{io, util}
import scala.jdk.CollectionConverters.*

/* {
    "_id" : ObjectId("59c4c6a1e0db7f7bd74998d9"),
    "entityId" : "7",
    "events" : [
        {
            "active" : true,
            "created" : ISODate("2017-09-25T07:00:00.000Z"),
            "eventId" : NumberLong(2),
            "code" : "run >> 1:2"
        }
    ],
    "version" : 1
} */
object EvalDbEntity{
  case class DbEvent(active: Boolean, created:LocalDateTime, eventId: io.Serializable, code: String)

  def apply(d:Document): EvalDbEntity = EvalDbEntity(
    d.get("entityId").toString,
    d.get("events").asInstanceOf[util.List[util.Map[String,Any]]].asScala.map { e =>
      DbEvent(e.get("active").asInstanceOf[Boolean], LocalDateTime.ofInstant(e.get("created").asInstanceOf[util.Date].toInstant, ZoneId.of("UTC").normalized()),
        e.get("eventId").asInstanceOf[io.Serializable], e.get("code").toString)
    }.toList,
    d.get("version").toString,
    d
  )
}

case class EvalDbEntity(entityId:String, events:List[DbEvent], version:String, d:Document){

  def remove(eventId:AnyRef) = {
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
