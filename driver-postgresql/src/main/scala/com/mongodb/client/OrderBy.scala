package com.mongodb.client

import com.gratex.bl.database.{DriverContext, PathInfo}
import com.mongodb.client.Database.SqlColumn

import java.util
import scala.collection.mutable
import scala.jdk.CollectionConverters.*

class OrderBy(ds: SqlConnection, ti:PathInfo, columns:Map[String, SqlColumn] = Map.empty) {

  var join: List[String] = Nil

  def as(alias: String): String = {
    alias + " " + join.map(j => " join " + j).mkString(" ") + " "
  }

  def process(nm: String, pref: String, ord: String): String = {
    ti.getType(nm.split("\\.").toList.asJava)
    var cdb = columns.get(nm).map(i => (i, nm))
    if (cdb.isEmpty) {
      val rNm = nm.replace(".", "_")
      cdb = columns.get(rNm).map(i => (i, rNm))
    }
    val lang = DriverContext.language
    if (cdb.isEmpty && lang.isDefined) {
      val rNm = nm.replace(".", "_") + "_"+lang.get
      cdb = columns.get(rNm).map(i => (i, rNm))
    }
    if (cdb.forall(_._1.isJson)) {
      val l = nm.split("\\.").toList.asJava
      if (l.size() > 1 && ti.isReference(l.subList(0, 1))) {
        val r = ti.getReference(l.subList(0, 1))
        val alias = "s" + (join.size + 1)
        val j = Database.schemaName(r.getV1) + " " + alias + " on " + alias + ".\"" + r.getV2 + "\" = " + pref + "\"" + l.get(0) + "\""
        join = j :: join
        "" + (alias + ".\"" + l.subList(1, l.size()).asScala.mkString(".")) + "\" " + ord
      } else {
        val prop = nm

        if (columns != null && columns.nonEmpty && !columns.keySet.exists(s => "data".equalsIgnoreCase(s))) {
          throw new RuntimeException("column " + prop + " (data) not exists in " + ds)
        }
        val pth = Database.toJsonPath(prop)
        s"$pref\"data\" $pth $ord"
      }
    } else {
      //println()
      pref + "\"" + cdb.map( _._2 ).getOrElse(nm) + "\" " + ord
    }
  }

  def applyMap(q: util.Map[String, Object], prefix: String = ""): String = {
    val pref = if (prefix.isEmpty) "" else "\"" + prefix + "\"."

    val res = new mutable.ArrayBuffer[String](q.size())
    for (i <- q.asScala) {
      val o = if (i._2.toString.toInt < 0) "desc" else "asc"
      res += process("" + i._1, pref, o)
    }
    res.mkString(", ")
  }

  def applyList(q: util.List[Object], prefix: String = ""): String = {
    val pref = if (prefix.isEmpty) "" else "\"" + prefix + "\"."

    val res = new mutable.ArrayBuffer[String](q.size())
    for (i <- q.asScala) {
      i match {
        case m: util.Map[_, _] if m.size() == 1 =>
          val h = m.asScala.head
          val o = if (h._2.toString.toInt < 0) "desc" else "asc"
          res += process("" + h._1, pref, o)
      }
    }
    res.mkString(", ")
  }


}
