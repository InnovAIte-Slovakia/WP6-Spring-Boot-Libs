//package com.gratex.bl.events
//
//import com.gratex.bl.events.mongo.{TestEvalEventSource, TestSinkEventDst, TestSinkEventSrc}
//
//class EventSchedulerTest extends MongoDataSite{
//
//  val evalEvent = new TestEvalEventSource(db, "evalEvent")
//
//  val sinkEventSrc = new TestSinkEventSrc(db, "sinkEventSrc")
//  val sinkEventDst = new TestSinkEventDst(db, "sinkEventDst")
//
//  override def components = List(evalEvent, sinkEventSrc, sinkEventDst)
//
//  test("schedulerTest"){
//    insertEval(evalEvent, "7")
//
//    insertDst(sinkEventDst, "3")
//    insertSrc(sinkEventSrc,"1", List((sinkEventDst, "3")) )
//
//    EventSystem.tick()
//
//    waitForAll()
//    EventSystem.close()
//  }
//
//}
