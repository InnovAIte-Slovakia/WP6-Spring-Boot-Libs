package com.gratex.bl.boot.utils.filter

import com.gratex.rqlAntlr.xpath.{XNode, XSelect}

import java.util
import scala.jdk.CollectionConverters.*

object BsonProjection {

  def apply(p:Object):XSelect = {
    p match{
      case m: util.Map[String, Number] =>
        val mm = m.asScala
        val isOne = mm.values.forall( i => i.intValue() == 1 )
        if(isOne){
          new XSelect(mm.keySet.toList.asJava).nodeMode()
        }else{
          null
        }
      case _ =>
        null
    }
  }

}
