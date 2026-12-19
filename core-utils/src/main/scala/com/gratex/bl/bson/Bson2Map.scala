package com.gratex.bl.bson

import com.gratex.bl.utils.filters.BsonPredicate

import java.util
import scala.jdk.CollectionConverters.*

object Bson2Map {

  def apply(bson: Object): util.Map[String, Object] = {
    val filter = BsonPredicate.getBsonPredicate.unEscape(bson)

    val m = new util.HashMap[String, Object]()
    apply(filter.asInstanceOf[util.Map[_,_]], m)
    m
  }

  def apply(q: util.Map[_,_], m:util.HashMap[String, Object]):Unit ={
    for(i <- q.asScala) yield i._1 match {
      case "$and" if i._2.isInstanceOf[util.List[_]] =>
        for(i <- i._2.asInstanceOf[util.List[_]].asScala) {
          i match {
            case n : util.Map[_,_] =>
              apply(n, m)
          }
        }
      case f:String if !f.startsWith("$") =>
        simple(f, i._2.asInstanceOf[Object], m)
    }
  }

  def simple(f:String, obj:Object, m:util.HashMap[String, Object]):Unit ={
    obj match {
      case n:util.Map[_, _] =>
        if(n.size() != 1) throw new IllegalArgumentException("not allowed "+n)
        val h = n.asScala.head
        if(h._1 == "$eq") {
          m.put(f, h._2.asInstanceOf[Object])
        }else if(h._1 == "$in"){
          m.put(f, h._2.asInstanceOf[Object])
        }else throw new IllegalArgumentException("not allowed "+n)

      case a => m.put(f, a)
    }
  }

}
