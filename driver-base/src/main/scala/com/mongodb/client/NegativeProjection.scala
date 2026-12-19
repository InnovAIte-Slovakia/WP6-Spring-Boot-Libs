package com.mongodb.client

import java.util
import scala.collection.mutable
import scala.jdk.CollectionConverters.*

class NegativeProjection(props:Set[List[String]]) {
  val reverseProps = props.map(_.reverse)

  def traverse(o:Object, p:List[String]):Unit = {
    o match {
      case m:util.Map[_, _] =>
        val mm = m.asInstanceOf[util.Map[String, Object]]
        val toRempve = mutable.ArrayBuffer[String]()

        for(e <- mm.asScala){
          val np = e._1 :: p
          if(reverseProps.contains(np)){
            toRempve += e._1
          }else{
            traverse(e._2, np)
          }
        }

        for(i <- toRempve) mm.remove(i)
      case c:util.Collection[_] =>
        for(i <- c.asInstanceOf[util.Collection[Object]].asScala){
          traverse(i, p)
        }
      case _ =>
    }
  }

  def apply(m:util.Map[String, Object]) : util.Map[String, Object] = {
    traverse(m, Nil)
    m
  }

}
