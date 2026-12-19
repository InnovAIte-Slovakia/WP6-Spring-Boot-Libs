//package com.gratex.bl.events
//
//import com.gratex.bl.events.mongo.{TestEvalEventSource, TestSinkEventDst, TestSinkEventSrc}
//import com.gratex.bl.interfaces.events.EventRef
//
//class EventExecutorTest extends MongoDataSite{
//
//  val evalEvent = new TestEvalEventSource(db, "evalEvent")
//
//  val sinkEventSrc = new TestSinkEventSrc(db, "sinkEventSrc")
//  val sinkEventDst = new TestSinkEventDst(db, "sinkEventDst")
//
//  override def components = List(evalEvent, sinkEventSrc, sinkEventDst)
//
//  test("evalTest"){
//    val id = insertEval(evalEvent, "7").head
//
//    eventService.submit(evalEvent, new EventRef("7", id))
//    waitForAll()
//  }
//
//  test("sinkTest"){
//    insertDst(sinkEventDst, "3")
//    val id = insertSrc(sinkEventSrc,"1", List((sinkEventDst, "3")) ).head
//
//    eventService.submit(sinkEventSrc, new EventRef("1", id), sinkEventDst, "3")
//    waitForAll()
//  }
//
//}
