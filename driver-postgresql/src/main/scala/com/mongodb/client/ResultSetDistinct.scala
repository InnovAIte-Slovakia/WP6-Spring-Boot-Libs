package com.mongodb.client

import com.gratex.*
import com.gratex.bl.database.{SqlCursor, SqlQuery}
import com.mongodb.client.model.Collation
import org.bson.Document
import org.bson.conversions.Bson

import java.util
import scala.util.control.NonFatal

class ResultSetDistinct[T >: Null](fieldName: String, filter: Bson, resultClass: Class[_], coll:Collection) extends DistinctIterable[T]{
  override def collation(collation: Collation): DistinctIterable[T] = this

  override def iterator(): MongoCursor[T] = {
    val wh = if(coll.emptyFilter(filter)) None else Some(coll.query().apply(filter.asInstanceOf[util.Map[String, Object]]))
    val where = wh.map(w => " where "+w.sql).getOrElse("")

    val snm = Database.schemaName(coll.nm)

    val prop = Database.toJsonPath(fieldName)
    val sql = s"select DISTINCT data $prop from $snm $where"

    val dSql = Debug.debugParams(sql, wh.map(_.params).getOrElse(Nil))
    if (SqlQuery.logger.isTraceEnabled)
      SqlQuery.logger.trace("sql: "+dSql)

    val ses = coll.session()
    val con = if(ses == null){
      val c = coll.newConnection()
      c.setAutoCommit(true)
      c
    } else ses

    val ps = con.prepareStatement(sql)
    try {
      for (w <- wh) w.setParams(ps, 1)

      val rs = ps.executeQuery()

      new MongoCursor[T] with SqlCursor{
        override def getQueryString: String = dSql

        var isNext:Boolean = rs.next()

        override def hasNext(): Boolean = isNext

        override def next(): T = {
          if(!isNext){
            throw new NoSuchElementException()
          }

          try{
            doNext()
          }finally {
            isNext = rs.next()
          }
        }

        def doNext(): T = {
          val obj = rs.getObject(1)
          if (resultClass == classOf[java.lang.String]) {
            val str: String = obj match {
              case n: java.lang.String => n
              case null => null
              case n => n.toString
            }
            str.asInstanceOf[T]
          } else if (resultClass == classOf[java.math.BigDecimal]) {
            val dec: java.math.BigDecimal = obj match {
              case n: java.lang.String => new java.math.BigDecimal(n)
              case null => null
              case n => new java.math.BigDecimal(n.toString)
            }
            dec.asInstanceOf[T]
          } else if (resultClass == classOf[java.lang.Boolean]) {
            val b: java.lang.Boolean = obj match {
              case n: java.lang.Boolean => n
              case null => null
              case n => java.lang.Boolean.parseBoolean(n.toString)
            }
            b.asInstanceOf[T]
          } else {
            throw new IllegalArgumentException("unsupported " + resultClass)
          }
        }

        override def close(): Unit = {
          try {
            rs.close()
          } finally {
            try {
              ps.close()
            } finally {
              if(ses == null){
                con.close()
              }
            }
          }
        }

      }

    } catch {
      case NonFatal(exc) =>
        ps.close()
        if(ses == null){
          con.close()
        }
        throw exc
    }

  }

  override def first(): T = {
    iterator()|{ i =>
      if(i.hasNext) i.next()
      else null
    }
  }

}
