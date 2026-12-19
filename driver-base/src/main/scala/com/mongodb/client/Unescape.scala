package com.mongodb.client

import com.mongodb.BasicDBObject
import org.bson.*

import java.{lang, util}
import scala.jdk.CollectionConverters.*

object Unescape {

  def apply(b:Object): Object = b match {
    case i: BsonInt64 => java.lang.Long.valueOf(i.longValue())
    case i: BsonInt32 => java.lang.Integer.valueOf(i.intValue())
    case i: BsonDecimal128 => i.bigDecimalValue()

    case i: BsonBoolean => lang.Boolean.valueOf(i.getValue)
    case i: BsonString => i.getValue
    case i: AnyBson => i.value()
    case i: BsonDateTime => java.lang.Long.valueOf(i.getValue)

    case d: BsonDocument =>
      val n = new BasicDBObject(d.size())
      for(kv <- d.entrySet().asScala){
        n.put(kv.getKey, apply(kv.getValue))
      }
      n
    case l: java.util.List[_] =>
      val n = new util.ArrayList[Object](l.size())
      for(kv <- l.asScala){
        n.add(apply(kv.asInstanceOf[Object]))
      }
      n
    case a => a
  }

}
