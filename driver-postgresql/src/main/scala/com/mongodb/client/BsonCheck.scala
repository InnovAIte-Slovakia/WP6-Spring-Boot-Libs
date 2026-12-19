package com.mongodb.client

import scala.jdk.CollectionConverters.*

object BsonCheck {

  def apply(o:Any): Unit   = {
    o match {
      case m : java.util.Map[_,_] =>
        for((k,v) <- m.asScala) {
          BsonCheck(k)
          BsonCheck(v)
        }
      case l : java.util.Collection[_] =>
        for(v <- l.asScala) {
          BsonCheck(v)
        }

      case a =>
        if(a != null){
          check(a.toString)
        }
    }
  }

  def check(s:String): Unit = {
    for(c <- s){
      val ld = Character.isLetterOrDigit(c)
      if(!ld){
        val sep = Set('.','_','/','+','-','!','*','%','$','^','@','&','|','~').contains(c)
        if(!sep){
          throw new IllegalArgumentException(s"Invalid character '$c' in string '$s'")
        }
      }
    }
  }

}
