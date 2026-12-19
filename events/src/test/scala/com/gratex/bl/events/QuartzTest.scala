package com.gratex.bl.events

import com.gratex.bl.events.quartz.CronExpression
import org.junit.jupiter.api.Test
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

import java.util.Date

class QuartzTest extends should.Matchers {

  @Test
  def exprTest() = {
    val exp = new CronExpression("0 0/30 1,2 ? * * *")
    var d = exp.getTimeAfter(new Date())
    for(i <- 1 to 10){
      println(d)
      d = exp.getTimeAfter(d)
    }
  }

  @Test
  def runAsync() = {
    val s = new AkkaQuartzService()
    s.afterPropertiesSet()

//    s.add("test",  "0 0/1 * * * ?", () => {
//      println("test "+Thread.currentThread()+" "+System.currentTimeMillis())
//    })
//
//    println("run "+Thread.currentThread()+" "+System.currentTimeMillis())
//    s.runAsync("test")
//
//    Thread.sleep(1000)
  }

}
