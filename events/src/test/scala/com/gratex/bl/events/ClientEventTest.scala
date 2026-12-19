//package com.gratex.bl.events
//
//import java.util
//
//import com.gratex.bl.discovery.DiscoveryServiceLocal
//import com.gratex.bl.events.client.TestEvalEventSource
//import com.gratex.bl.interfaces.events.{EventComponent, EventRef}
//import org.scalatest.funsuite.AnyFunSuite
//import org.scalatest.matchers._
//
//class ClientEventTest extends AnyFunSuite with should.Matchers {
//
//  def eventService() = {
//    val source = new TestEvalEventSource
//    val eventService = new AkkaEventService
////    eventService.ds = new DiscoveryServiceLocal()
//    eventService.components = new util.ArrayList[EventComponent]()
//    eventService.components.add(new TestEvalEventSource)
//    eventService.afterPropertiesSet()
//    (eventService, source)
//  }
//
//  test("server"){
//    System.setProperty("application.akka.initialize", "true")
//    System.setProperty("application.akka.random.port", "2552")
//    System.setProperty("application.akka.random.nodes", "2552:2553")
//    eventService()
//
//    Thread.sleep(600000)
//  }
//
//  test("client"){
//    System.setProperty("application.akka.initialize", "false")
//    System.setProperty("application.akka.random.port", "2553")
//    System.setProperty("application.akka.random.nodes", "2552:2553")
//    val (es, src) = eventService()
//
//    Thread.sleep(60000)
//    es.submit(src, new EventRef("abc", "123"))
//
//    Thread.sleep(60000)
//  }
//
//}
