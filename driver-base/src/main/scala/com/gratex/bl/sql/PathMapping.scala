package com.gratex.bl.sql

import java.util
import scala.jdk.CollectionConverters.*

object PathMapping {

  def apply(x:String) : java.util.List[String] = {
    val z = ( if(x.startsWith("_")) x.substring(1) else x ).replace("_", ".")
    val jpth = new util.ArrayList[String](z.split("\\.").toList.asJava)
    if(x.startsWith("_")){
      jpth.set(0, "_" + jpth.get(0))
    }
    jpth
  }

}
