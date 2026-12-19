package com.gratex.bl.events.handler

import com.gratex.bl.events.EventSystem
import com.gratex.bl.interfaces.events.{EvalEventSource, EventComponent, EventHandler}
import com.gratex.bl.log.MdcLog
import com.gratex.bl.scope.ExecutionScopeRunnable

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap


object EventExecutor {

  val handlers = new ConcurrentHashMap[String, EventHandler]()

  //  val delta = new AtomicLong(0)

  /* def zeroDelta() = {
    val d = delta.get()
    delta.addAndGet(-d)
    d
  } */

  def apply(s:EventHandler):Unit={
    val id = s.componentId()
    if(id == null || id.trim.isEmpty) throw new RuntimeException("undefined id for: "+s)

    val old = handlers.put(id.trim, s)
    if(old != null) throw new RuntimeException("duplicate id for: "+s+" "+old)
  }

  /** real-time events su < -1.min {@see EventSource} */
  def apply(e:Event):Unit={
    val uuid = UUID.randomUUID().toString.replace("-", "")
    MdcLog.setClientCallId(uuid)
    try{
      if(e.realTime){
        EventSystem.log.info("RealTimeEvent executing " + e + " : " + uuid)
      }else{
        EventSystem.log.info("Event executing "+e+" : "+uuid)
      }

      val eh = handlers.get(e.component)
      new ExecutionScopeRunnable() {
        override protected def doRun(): Unit = {

          eh.eval(e.ref, e.created, e.realTime)
        }
      }.run()

    }finally {
      MdcLog.setClientCallId("")
    }
  }

}
