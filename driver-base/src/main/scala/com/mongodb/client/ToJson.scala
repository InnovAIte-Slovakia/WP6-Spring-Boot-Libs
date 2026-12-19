package com.mongodb.client

import com.gratex.bl.database.{LocalizedStringType, PathInfo}
import groovy.json.{JsonOutput, JsonSlurper}
import org.bson.types.{Binary, ObjectId}

import java.time.*
import java.util
import scala.jdk.CollectionConverters.*

class ToJson(ti:PathInfo, convert: java.util.function.Function[AnyRef, AnyRef]) {

  def traverse(oo:Object, path:List[String]) :Object = {
    val o = if(oo != null && convert != null && oo.getClass.isRecord) convert.apply(oo) else oo

    o match {
      case mm: util.Map[_, _] =>
        val m = mm.asInstanceOf[util.Map[String, Object]]
        val nm = new util.HashMap[String, Object](m.size())
        for(i <- m.asScala) nm.put(i._1, traverse(i._2, i._1 :: path))
        nm
      case ll: util.List[_] =>
        val l = ll.asInstanceOf[util.List[Object]]
        val nl = new util.ArrayList[Object](l.size())
        for(i <- l.asScala) nl.add(traverse(i, path))
        nl
      case null => null
      case a =>
        ti.getType(path.reverse.asJava) match {
          case PathInfo.Type.String =>
            a match {
              case b: java.lang.String => b
              case x =>
                throw new RuntimeException("String "+x)
            }
          case PathInfo.Type.Boolean =>
            a match {
              case b: java.lang.Boolean => b
            }
          case PathInfo.Type.ObjectId =>
            a match {
              case b: java.lang.String => new ObjectId(b)
            }
          case PathInfo.Type.Binary =>
            a match {
              case b: java.lang.String => new Binary(b)
            }
          case PathInfo.Type.Date =>
            a match {
              case b: java.lang.String => LocalDate.parse(b)
            }
          case PathInfo.Type.Datetime =>
            a match {
              case b: java.lang.String => LocalDateTime.parse(b)
            }
          case PathInfo.Type.DatetimeOffset =>
            a match {
              case b: java.lang.String => ZonedDateTime.parse(b)
            }
          case PathInfo.Type.Time =>
            a match {
              case b: java.lang.String => LocalTime.parse(b)
            }
          case PathInfo.Type.Int =>
            a match {
              case b: java.lang.Number => java.lang.Integer.valueOf(b.intValue())
            }
          case PathInfo.Type.Long =>
            a match {
              case b: java.lang.Number => java.lang.Long.valueOf(b.longValue())
            }
          case PathInfo.Type.Double =>
            a match {
              case b: java.lang.Number => java.lang.Double.valueOf(b.doubleValue())
            }
          case PathInfo.Type.Duration =>
            a match {
              case b: java.lang.Number => Duration.ofMillis(b.longValue())
            }
          case PathInfo.Type.Decimal | PathInfo.Type.Currency =>
            a match {
              case b: java.lang.Number => new java.math.BigDecimal(b.toString)
            }
          case _ => a
        }
    }
  }

  def traverseSql(o:Object, path:List[String]) :Object = {
    o match {
      case mi: util.Map[_, _] =>
        val m = mi.asInstanceOf[util.Map[String, Object]]
        val nm = new util.HashMap[String, Object](m.size())
        for(i <- m.asScala) nm.put(i._1, traverseSql(i._2, i._1 :: path))
        nm
      case ll: util.List[_] =>
        val l = ll.asInstanceOf[util.List[Object]]
        val nl = new util.ArrayList[Object](l.size())
        for(i <- l.asScala) nl.add(traverseSql(i, path))
        nl
      case n: java.lang.Number => n
      case d:Duration => java.lang.Long.valueOf(d.toMillis)
      case o:ObjectId => o.toString
      case o:Binary => o.toString
      case o:LocalDate => o.toString
      case o:LocalDateTime => o.toString
      case o:LocalTime => o.toString
      case o:LocalizedStringType => o.getValue
      case a => a
    }
  }

  def toSql(o:Object): String = {
    val t = traverseSql(o, Nil)
    JsonOutput.toJson(t)
  }

  def fromSql(o:String): util.Map[String, Object] = {
    val m = new JsonSlurper().parseText(o)
    //traverse(m, Nil).asInstanceOf[util.Map[String, Object]]
    m.asInstanceOf[util.Map[String, Object]]
  }

}
