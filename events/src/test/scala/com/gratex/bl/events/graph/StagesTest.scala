package com.gratex.bl.events.graph

import com.gratex.bl.interfaces.cron.Stoppable
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

import java.util
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.{CompletableFuture, CountDownLatch, TimeUnit}
import scala.util.control.NonFatal

class StagesTest extends AnyFunSuite with should.Matchers {

  test("cancel parallel"){
    val g  = new Graph
    g.afterPropertiesSet()

    val cd = new CountDownLatch(2)
    val total = new CountDownLatch(10)

    val i = new AtomicInteger(1)

    def stage(nm:String) = new IStage[String]  with Stoppable {

      override def toString: String = "IStage:"+nm

      override def stop(): Unit = {
        println("stop "+toString)
      }

      override def start(s:String): CompletableFuture[Void] = {
        val f = new CompletableFuture[Void]
        new Thread(){
          override def run(): Unit = {
            Thread.sleep(250 * i.incrementAndGet())
            println("["+nm+"] "+s)
            f.complete(null)
            cd.countDown()
            total.countDown()
          }
        }.start()
        f
      }
    }

    val m = new util.LinkedHashMap[String, Object]()
    for(i <- 1 to 10){
      m.put("s"+i, stage("r"+i))
    }

    val res = Graph.parallel[String](m)
    val cf = res.start("a1")
    cd.await()
    println("cancel")
    try {
      cf.cancel(true)
    }catch {
      case NonFatal(e) =>
        e.printStackTrace()
    }

    total.await()
    Thread.sleep(10000)
    println(cf.get())

  }

  test("cancel sequential"){
    val g  = new Graph
    g.afterPropertiesSet()

    val cd = new CountDownLatch(3)
    val total = new CountDownLatch(10)

    def stage(nm:String) = new IStage[String] with Stoppable {

      override def toString: String = "IStage:"+nm

      override def stop(): Unit = {
        println("stop "+toString)
      }

      override def start(s:String): CompletableFuture[Void] = {
        val f = new CompletableFuture[Void]
        new Thread(){
          override def run(): Unit = {
            Thread.sleep(250)
            println("["+nm+"] "+s)
            f.complete(null)
            cd.countDown()
            total.countDown()
          }
        }.start()
        f
      }
    }

    val m = new util.LinkedHashMap[String, Object]()
    for(i <- 1 to 10){
      m.put("s"+i, stage("r"+i))
    }

    val res = Graph.sequential[String](m)
    val cf = res.start("a1")
    cd.await()
    try {
      cf.cancel(true)
    }catch {
      case NonFatal(e) =>
        e.printStackTrace()
    }

    println(total.getCount)
    //total.await()
    Thread.sleep(10000)

    println(cf.get())

  }

  test("sequential"){
    val g  = new Graph
    g.afterPropertiesSet()

    def stage(nm:String) = new IStage[String] {

      override def toString: String = "IStage:"+nm

      override def start(s:String): CompletableFuture[Void] = {
        val f = new CompletableFuture[Void]
        new Thread(){
          override def run(): Unit = {
            Thread.sleep(1000)
            println("["+nm+"] "+s)
            //f.complete(null)
            f.completeExceptionally(new RuntimeException("some "+s))
          }
        }.start()
        f
      }
    }

    val m = new util.LinkedHashMap[String, Object]()
    for(i <- 1 to 3){
      m.put("s"+i, stage("r"+i))
    }

    val res = Graph.sequential[String](m)

    println("start")
    try {
      res.start("b1").get(1, TimeUnit.MINUTES)
    }catch{
      case e:Exception =>
        e.printStackTrace()
        for(s <- e.getSuppressed)s.printStackTrace()
    }
    println("done")
  }

  test("parallel"){
    val g  = new Graph
    g.afterPropertiesSet()

    val i = new AtomicInteger()

    def stage(nm:String) = new IStage[String] {

      override def toString: String = "IStage:"+nm

      override def start(t:String): CompletableFuture[Void] = {
        val f = new CompletableFuture[Void]
        new Thread(){
          override def run(): Unit = {
            println("["+nm+"] " + t+" -->")
            Thread.sleep(1000 * i.incrementAndGet())
            println("<-- ["+nm+"] " + t)
            f.completeExceptionally(new RuntimeException("some "+t))
          }
        }.start()
        f
      }
    }

    val m = new util.LinkedHashMap[String, Object]()
    for(i <- 1 to 10){
      m.put("s"+i, stage("r"+i))
    }

    val res = Graph.parallel[String](m)

    println("start")
    try {
      val state = res.start("b1")
        while(!state.isDone){
          println(state.isCancelled)
          println(state.isCompletedExceptionally)
          Thread.sleep(1000)
          state.cancel(true)
        }
      println("isCancelled: " + state.isCancelled)
      println("isCompletedExceptionally: "+state.isCompletedExceptionally)
        state.get(1, TimeUnit.MINUTES)
    }catch{
      case e:Exception =>
        e.printStackTrace()
        for(s <- e.getSuppressed)s.printStackTrace()
    }
    println("done")
  }

}
