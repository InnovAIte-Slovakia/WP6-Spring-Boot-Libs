package com.gratex.bson

import org.bson.*
import org.bson.types.Decimal128

import java.time.{ZoneId, ZoneOffset}
import java.util
import scala.jdk.CollectionConverters.*

object Convert {

  def toJava(o:Object): Object =  o match{
    case m: BsonDocument => toJava(m)
    case m: BsonArray => toJava(m)

    case m: BsonDateTime => new java.util.Date(m.getValue)

    case m: BsonString => m.getValue
    case m: BsonBoolean => m.getValue.asInstanceOf[java.lang.Boolean]
    case m: BsonInt32 => m.intValue().asInstanceOf[java.lang.Integer]
    case m: BsonInt64 => m.longValue().asInstanceOf[java.lang.Long]

    case m: BsonDecimal128 => m.bigDecimalValue()
    case m: Decimal128 => m.bigDecimalValue()
    case _: BsonNull => null

    case a => a
  }

  def toJava(m:BsonDocument):util.Map[String, Object] = {
    val n = new util.LinkedHashMap[String, Object](m.size())
    for(e <- m.asScala) n.put(e._1, toJava(e._2.asInstanceOf[Object]))
    n
  }

  def toJava(m:BsonArray):util.List[Object] = {
    val n = new util.ArrayList[Object](m.size())
    for(e <- m.asScala) n.add(toJava(e.asInstanceOf[Object]))
    n
  }

  def toTime(m: java.time.LocalDateTime) : java.util.Date = {
    java.util.Date.from(m.atZone(ZoneId.systemDefault()).toInstant)
  }

  def toTime(m: java.time.LocalDate) : java.util.Date = {
    java.util.Date.from(m.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant)
  }


  def toBson(o:Object): BsonValue =  o match{
    case m: util.Map[_,_] => toBson(m.asInstanceOf[util.Map[String, _]])
    case m: util.List[_] => toBson(m.asInstanceOf[util.List[_]])

    case m: String => new BsonString(m)
    case m: java.lang.Boolean => new BsonBoolean(m)
    case m: java.lang.Integer => new BsonInt32(m)
    case m: java.lang.Long => new BsonInt64(m)

    case m: java.util.Date => new BsonDateTime(m.getTime)
    case m: java.time.LocalDateTime => new BsonDateTime(toTime(m).getTime)
    case m: java.time.LocalDate => new BsonDateTime(toTime(m).getTime)
    case m: java.time.Duration => new BsonInt64(m.toMillis)

    case m: java.math.BigDecimal => new BsonDecimal128(m)
    case m: Decimal128 => new BsonDecimal128(m.bigDecimalValue())
  }

  def toBson(m:util.Map[String,_]):BsonDocument = {
    val n = new BsonDocument(m.size())
    for(e <- m.asScala) n.put(e._1, toBson(e._2.asInstanceOf[Object]))
    n
  }

  def toBson(m:util.List[_]):BsonArray = {
    val n = new BsonArray(m.size())
    for(e <- m.asScala) n.add(toBson(e.asInstanceOf[Object]))
    n
  }

}
