package com.gratex.bl.boot.utils.filter

import java.net.URLEncoder
import java.{lang, util}
import scala.jdk.CollectionConverters.*

object BsonToRql {

  def urlEncode(p:AnyRef) = URLEncoder.encode(String.valueOf(p), "UTF-8")

  def apply(q:util.Map[String, AnyRef]):String = {
    val cnd = for(i <- q.asScala) yield i._1 match{
      case "$and" if i._2.isInstanceOf[util.List[_]] => andOr(i._2.asInstanceOf[util.List[_]]){ l => l.mkString("&") }
      case "$or" if i._2.isInstanceOf[util.List[_]] => andOr(i._2.asInstanceOf[util.List[_]]){ l => l.mkString("|")}
      case f if !f.startsWith("$") => simple(f, i._2)
    }
    if(cnd.size == 1) cnd.head else cnd.mkString("&")
  }

  def simple(f:String, v:AnyRef):String = v match {
    case m:util.Map[_,_] if m.size() == 1 =>
      simpleMap(f, m.keySet().asScala.head.toString, m.values().asScala.head.asInstanceOf[AnyRef])
    case m:util.Map[_,_] if m.size() == 2 && m.containsKey("$regex") && m.containsKey("$options") =>
      regex(f, m.get("$regex").toString, m.get("$options").toString)
    case a => "eq("+f+","+urlEncode(a)+")"
  }

  def regex(f:String, r:String, opt:String) = opt match {
    case "i" => "rlike"+f+","+urlEncode(r)+",i)"
    case "" => "like"+f+","+urlEncode(r)+")"
  }

  def simpleMap(f:String, op:String, v:AnyRef): String = op match {
    case "$eq" => "eq("+f+","+urlEncode(v)+")"
    case "$ne" => "ne("+f+","+urlEncode(v)+")"
    case "$lt" => "lt("+f+","+urlEncode(v)+")"
    case "$lte" => "le("+f+","+urlEncode(v)+")"
    case "$gt" => "gt("+f+","+urlEncode(v)+")"
    case "$gte" => "ge("+f+","+urlEncode(v)+")"
    case "$regex" => "like("+f+","+urlEncode(v)+")"
    case "$in" if v.isInstanceOf[util.List[_]] => "in("+f+",("+v.asInstanceOf[util.List[AnyRef]].asScala.map(urlEncode).mkString(",")+"))"
    case "$nin" if v.isInstanceOf[util.List[_]] => "nin("+f+",("+v.asInstanceOf[util.List[AnyRef]].asScala.map(urlEncode).mkString(",")+"))"
    case "$exists" => "exists("+f+","+v.asInstanceOf[lang.Boolean]+")"
    case "$elemMatch" if v.isInstanceOf[util.Map[_, _]] => "elemMatch("+f+","+apply(v.asInstanceOf[util.Map[String, AnyRef]])+")"
    case "$not" => "not("+simple(f, v)+")"
  }

  def andOr(v:util.List[_])(f: Seq[AnyRef] => String):String = {
    val cnd = for(i <- v.asScala) yield i match {
      case m: util.Map[_,_] => apply(m.asInstanceOf[util.Map[String, AnyRef]])
    }
    if(cnd.size == 1) cnd.head else f(cnd.toSeq)
  }

}
