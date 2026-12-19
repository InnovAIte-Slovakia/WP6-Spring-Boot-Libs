package com.gratex.bl.events

import java.io.File
import scala.io.Source

object RangeParse {

  def main(args:Array[String]):Unit = {
    val s = Source.fromFile(new File("logs/debug/b"), "UTF-8")

    var ll : List[List[Long]] = Nil

    s.getLines().foreach{ l =>
      val i = l.indexOf("Range(")
      if(i > 0 && l.contains("Started")){
        val z = l.substring(l.indexOf("<", i)+1, l.indexOf(">", i)).split("\\,").map(_.trim.toLong).toList
        ll = z :: ll
      }
    }

    val x = ll.sortBy(_.head).flatten
    println(x == x.sorted)

  }

}
