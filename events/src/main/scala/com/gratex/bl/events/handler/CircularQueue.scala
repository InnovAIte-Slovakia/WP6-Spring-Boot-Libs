package com.gratex.bl.events.handler

import java.util
import scala.jdk.CollectionConverters.*

class CircularQueue(maxSize:Int) {

  val l = new util.LinkedList[Boolean]()

  def add(v:Boolean):Unit={
    l.synchronized{
      if(l.size() >= maxSize) l.removeFirst()
      l.add(v)
    }
  }

  def fill(v:Boolean):Unit = {
    l.synchronized{
      l.clear()
      for(i <- 0 until maxSize){
        l.add(v)
      }
    }
  }

  def errors():Int = {
    var cnt = 0
    l.synchronized{
      for(i <- l.asScala if !i) cnt += 1
    }
    cnt
  }

}
