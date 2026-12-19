package com.gratex.bl.events.ranges

import com.gratex.bl.events.{AkkaEventService, EventSystem}
import com.gratex.bl.scope.ExecutionScopeRunnable

import java.io.StringWriter
import java.util.concurrent.CompletableFuture
import java.util.concurrent.atomic.AtomicBoolean
import scala.concurrent.duration.{Duration, FiniteDuration}
import scala.jdk.CollectionConverters.*

object TimeoutingRunnable{

  @volatile
  private var timeouted:Boolean = false

  def isDown(): Boolean = timeouted

  def timeout():Unit = {

    val el = Thread.getAllStackTraces()

    for(e <- el.entrySet().asScala){
      val sw = new StringWriter()
      sw.append("stacktrace after timeout:\n")

      sw.append(e.getKey().getName()+" "+e.getKey().getId()+"\n")
      for(se <- e.getValue()) sw.append("  "+se.getClassName()+"."+se.getMethodName()+" "+se.getFileName()+":"+se.getLineNumber()+"\n")
      sw.append("\n")

      EventSystem.log.error(sw.toString)
    }

    timeouted = true
  }

}

abstract class TimeoutingRunnable(delay: FiniteDuration) extends ExecutionScopeRunnable{

  override protected def doRun(): Unit = {
    val cf = AtomicBoolean(false)
    val cnc = EventSystem.system.scheduler.scheduleOnce(delay, new Runnable{
      override def run(): Unit = {
        if(!cf.get()){
          TimeoutingRunnable.timeout()
        }
      }
    })(EventSystem.system.dispatcher)

    try {
      timedRun()
    }finally {
      cf.set(true)
      cnc.cancel()
    }
  }

  def timedRun():Unit

}
