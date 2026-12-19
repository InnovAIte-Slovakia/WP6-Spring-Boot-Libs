package com.gratex.bl.events.handler

import com.gratex.bl.interfaces.events.EventRef

import java.io
import java.time.LocalDateTime

case class Event(component:String, ref:EventRef, created:LocalDateTime, realTime:Boolean) extends Serializable
