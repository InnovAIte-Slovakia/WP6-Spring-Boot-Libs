//package com.gratex.bl.events
//
//import com.gratex.bl.events.mongo.{TestEvalEventSource, TestSinkEventDst, TestSinkEventSrc}
//
//class MultiEventTest extends MongoDataSite{
//
//  val evalEvent1 = new TestEvalEventSource(db, "evalEvent1")
//  val evalEvent2 = new TestEvalEventSource(db, "evalEvent2")
//
//  val sinkEventSrc1 = new TestSinkEventSrc(db, "sinkEventSrc1")
//  val sinkEventDst1 = new TestSinkEventDst(db, "sinkEventDst1")
//
//  val sinkEventSrc2 = new TestSinkEventSrc(db, "sinkEventSrc2")
//  val sinkEventDst2 = new TestSinkEventDst(db, "sinkEventDst2")
//
//  override def components = List(evalEvent1, evalEvent2, sinkEventSrc1, sinkEventDst1, sinkEventSrc2, sinkEventDst2)
//
//  test("multiSchedulerTest"){
//    for (i <- 1 to 10000){
//      insertEval(evalEvent1, ""+i, 2)
//      insertEval(evalEvent2, ""+i, 2)
//
//      insertDst(sinkEventDst1, ""+i)
//      insertDst(sinkEventDst2, ""+i)
//
//      insertSrc(sinkEventSrc1,""+i, List((sinkEventDst1, ""+i)) )
//      insertSrc(sinkEventSrc2,""+i, List((sinkEventDst2, ""+i)) )
//    }
//
//    val tim = System.currentTimeMillis()
//
//    EventSystem.tick()
//
//    waitForAll()
//
//    val dt = (System.currentTimeMillis() - tim)/1000
//    val cnt = eventCont.get()
//    println(""+cnt+" : "+dt+ " -> "+(cnt/dt))
//
//    EventSystem.close()
//  }
//
//}
