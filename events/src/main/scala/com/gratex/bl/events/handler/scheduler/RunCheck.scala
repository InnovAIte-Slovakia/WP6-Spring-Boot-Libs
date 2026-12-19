package com.gratex.bl.events.handler.scheduler

import com.gratex.bl.events.{AkkaEventService, EventSystem}
import org.slf4j.LoggerFactory

import java.util.concurrent.atomic.AtomicBoolean

trait RunCheck {
  val log = LoggerFactory.getLogger(classOf[AkkaEventService])

  val running = new AtomicBoolean()

  def run(f: => Unit):Boolean = {
    if(EventSystem.closing) return false

    val active = running.compareAndSet(false, true)
    if(active) {
      EventSystem.workerPool.get.submit(new Runnable {
        override def run(): Unit = {
          try{ f
          }finally{
            running.set(false)
          }
        }
      })
    }
    active
  }

}
