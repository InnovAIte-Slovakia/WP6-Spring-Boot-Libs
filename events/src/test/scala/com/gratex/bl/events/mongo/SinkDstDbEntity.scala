package com.gratex.bl.events.mongo

import com.gratex.bl.events.mongo.SinkDstDbEntity.DstDbEvent
import org.bson.Document

import java.{io, util}
import scala.jdk.CollectionConverters.*

/* {
    "_id" : ObjectId("59c4c6a1e0db7f7bd74998d9"),
    "entityId" : "3",
    "eventState" : [
        {
            "eventId" : NumberLong(5),
            "componentId": "sinkEventSrc",
            "entityId": "1"
        }
    ],
    "version" : 1
} */
object SinkDstDbEntity{

  case class DstDbEvent(componentId:String, entityId:String, eventId:io.Serializable){
    def toMap() = {
      val m = new util.HashMap[String, Any]()
      m.put("componentId", componentId)
      m.put("entityId", entityId)
      m.put("eventId", eventId)
      m
    }
  }

  def apply(d:Document): SinkDstDbEntity = SinkDstDbEntity(
    d.get("entityId").toString,
    d.get("eventState").asInstanceOf[util.List[util.Map[String,Any]]].asScala.map { e =>
      DstDbEvent(e.get("componentId").asInstanceOf[String], e.get("entityId").toString, e.get("eventId").asInstanceOf[io.Serializable])
    }.toList,
    d.get("version").toString,
    d
  )

}

case class SinkDstDbEntity(entityId:String, events:List[DstDbEvent], version:String, d:Document) {

  def add(e:DstDbEvent) = {
    val n = new Document(d)
    n.put("version", java.lang.Long.valueOf(version.toLong + 1))
    val ne = new util.ArrayList[util.Map[String,Any]]()
    for(e <- d.get("eventState").asInstanceOf[util.List[util.Map[String,Any]]].asScala) ne.add(e)
    ne.add(e.toMap())
    n.put("eventState", ne)
    n
  }

  def remove(componentId:String, entityId:String, eventId:io.Serializable) = {
    val n = new Document(d)
    n.put("version", java.lang.Long.valueOf(version.toLong + 1))
    val ne = new util.ArrayList[util.Map[String,Any]]()
    for(e <- d.get("eventState").asInstanceOf[util.List[util.Map[String,Any]]].asScala){
      if(e.get("componentId").toString == componentId
        && e.get("entityId").toString == entityId
        && e.get("eventId").toString != eventId.toString) ne.add(e)
    }
    n.put("eventState", ne)
    n
  }

  def remove(re:DstDbEvent, doc:Option[Document]) = {
    val n = new Document(doc.getOrElse(d))
    val ne = new util.ArrayList[util.Map[String,Any]]()
    for(e <- d.get("eventState").asInstanceOf[util.List[util.Map[String,Any]]].asScala){
      if(!( e.get("componentId").toString == re.componentId
        && e.get("entityId").toString == re.entityId
        && e.get("eventId").toString != re.eventId.toString ) ) ne.add(e)
    }
    n.put("eventState", ne)
    n
  }

  def remove(doc:Document) = {
    val n = new Document(doc)
    n.put("version", java.lang.Long.valueOf(version.toLong + 1))
    n
  }

}
