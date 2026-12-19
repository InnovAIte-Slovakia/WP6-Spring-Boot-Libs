package com.gratex.bl.boot.utils.filter

import com.gratex.rqlAntlr.xpath.*

import java.{lang, util}
import scala.jdk.CollectionConverters.*

/**
 * Very important implementation of mongo query on memory objects
 * allows to write business code transparently regardless of caching mode of underlying repository
 */
object BsonFilter {

  def toXpath(p:String) = p.replace(".", "/")

  def apply(q:util.Map[String, AnyRef]):XNode = {
    val cnd = for(i <- q.asScala) yield i._1 match{
      case "$and" if i._2.isInstanceOf[util.List[_]] => andOr(i._2.asInstanceOf[util.List[_]]){ l => new XAnd(l)}
      case "$or" if i._2.isInstanceOf[util.List[_]] => andOr(i._2.asInstanceOf[util.List[_]]){ l => new XOr(l)}
      case "$not" if i._2.isInstanceOf[util.Map[_,_]] => new XNot(apply(i._2.asInstanceOf[util.Map[String, AnyRef]]))
      case f if !f.startsWith("$") => simple(f, i._2)
    }
    if(cnd.size == 1) cnd.head else new XAnd(cnd.toList.asJava.asInstanceOf[util.List[AnyRef]])
  }

  def simple(f:String, v:AnyRef):XNode = v match {
    case m:util.Map[_,_] if m.size() == 1 =>
      simpleMap(f, m.keySet().asScala.head.toString, m.values().asScala.head.asInstanceOf[AnyRef])
    case m:util.Map[_,_] if m.size() == 2 && m.containsKey("$regex") && m.containsKey("$options") =>
      regex(f, m.get("$regex").toString, m.get("$options").toString)
    case a =>
      a match {
        case m: util.Map[_,_] if m.keySet().asScala.forall(_.toString.startsWith("$")) =>
          val l = new util.ArrayList[Object]()
          for(kv <- m.asScala) l.add(simpleMap(f, kv._1.toString, kv._2.asInstanceOf[Object]))
          new XAnd(l)
        case va =>
          new XEq("[]"+toXpath(f), va)
      }
  }

  def regex(f:String, r:String, opt:String) = new XLike("[]"+toXpath(f), r, opt)

  def simpleMap(f:String, op:String, v:AnyRef): XNode = op match {
    case "$eq" => new XEq("[]"+toXpath(f), v)
    case "$ne" => new XNe("[]"+toXpath(f), v)
    case "$lt" => new XLt("[]"+toXpath(f), v)
    case "$lte" => new XLe("[]"+toXpath(f), v)
    case "$gt" => new XGt("[]"+toXpath(f), v)
    case "$gte" => new XGe("[]"+toXpath(f), v)
    case "$regex" => new XLike("[]"+toXpath(f), v.toString, "")
    case "$in" if v.isInstanceOf[util.Collection[_]] => new XIn(toXpath(f), toList( v.asInstanceOf[util.Collection[AnyRef]]))
    case "$nin" if v.isInstanceOf[util.Collection[_]] => new XNin(toXpath(f), toList( v.asInstanceOf[util.Collection[AnyRef]]))
    case "$exists" => new XIsNull(toXpath(f), v.asInstanceOf[lang.Boolean])
    case "$elemMatch" if v.isInstanceOf[util.Map[_, _]] => new XElemMatch(toXpath(f), apply(v.asInstanceOf[util.Map[String, AnyRef]]))
    case "$not" => new XNot( simple(f, v) )
  }

  def toList(c: util.Collection[AnyRef]) : util.List[AnyRef] = c match {
    case l :util.List[AnyRef] => l
    case a =>
      val l = new util.ArrayList[AnyRef](a.size())
      l.addAll(a)
      l
  }

  def andOr(v:util.List[_])(f: util.List[AnyRef] => XNode):XNode = {
    val cnd = for(i <- v.asScala) yield i match {
      case m: util.Map[_,_] => apply(m.asInstanceOf[util.Map[String, AnyRef]])
    }
    if(cnd.size == 1) cnd.head else f(cnd.toList.asJava.asInstanceOf[util.List[AnyRef]])
  }

}
