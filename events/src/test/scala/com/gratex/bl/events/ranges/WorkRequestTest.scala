package com.gratex.bl.events.ranges

import com.gratex.bl.discovery.{DiscoveryServiceLocal, NodeLookup}
import com.gratex.bl.events.EventSystem
import com.gratex.bl.interfaces.cron.{MinMaxProgressListener, ProgressListener}
import com.gratex.bl.interfaces.ranges.BatchCoordinator
import org.mockito.Mockito.*
import org.scalatest.BeforeAndAfterAll
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*
import org.springframework.context.ApplicationContext

import java.util
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import scala.jdk.CollectionConverters.*
import scala.util.control.NonFatal

class WorkRequestTest extends AnyFunSuite with should.Matchers with BeforeAndAfterAll{

  val workRequest = {
    val w = new WorkRequest()
//    w.ds = new DiscoveryServiceLocal
    w
  }

  val threads = new ConcurrentHashMap[String, AtomicLong]()

  val count = new ThreadLocal[AtomicLong]{
    override def initialValue(): AtomicLong = {
      threads.computeIfAbsent(Thread.currentThread().getName, _ => new AtomicLong(0))
    }
  }

  override protected def beforeAll():Unit={
    EventSystem.doInit( NodeLookup.create(new DiscoveryServiceLocal), null, "akka", true)

    val ac:ApplicationContext = mock(classOf[ApplicationContext])
    when(ac.getBean("intConsumer")).thenReturn(new IntConsumer(100){
      override def accept(integer: BatchCoordinator[Integer, Object]): Unit = {
        count.get().getAndAdd(integer.left().longValue())
        super.accept(integer)
      }
    }, Nil:_*)

    workRequest.setApplicationContext(ac)
    //workRequest.init()
  }

  test("workRequest"){
    Thread.sleep(5000)

    val data = new util.ArrayList[Integer](100)
    for(i <- 1 to 100) data.add(i)

    val t = System.currentTimeMillis()

    val f = workRequest.apply(data, "intConsumer", "myParam")
    /* f.onDone(new MinMaxProgressListener[Integer] {
      override protected def minMax(t: Integer): Unit = {
        println("min/max "+t)
      }
    }) */

    var p = f.percent()
    println(f.queued()+" "+ f.done() + " " + p +" "+(f.estimatedTime(p)/1000))
    while (!f.isDone){
      Thread.sleep(250)
      p = f.percent()
      /* if(p > 0.1){
        try {
          workRequest.stopAll("intConsumer")
        }catch {
          case NonFatal(ex) =>
            ex.printStackTrace()
        }
      } */

      //println(""+f.queued()+" "+ f.done() + " " + p+" "+(f.estimatedTime(p)/1000))
    }
    p = f.percent()
    //println("-> " +f.queued()+" "+ f.done() + " " +p+" "+(f.estimatedTime(p)/1000))

    try {
      f.get()
    }catch {
      case NonFatal(ex) =>
        ex.printStackTrace()
    }

    //println("end " + ((System.currentTimeMillis() - t)/1000) +" => " +threads)

    assert(data.asScala.map(_.longValue()).sum == threads.values().asScala.map(_.longValue()).sum)
  }

}
