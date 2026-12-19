package com.gratex.bl.events.quartz

import com.gratex.bl.events.EventSystem
import com.gratex.bl.interfaces.cron.CronTask

import java.util.{Date, TimeZone}
//import com.gratex.bl.monitor.StateImpl
//import org.quartz.CronExpression

object CronJob{

  def apply(id: String, cron: String, tz: TimeZone, task: CronTask):CronJob = {
    val expr = new CronExpression(cron)
    if(tz != null) expr.setTimeZone(tz)
    new CronJob(id, expr, task)
  }

}

class CronJob(val id:String, cron:CronExpression, val task:CronTask){
  if(id.isEmpty) throw new IllegalArgumentException("id is empty")

  def apply(from:Date, to:Date):Unit={
    if(EventSystem.closing) return

    val nt = cron.getTimeAfter(from)
    if(nt != null && nt.compareTo(to) <= 0){
      EventSystem.workerPool.get.submit(task)
    }
  }

}
