package com.gratex.bl.boot.cache

import com.google.common.util.concurrent.AtomicDouble

import java.util.concurrent.atomic.{AtomicInteger, AtomicLong}
//import io.micrometer.core.instrument.{Counter, MeterRegistry}
import com.gratex.bl.observability.ObservabilityProvider

import java.util

class FullDataCacheStats {

  private val loadCount = new AtomicLong
  private val loadTime = new AtomicLong

  def addLoadTime(time: Long):Unit = {
    loadCount.incrementAndGet
    loadTime.addAndGet(time)
  }

  def stats: Object = {
    if(loadCount.get() == 0) null
    else {
      val m = new util.HashMap[String, Long]
      m.put("loadCount", loadCount.get)
      m.put("loadTime", loadTime.get)
      m
    }
  }

  val widow = 5 * 60

  val hitCount = new AtomicInteger(0)
  val hitAvg = new AtomicDouble(0)

  val size = new AtomicInteger(0)
  val resetCount = new AtomicInteger(0)

  def size(c:Int):Unit = {
    size.set(c)
  }

  val start = new AtomicLong(System.currentTimeMillis())

  def hit():Unit = {
    val c = hitCounter
    for(x <- c) x.incrementAndGet()

    val cnt = hitCount.incrementAndGet().doubleValue()

    val t0 = start.get().doubleValue()
    val t1 = System.currentTimeMillis().doubleValue()
    val td = (t1 - t0)/ 1000d

    val avg = cnt / td

    hitAvg.set(avg)

    if(td > widow ) startReset()
  }

  def startReset():Unit = {
    start.set(System.currentTimeMillis())
    hitCount.set(0)
  }

  def reset():Unit = {
    resetCount.incrementAndGet()

    startReset()
    size.set(0)
  }

  @volatile
  var hitCounter: Option[AtomicInteger] = None

  def register(mr: ObservabilityProvider, nm:String):Unit = {
    //mr.counter("enumCache-"+nm+"-resets", resetCount)
    //mr.counter("enumCache-"+nm+"-size", size)

    if(mr != null) {
      hitCounter = Some(new AtomicInteger())
    }
    //mr.gauge("enumCache-"+nm+"-hit", hitCount)
    //mr.counter("enumCache-"+nm+"-hit-avg", hitAvg)
  }

}

class DataCacheStats extends FullDataCacheStats{

  val missCount = new AtomicInteger(0)
  val missAvg = new AtomicDouble(0)

  def miss():Unit = {
    for(x <- missCounter) x.incrementAndGet()

    val cnt = missCount.incrementAndGet().doubleValue()

    val t0 = start.get().doubleValue()
    val t1 = System.currentTimeMillis().doubleValue()
    val td = (t1 - t0)/ 1000d

    val avg = cnt / td

    missAvg.set(avg)
 //   for(x <- avgCounter) x.set(avg)

    if(td > widow ) startReset()
  }

  override def startReset(): Unit = {
    super.startReset()
    missCount.set(0)
  }

  def inc():Unit = {
    size.incrementAndGet()
  }

  @volatile
  var missCounter: Option[AtomicInteger] = None

/*  @volatile
  var avgCounter: Option[FloatHistogram] = None*/

  override def register(mr: ObservabilityProvider, nm: String): Unit = {
    super.register(mr, nm)

    if(mr != null) {
      missCounter = Some(new AtomicInteger())
 //     avgCounter = Some(mr.floatHistogram("enumCache-" + nm + "-avg"))
    }
    //mr.gauge("enumCache-"+nm+"-miss", hitCount)
    //mr.counter("enumCache-"+nm+"-miss-avg", missAvg)
  }
}
