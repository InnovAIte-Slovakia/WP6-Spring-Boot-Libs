//package com.gratex.bl.events
//
//import java.util.Collections
//import java.{lang, util}
//import java.util.concurrent.atomic.AtomicLong
//import com.gratex.bl.discovery.DiscoveryServiceLocal
//import com.gratex.bl.interfaces.events.*
//import com.mongodb.client.MongoDatabase
//
//import java.time.ZoneOffset
////import com.gratex.opentracing.TracerX
//import com.mongodb.client.MongoClient
////import com.mongodb.client.internal.MongoClientImpl
//import com.mongodb.client.model.Filters
//import org.bson.Document
//import java.time.{ZoneId, LocalDateTime}
//import org.scalatest.BeforeAndAfterAll
//import org.scalatest.funsuite.AnyFunSuite
//import org.scalatest.matchers._
//
//import scala.jdk.CollectionConverters._
//import scala.collection.mutable
//
//abstract class MongoDataSite extends AnyFunSuite with should.Matchers with BeforeAndAfterAll{
//
//  val eventCont = new AtomicLong()
//
//  //val mongo = new MongoClient(null,false) // new MongoClientImpl(null,null)
//  val db: MongoDatabase = null //MongoDatabase = mongo.getDatabase("test")
//
//  val eventService = new AkkaEventService
//
//  def components: List[EventComponent]
//
//  override protected def beforeAll():Unit={
//    //eventService.ds = new DiscoveryServiceLocal()
//    eventService.components = new util.ArrayList[EventComponent]()
//    for(c <- components){
//      eventService.components.add(c)
//      val col = db.getCollection(c.componentId())
//      col.drop()
//      col.createIndex(new Document("entityId", 1))
//    }
//
//    eventService.afterPropertiesSet()
//  }
//
//  def waitForAll():Unit={
//    for(c <- components) c match {
//      case es: EventSource[_] =>
//        var r = true
//        while (r) {
//          r = es.pull(LocalDateTime.now(), 1, Collections.emptySet()) != null
//          if(r) Thread.sleep(1000)
//        }
//      case _ =>
//    }
//  }
//
//  def insertEval(c: EvalEventSource, entityId:String, evNo:Int = 1) = {
//    val ids = mutable.ListBuffer[Long]()
//    val expected = mutable.ArrayBuffer[String]()
//
//    val events = for(i <- 1 to evNo) yield {
//      val evId = eventCont.incrementAndGet()
//      ids += evId
//
//      val evCode = entityId+":"+i+":"+evId
//      expected += evCode
//
//      Map[String, AnyRef](
//        "active" -> lang.Boolean.TRUE,
//        "created" -> java.util.Date.from( LocalDateTime.now( ZoneId.of("UTC").normalized() ).minusHours(1).toInstant(ZoneOffset.UTC) ),
//        "eventId" ->  lang.Long.valueOf(evId),
//        "code" -> evCode
//      ).asJava
//    }
//
//    val e =  Map[String, AnyRef](
//      "entityId" -> entityId,
//      "actual" -> Nil.asJava,
//      "expected" -> expected.asJava,
//      "events" -> events.asJava,
//      "version" -> java.lang.Integer.valueOf(1)
//    ).asJava
//
//    db.getCollection(c.componentId()).insertOne(new Document(e))
//
//    ids.toList
//  }
//
//  def insertDst(c: EventSink, entityId:String):Unit={
//    val e:Map[String, Object] = Map(
//      "entityId" -> entityId,
//      "actual" -> Nil.asJava,
//      "expected" -> Nil.asJava,
//      "eventState" -> Nil.asJava,
//      "version" -> java.lang.Integer.valueOf(1)
//    )
//
//    db.getCollection(c.componentId()).insertOne(new Document(e.asJava))
//  }
//
//  def insertSrc(c: EventSinkSource, entityId:String, dstEntityId:List[(EventSink, String)]) = {
//    val ids = mutable.ListBuffer[Long]()
//
//    val events = for(i <- dstEntityId) yield {
//      val evId = eventCont.incrementAndGet()
//      ids += evId
//
//      val evCode = entityId+":"+i._1.componentId()+":"+i._2+":"+evId
//
//      val col = db.getCollection(i._1.componentId())
//      val d = col.find(Filters.eq("entityId", i._2)).first()
//      d.get("expected").asInstanceOf[util.List[String]].add(evCode)
//      col.replaceOne(Filters.eq("entityId", i._2), d)
//
//      new util.LinkedHashMap[String, Object]( Map[String, AnyRef](
//        "active" -> java.lang.Boolean.TRUE,
//        "created" -> java.util.Date.from( LocalDateTime.now( ZoneId.of("UTC").normalized() ).minusHours(1).toInstant(ZoneOffset.UTC) ),
//        "eventId" -> lang.Long.valueOf(evId),
//        "code" -> evCode,
//        "componentId" -> i._1.componentId(),
//        "entityId" -> i._2
//      ).asJava )
//    }
//
//    val e =  Map[String, AnyRef](
//      "entityId" -> entityId,
//      "events" -> new util.ArrayList(events.asJava),
//      "version" -> java.lang.Integer.valueOf(1)
//    ).asJava
//
//    db.getCollection(c.componentId()).insertOne(new Document(e))
//
//    ids.toList
//  }
//
//  override protected def afterAll():Unit={
//    //mongo.close()
//  }
//
//}
