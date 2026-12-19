package com.mongodb.client

import com.mongodb.BasicDBObject

import java.util
import scala.collection.mutable.ArrayBuffer
import scala.jdk.CollectionConverters.*

object FilterGroup {

  trait Part{
    def toBson() : BasicDBObject
    def sameTree(p:Part) : Boolean
  }

  class SingleFilter(val field:String, val op:String, val value:Part) extends Part{
    override def toBson(): BasicDBObject = new BasicDBObject(field, new BasicDBObject(op, value.toBson()))

    override def sameTree(p: Part): Boolean = p match {
      case sf : SingleFilter => field == sf.field && sf.op == op && value.sameTree(sf.value)
      case _ => false
    }
  }

  class SinglePart(val field:String, val op:String, val options:Object, value:Object) extends Part{

    override def toBson() ={
      val r = new BasicDBObject(field, new BasicDBObject(op, value))
      if(options != null){
        r.put("$options", options)
      }
      r
    }

    def sameTreeValue(v: Object) = {
      if(v == null && value == null) true
      else if(v == null && value != null) false
      else if(v != null && value == null) false
      else if(value.isInstanceOf[util.Collection[_]]){
        if(v.isInstanceOf[util.Collection[_]]){
          val c1 = value.asInstanceOf[util.Collection[_]]
          val c2 = v.asInstanceOf[util.Collection[_]]
          c1.size() == c2.size()
        }else false
      }else true
    }

    override def sameTree(p: Part): Boolean = p match {
      case sp : SinglePart => sp.field == field && sp.op == op && options == sp.options
      case _ => false
    }
  }

  class MultiPart(val op:String, val values:List[Part]) extends Part{

    override def toBson() = {
      val al = new util.ArrayList[Object](values.length)
      for(i <- values) al.add(i.toBson())
      new BasicDBObject(op, al)
    }

    override def sameTree(p: Part): Boolean = p match {
      case mp : MultiPart => mp.op == op && mp.values.length == values.length && mp.values.zipWithIndex.forall(i => i._1.sameTree(values(i._2)))
      case _ => false
    }
  }

  def apply(a: Object): Option[Part] = {
    a match {
      case m: util.Map[_, _] =>
        val v = new ArrayBuffer[Part]()
        var unmatched = false

        for(kv <- m.asInstanceOf[util.Map[String, Object]].asScala if !unmatched){
          val r = kv._1 match {
            case "$and" => applyMulti("$and", kv._2)
            case "$or" => applyMulti("$or", kv._2)
            case f => applySingle(f, kv._2)
          }
          if(r.isDefined){
            v += r.get
          }else{
            unmatched = true
          }
        }

        if(unmatched) None else {
          if (v.length == 1) Some(v(0))
          else{
            val sl = v.sorted((x: Part, y: Part) => comparePars(x, y))
            Some(new MultiPart("$and", sl.toList))
          }
        }

      case _ => None

    }
  }

  def applyMulti(f:String, a:Object): Option[Part] = a match {
    case l : util.Collection[_] =>
      val al = new ArrayBuffer[Part](l.size())
      var skip = false
      for(i <- l.asScala if !skip){
        val v = apply(i.asInstanceOf[Object])
        if(v.isDefined) al += v.get
        else skip = true
      }
      if(skip) None
      else{
        val sl = al.sorted((x: Part, y: Part) => comparePars(x, y))
        Some( new MultiPart(f, sl.toList) )
      }
    case _ => None
  }

  def applySingle(f:String, a:Object): Option[Part] = a match {
    case m: util.Map[_, _] =>
      if(m.size() == 1){
        val h = m.asInstanceOf[util.Map[String, Object]].asScala.head
        Some( new SinglePart(f, h._1, null, h._2) )
      }else if(m.size() == 2 && m.containsKey("$options") && m.containsKey("$regex") ){
        val h = m.asInstanceOf[util.Map[String, Object]]
        Some( new SinglePart(f, "$regex", h.get("$options"), h.get("$regex")) )
      }else None
    case o : Object =>
      Some( new SinglePart(f, "$eq", null, o ) )
  }

  def comparePars(o1: Part, o2: Part): Int = {
    o1 match {
      case sp1 : SinglePart =>
        o2 match {
          case sp2 : SinglePart =>
            if(sp1.field < sp2.field) -1
            else if(sp1.field > sp2.field) 1
            else {
              if(sp1.op < sp2.op) -1
              else if(sp1.op > sp2.op) 1
              else 0
            }
          case _ : SingleFilter => 1
          case _ : MultiPart => 1
        }
      case sf1 : SingleFilter =>
        o2 match {
          case _ : SinglePart => -1
          case sf2 : SingleFilter =>
            if(sf1.field < sf2.field) -1
            else if(sf1.field > sf2.field) 1
            else {
              if(sf1.op < sf2.op) -1
              else if(sf1.op > sf2.op) 1
              else comparePars(sf1.value, sf2.value)
            }
          case _ : MultiPart => 1
        }

      case mp1 : MultiPart =>
        o2 match {
          case _ : SinglePart => -1
          case _ : SingleFilter => -1
          case mp2 : MultiPart =>
            if(mp1.op < mp2.op) -1
            else if(mp1.op > mp2.op) 1
            else {
              if(mp1.values.length < mp2.values.length) -1
              else if(mp1.values.length > mp2.values.length) 1
              else {
                var cmp = 0
                for(i <- mp1.values.zipWithIndex if cmp != 0){
                  cmp = comparePars(i._1, mp2.values(i._2))
                }
                cmp
              }
            }
        }
    }
  }

}
