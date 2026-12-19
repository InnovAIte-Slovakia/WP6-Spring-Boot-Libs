package com.mongodb.client

import com.gratex.bl.database.AggregateBson.BsonLookup
import com.gratex.bl.database.{AggregateBson, PathInfo, SqlCursor, SqlQuery}
import com.gratex.rqlAntlr.xpath.XSelect
import org.bson.Document

import java.sql.ResultSet
import java.util
import scala.jdk.CollectionConverters.*

object Aggregation {

  class JoinPart(l:BsonLookup, ab: AggregateBson, coll:Collection, ind:Int){
    val info = ab.info(l.name)
    val joinColl = Database.tableStructure(info.collection, coll).filter(nm => nm._1 != "data" &&  nm._1 != "id" &&  nm._1 != "version")

    def select() = {
      if(l.select == null || l.select.isEmpty){
        (s"t$ind.data" :: joinColl.keys.toList.map(c => s"t$ind.\"$c\"")).mkString(",")
      }else{
        l.select.asScala.map{ s =>
          if(joinColl.contains(s)) s"t$ind.$s" else s"t$ind.data ${Database.toJsonPath(s)} )"
        }.mkString(",")
      }
    }

    val path = l.name.split("\\.")

    val paths = if(l.select == null) Nil
    else l.select.asScala.map{ k =>
      val p = k.split("\\.")
      val isObj = info.pathInfo.isArray(p.toList.asJava) || info.pathInfo.getType(p.toList.asJava) == PathInfo.Type.Object
      (p, isObj)
    }.zipWithIndex.toList

    def docPath(d:util.Map[String, Object], p:Array[String]) = {
      var act = d
      for(i <- p){
        val d = act.get(i)

        if(!d.isInstanceOf[util.Map[_, _]]){
          val doc = new Document
          act.put(i, doc)
          act = doc
        }else {
          act = d.asInstanceOf[util.Map[String, Object]]
        }
      }
      act
    }

    def select(rs:ResultSet, ind:Int, d:Document) = {

      if(l.select == null || l.select.isEmpty){
        val json = rs.getString(ind)

        var x:Option[util.Map[String, Object]] = None
        if(json != null) {
          x = Some(docPath(d, path))
          val map = coll.toJson().fromSql(json)
          x.get.putAll(map)
        }

        var off = 1
        for(i <- joinColl){
          val v = rs.getObject(ind + off)
          if(v != null){
            if(x.isEmpty) x = Some(docPath(d, path))
            x.get.put(i._1, v)
          }
          off += 1
        }

        1 + joinColl.size
      } else{
        for(i <- paths){
          val obj = rs.getObject(i._2 + ind)

          if(obj != null) {
            val act = docPath(d, path)

            if (i._1._2) {
              val map = coll.toJson().fromSql(obj.toString)

              val dx = docPath(act, i._1._1.dropRight(1))
              dx.put(i._1._1.last, map)
            } else {
              val dx = docPath(act, i._1._1.dropRight(1))
              dx.put(i._1._1.last, obj)
            }
          }

        }

        l.select.size()
      }
    }

    def join() = {

      val snm = Database.schemaName(info.collection)
      val joinColl = Database.tableStructure(info.collection, coll)

      val toColl = if(joinColl.contains(info.foreignField)){
        s"t$ind.\"${info.foreignField}\""
      }else if(joinColl.contains(info.foreignField.replace(".", "_"))){
        val r = info.foreignField.replace(".", "_")
        s"t$ind.\"$r\""
      }else{
        s"t$ind.data -> ${Database.toJsonPath(info.foreignField) } "
      }

      if(coll.dbColumns().contains(path.mkString(".")) || coll.dbColumns().contains(path.mkString("_"))){
        s"left join $snm t$ind on t.${l.name} = $toColl"
      }else {
        if (coll.mi.pathInfo().isArray(path.toList.asJava)) {
          s""" jsonb_array_elements(t.data ${Database.toJsonPath(l.name)} ) as ta$ind
             |left join $snm t$ind on ta$ind.arrId = $toColl
             |""".stripMargin.trim
        } else {
          s"left join $snm t$ind on t.data ${Database.toJsonPath(l.name)} = $toColl"
        }
      }
    }

    def where() = {
      if(l.query ==  null) None
      else{
        val r = new Query(this.coll, info.pathInfo, coll.dbColumns(), "t"+ind)
        Some(r.apply(l.query))
      }
    }

  }

  def apply(ab: AggregateBson, count:Boolean, coll:Collection,
              qWhere:Option[util.Map[String,Object]], qSort:Option[util.Map[String,Object]],
              limit:Long, skip:Long, xSelect:Option[XSelect] ): AbstractAggregateIterable = {

    val parts = ab.lookups.asScala.zipWithIndex.map{ l =>
      new JoinPart(l._1, ab, coll, l._2)
    }

    val cols = coll.dbColumns().filter(nm => nm._2.definition == null && nm._1 != "data" && nm._1 != "version" && nm._1 != "id")
    val selCols = "t.data" :: cols.keys.toList.map(c => "t."+c+"")

    val sqlSelect = ( selCols ::: parts.map(_.select()).toList ).mkString(", ")
    val sqlJoin = parts.map(_.join()).mkString("\n    ")

    val where = parts.map(_.where())
    val sqlWhere = where.flatMap(_.map(_.sql)).mkString(" and ")
    val sqlCond = if(sqlWhere.isEmpty) "" else "where "+sqlWhere

    val offset = if(skip > 0 && !count) s" OFFSET  $skip ROWS" else ""
    val fetch = if(limit > 0 && !count){
      if(skip > 0) s" FETCH NEXT $limit ROWS ONLY"
      else s" OFFSET 0 ROWS FETCH NEXT $limit ROWS ONLY"
    }else ""

    val wh = qWhere.map{ q =>
      val i = coll.query("t").apply(q)
      val prefix = if(sqlWhere.isEmpty) " where " else " and "
      (prefix+i.sql, i.params)
    }

    val sqlCnd = wh.map(_._1).getOrElse("")

    val order = qSort.map{ s =>
      " order by "+coll.orderBy().applyMap(s, "t")
    }.getOrElse{
      if((offset.nonEmpty || fetch.nonEmpty) && !count) " order by t.id "
      else ""
    }

    val sqlSel = if(count) " count(*) " else sqlSelect

    val snm = Database.schemaName(coll.nm)
    val queryStr =s"""
         |select $sqlSel
         |  from $snm t
         |    $sqlJoin
         |    $sqlCond $sqlCnd $order $offset $fetch
         |""".stripMargin.trim


    val params = where.flatMap(_.map(_.params)).flatten ++ wh.map(_._2).getOrElse(Nil)
    if ( SqlQuery.logger.isTraceEnabled)
      SqlQuery.logger.trace("sql: "+Debug.debugParams(queryStr, params.toList))

    if(count){

      () => {
        import com.gratex.*
        val cnt: Long = coll.session { c =>
          c.prepareStatement(queryStr) | { ps =>
            for (p <- params.zipWithIndex) ps.setObject(p._2 + 1, Query.convertToJdbcJson(p._1) )

            ps.executeQuery() | { rs =>
              if (rs.next()) rs.getLong(1)
              else 0L
            }

          }
        }

        val l = new util.ArrayList[Document](1)
        l.add(new Document("count", java.lang.Long.valueOf(cnt)))
        val it = l.iterator()

        new MongoCursor[Document] {
          override def close(): Unit = {}
          override def hasNext: Boolean = it.hasNext
          override def next(): Document = it.next()
        }
      }

    }else {

      () => {
        val ses = coll.session()
        val con = if (ses == null) {
          val c = coll.newConnection()
          c.setAutoCommit(true)
          c
        } else ses

        val ps = con.prepareStatement(queryStr)
        for (p <- params.zipWithIndex) ps.setObject(p._2 + 1, Query.convertToJdbcJson(p._1) )

        val rs = ps.executeQuery()

        new MongoCursor[Document] with SqlCursor {
          override def getQueryString: String = queryStr

          var isNext:Boolean = rs.next()

          override def hasNext(): Boolean = isNext

          override def next(): Document = {
            if(!isNext){
              throw new NoSuchElementException()
            }

            try{
              doNext()
            }finally {
              isNext = rs.next()
            }
          }

          def doNext(): Document = {
            val d = new Document()

            val sm = rs.getString(1)
            if(sm != null) {
              val m = coll.toJson().fromSql(sm)
              d.putAll(m)
            }

            var ind = 2
            for(x <- cols){
              val v = rs.getObject(ind)
              if(v != null){
                d.put(x._1, v)
              }
              ind +=1
            }

            for (p <- parts) {
              ind += p.select(rs, ind, d)
            }

            val rx1 = xSelect.map { sel =>
              sel.apply(d) match {
                case d: Document => d
                case m: util.Map[_, _] =>
                  new Document(m.asInstanceOf[util.Map[String, Object]])
              }
            }.getOrElse(d)

            rx1
          }

          override def close(): Unit = {
            try {
              rs.close()
            } finally {
              try {
                ps.close()
              } finally {
                if (ses == null) {
                  con.close()
                }
              }
            }
          }

        }

      }
    }
  }

}
