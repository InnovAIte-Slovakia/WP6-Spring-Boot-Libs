/* package com.gratex.bl.events.client

import java.util

import com.gratex.bl.interfaces.events.{EndpointRef, EvalEventSource, EventRef}
import java.time.LocalDateTime

class TestEvalEventSource extends EvalEventSource{
  override val componentId = "testSource"

  override def eval(event: EventRef, created: LocalDateTime, realTime:Boolean): Unit = {
    println(event)
  }

  override def pull(threshold: LocalDateTime, n: Int, running: util.Set[EndpointRef]): util.List[EventRef] = {
    null
  }

}
*/