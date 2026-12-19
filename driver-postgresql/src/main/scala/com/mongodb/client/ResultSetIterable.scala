package com.mongodb.client

import com.gratex.*
import com.gratex.bl.database.{PathInfo, SqlCursor, SqlQuery}
import com.gratex.bl.sql.PathMapping
import com.gratex.rqlAntlr.xpath.XSelect
import com.mongodb.client.model.Collation
import groovy.json.JsonSlurper
import org.bson.Document
import org.bson.conversions.Bson
import org.bson.types.{Binary, ObjectId}
import org.postgresql.util.PGobject

import java.sql.ResultSet
import java.time.{Duration, LocalDate, LocalDateTime, LocalTime}
import java.util
import scala.collection.mutable
import scala.jdk.CollectionConverters.*
import scala.util.control.NonFatal

class ResultSetIterable(template:Option[SqlQuery], filter: Bson, coll:Collection, options:SqlOptions) extends FindIterable[Document]{
  override def comment(comment: String): FindIterable[Document] = this
  override def collation(collation: Collation): FindIterable[Document] = this
  override def modifiers(modifiers: Bson): FindIterable[Document] = this

  var projection:Option[Bson] = None

  override def projection(p: Bson): FindIterable[Document] = {
    BsonCheck(p)
    projection = Option(p)
    this
  }

  var sort:Option[Bson] = None

  override def sort(s: Bson): FindIterable[Document] = {
    BsonCheck(s)
    sort = Option(s)
    this
  }

  var limit:Int = -1

  override def limit(lim: Int): FindIterable[Document] = {
    limit = if(lim >= 0) lim else -1
    this
  }

  var skip:Int = -1

  override def distinctSelect(): FindIterable[Document] = {
    isDistinct = true
    this
  }

  override def skip(skp: Int): FindIterable[Document] = {
    skip = if(skp >= 0) skp else -1
    this
  }

  var isDistinct = false

  override def distinct(): FindIterable[Document] = {
    isDistinct = true
    this
  }

  var isNoLock = false

  override def noLock(): FindIterable[Document] = {
    isNoLock = true
    this
  }

  var hints:Option[Bson] = None

  override def hint(hint: Bson): FindIterable[Document] = {
    hints = Option(hint)
    this
  }

  def hasExpr(q: util.Map[String, Object]): Boolean = {
    var b = false
    for (i <- q.asScala if !b) {
      i._1 match {
        case "$expr" if i._2.isInstanceOf[util.Map[_, _]] =>
          b = true
        case "$and" if i._2.isInstanceOf[util.List[_]] =>
          b = b || hasExpr(i._2.asInstanceOf[util.List[_]])
        case "$or" if i._2.isInstanceOf[util.List[_]] =>
          b = b || hasExpr(i._2.asInstanceOf[util.List[_]])
        case "$not" if i._2.isInstanceOf[util.Map[_, _]] =>
          b = b || hasExpr(i._2.asInstanceOf[util.Map[String, Object]])
        case _ =>

      }
    }
    b
  }

  def hasExpr(v: util.List[_]): Boolean = {
    var b = false
    for (i <- v.asScala if !b) i match {
      case m: util.Map[_, _] =>
        b = b || hasExpr(m.asInstanceOf[util.Map[String, Object]])
    }
    b
  }

  def alias(): String = {
    template.map(_.getAlias).getOrElse {
      var t = "t"
      if (!coll.emptyFilter(filter) && hasExpr(filter.asInstanceOf[util.Map[String, Object]])) t = ""
      t
    }
  }

  override def iterator(): MongoCursor[Document] = {
    val as = alias()
    val selAs = if (as.isEmpty) "" else as + "."

    val wh = if(coll.emptyFilter(filter)) None else Some(coll.query(as).apply(filter.asInstanceOf[util.Map[String, Object]]))

    val whStr = " where "
    val where = wh.map(w => whStr+w.sql).getOrElse("")

    var orderBy:Option[OrderBy] = None

    val dbc = coll.dbColumns()

    val order = sort.map {
      case m: util.Map[_, _] =>
        orderBy = Some(coll.orderBy())
        " order by " + orderBy.get.applyMap(m.asInstanceOf[util.Map[String, Object]], as)
      case m: util.List[_] =>
        orderBy = Some(coll.orderBy())
        " order by " + orderBy.get.applyList(m.asInstanceOf[util.List[Object]], as)
    }.getOrElse{
      if((skip > 0 || limit > 0) && template.isEmpty){
        val pk = coll.mi.primaryKey()
        if(pk == null || pk.isEmpty){
          if(dbc.contains("id")) s" order by $selAs\"id\" "
          else if(dbc.contains("code")) s" order by $selAs\"code\" "
          else " "
        }
        else " order by "+selAs+"\""+pk.asScala.mkString(", ")+"\" "
      }else ""
    }

    val offset = if(skip > 0) s" OFFSET  $skip ROWS" else ""
    val fetch = if(limit > 0){
      if(skip > 0) s" FETCH NEXT $limit ROWS ONLY"
      else s" OFFSET 0 ROWS FETCH NEXT $limit ROWS ONLY"
    }else ""

    val lock = if(isNoLock)" WITH (NOLOCK)" else ""

    val hint = hints match {
      case Some(h) => h match {
        case m: util.Map[_, _] =>
          "WITH (INDEX( "+m.asInstanceOf[util.Map[String, _]].asScala.head._1+" ))"
      }
      case None => ""
    }

    val negativeSelect = mutable.ArrayBuffer[String]()
    var simpleSelect = projection.nonEmpty

    val selectFields = new util.ArrayList[String](0)
    val selectPaths = mutable.ArrayBuffer[Array[String]]()

    val proj = projection.flatMap{ p =>
      p match {
        case mm : util.Map[_, _] =>
          val m = mm.asInstanceOf[util.Map[String, Object]]
          var xSelect = true

          selectFields.ensureCapacity(m.size())

          for(e <- m.asScala){
            val pth = e._1.split("\\.").toList
            coll.mi.pathInfo().getType(pth.asJava)

            var act = pth.dropRight(1)
            while (act != Nil && simpleSelect){
              if(coll.mi.pathInfo().isArray(act.asJava)){
                simpleSelect = false
              }
              act = act.dropRight(1)
            }

            if(e._2.toString.toInt <= 0){
              negativeSelect += e._1

              simpleSelect = false
              xSelect = false
            }else if(simpleSelect){
              selectFields.add(e._1)
              selectPaths += e._1.split("\\.")
            }
          }

          if(xSelect && !simpleSelect) Some(new XSelect(selectFields).nodeMode()) else None
      }
    }

    val negProj = if(negativeSelect.isEmpty) None else{
      val t = negativeSelect.map(_.split("\\.").toList).toSet
      Some(new NegativeProjection(t))
    }

    var isJsonTable = dbc.contains("id") && dbc.contains("data") && dbc.contains("version")
    if(isJsonTable) {
      for (cx <- dbc if !cx._2.isJson) {
        if (cx._1 != "id" && cx._1 != "data" && cx._1 != "version") {
          isJsonTable = false
        }
      }
    }

    var off = 1
    val usrPar = mutable.ArrayBuffer[(Int, Object)]()

    val snm = Database.schemaName(coll.nm) + " "+orderBy.map( _.as(as) ).getOrElse(as)

    val distinct = if(isDistinct) " DISTINCT " else ""

    def toSelectFiled(i:String):List[String] = {
      val pth = i.split("\\.").toList.asJava
      if(coll.mi.pathInfo().isSubCollection(pth)) Nil
      else {
        if (coll.mi.pathInfo().isArray(pth) || coll.mi.pathInfo().getType(pth) == PathInfo.Type.Object){
          if(dbc.keySet.exists(_.equalsIgnoreCase("data"))) {
            List( selAs + "data " + Database.toJsonPath(i) + " as \""+ i.replace(".", "_") +"\"" )
          }else{
            dbc.keys.filter{ j =>
              j.toLowerCase().startsWith(i.toLowerCase + "_") || j.equalsIgnoreCase(i)
            }.toList
          }
        }else {
          val cdb = dbc.get(i.replace(".", "_"))
          if( dbc.keySet.exists(_.equalsIgnoreCase("data")) ) {
            val s = if (cdb.forall(_.isJson)) {
              selAs + "data " + Database.toJsonPath(i) + " as \""+ i.replace(".", "_") +"\""
            } else {
              selAs + "\"" + i.replace(".", "_") + "\""
            }
            List(s)
          }else{
            dbc.keys.filter{ j =>
              j.toLowerCase().startsWith(i.toLowerCase + "_") || j.equalsIgnoreCase(i)
            }.toList.map( "\"" + _ + "\"" )
          }

        }

      }
    }

    val sql = if(template.isEmpty) {
      if(simpleSelect){
        val fields = selectFields.asScala.flatMap(toSelectFiled).mkString(", ")

        if(isJsonTable) {
          s"select $distinct $selAs\"id\", $fields from $snm $hint $where $order $offset $fetch $lock"
        }else{
          s"select $distinct $fields from $snm $hint $where $order $offset $fetch $lock"
        }
      }else {
        if(isJsonTable) {
          s"select $distinct $selAs\"id\", $selAs\"data\" from $snm $hint $where $order $offset $fetch $lock"
        }else{
          val sel = dbc.keys.map(z => "\""+z+"\"").mkString(", ")
          s"select $distinct $sel from $snm $hint $where $order $offset $fetch $lock"
        }
      }
    }else{
      val tpl = template.get

      val sel = projection.map {
        case mm: util.Map[_, _] => mm.keySet().asScala.flatMap{i =>
          val cnm = i.toString
          toSelectFiled(cnm).map( x => x +" as \""+cnm+"\"")
        }.mkString(", ")
      }.getOrElse("*")

      var tSql = tpl.getSql
      if(tSql == null){
        val tnm = Database.schemaName(coll.nm)
        tSql = s"select $distinct $sel from $tnm {where}"
      }

      val paramOffset = tSql.indexOf("{where}").max(tSql.indexOf("{and}"))
      for (w <- wh) if(paramOffset == -1)
        throw new RuntimeException("undefined {where}/{and} in: "+tpl.getSql+" for: "+w.sql)

      val pars = for(p <- tpl.getParams.asScala) yield {
        val i = tSql.indexOf("{"+p._1+"}")
        if(i == -1)
          throw new RuntimeException("undefined " + p._1+" in "+tpl.getSql)

        if(paramOffset != -1 && i < paramOffset){
          off += 1
        }
        (p._1, i, p._2)
      }

      var pSql = tSql
      val pOff = wh.map(_.params.size).getOrElse(0)
      for(p <- pars.toArray.sortBy(_._2).zipWithIndex){
        pSql = pSql.replace("{"+p._1._1+"}", "?")
        if(paramOffset != -1 && p._1._2 < paramOffset){
          usrPar += ((p._2 + 1, p._1._3))
        }else{
          usrPar += ((p._2 + 1 + pOff, p._1._3))
        }
      }

      val and = if(where == "") "" else " and "+where.substring(whStr.length)

      pSql = pSql.replace("{distinct}", distinct)
      pSql = pSql.replace("{projection}", sel)
      pSql = pSql.replace("{where}", where)

      pSql.replace("{and}", and) + order +offset + fetch + lock
    }

    val ses = coll.session()
    val con = if(ses == null){
      val c = coll.newConnection()
      c.setAutoCommit(true)
      c
    } else ses

    var dSql = sql
    for (w <- wh; p <- w.params) dSql = Debug.debugParam(dSql, p)
    for (w <- usrPar) dSql = Debug.debugParam(dSql, w._2)

    if (SqlQuery.logger.isInfoEnabled)
      SqlQuery.logger.info("sql: " + dSql)

    val ps = con.prepareStatement(sql, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY )
    try {
      for (w <- wh) w.setParams(ps, off)
      for (w <- usrPar) ps.setObject(w._1, Query.convertToJdbc(w._2))

      val rs = ps.executeQuery()
      val mtdt = rs.getMetaData

      val cnt = mtdt.getColumnCount
      val collNames =  (for(ind <- 1 to cnt) yield mtdt.getColumnName(ind)).toArray

      val typeCache = mutable.Map[String, PathInfo.Type]()

      new MongoCursor[Document] with SqlCursor{
        override def getQueryString: String = dSql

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
          if(isJsonTable && template.isEmpty ) {
            val id = rs.getString(1)

            if(simpleSelect){
              val doc = new Document()

              for(i <- selectFields.asScala.zipWithIndex){
                val dbV = rs.getObject(i._2 + 2)

                var act = doc

                val pth = selectPaths(i._2)
                val tiVal = typeCache.getOrElseUpdate(i._1, {
                  val tmp = pth.toList.asJava

                  if(coll.mi.pathInfo().isArray(tmp)) PathInfo.Type.Object
                  else coll.mi.pathInfo().getType(tmp)
                })

                for(k <- pth.indices){

                  val v = tiVal match {
                    case PathInfo.Type.Object =>
                      (new JsonSlurper).parseText(String.valueOf(dbV))
                    case _ =>
                      dbV
                  }

                  if(k == pth.length -1) act.put(pth(k), v)
                  else{
                    val x = act.get(pth(k))
                    if(x == null){
                      val y = new Document()
                      act.put(pth(k), y)
                      act = y
                    }else{
                      x match {
                        case z:Document =>
                          act = z
                      }
                    }
                  }
                }
              }

              doc
            }else{

              val json = rs.getString(2)

              val map = coll.toJson().fromSql(json)

              map.put("_id", new ObjectId(id))

              val tmp = proj.map { s =>
                s.apply(map) match {
                  case x: util.Map[_, _] => x.asInstanceOf[util.Map[String, Object]]
                }
              }.getOrElse(map)

              val neg = negProj.map(_.apply(tmp)).getOrElse(tmp)

              new Document(neg)
            }
          }else{
            val doc = new Document()

            for(ind <- 1 to cnt){
              val nm = collNames(ind - 1)
              val mx = if(isJsonTable) template.get.getMap.get(nm) else null

              val inf = if(mx == null) {
                val jpth = PathMapping(nm)
                if(nm != "data" && coll.mi.pathInfo().isArray(jpth) ) {
                  PathInfo.Type.Json
                }else {
                  coll.mi.pathInfo().getType(jpth, false)
                }
              } else {
                mx.getTpe
              }

              try {

                inf match {
                  case PathInfo.Type.String =>
                    val t = rs.getString(ind)
                    if (t != null) doc.put(nm, t)
                  case PathInfo.Type.Boolean =>
                    val t = rs.getBoolean(ind)
                    if (!rs.wasNull()) doc.put(nm, t)
                  case PathInfo.Type.ObjectId =>
                    val t = rs.getString(ind)
                    if (t != null) doc.put(nm, new ObjectId(t))
                  case PathInfo.Type.Date =>
                    val t = rs.getDate(ind)
                    if (t != null) doc.put(nm, t.toLocalDate)
                  case PathInfo.Type.Datetime =>
                    val t = rs.getTimestamp(ind)
                    if (t != null) doc.put(nm, t.toLocalDateTime)
                  case PathInfo.Type.Time =>
                    val t = rs.getTime(ind)
                    if (t != null) doc.put(nm, t.toLocalTime )
                  case PathInfo.Type.Duration =>
                    val t = rs.getLong(ind)
                    if (!rs.wasNull()) doc.put(nm, Duration.ofMillis(t))
                  case PathInfo.Type.Int =>
                    val t = rs.getInt(ind)
                    if (!rs.wasNull()) doc.put(nm, t)
                  case PathInfo.Type.Long =>
                    val t = rs.getLong(ind)
                    if (!rs.wasNull()) doc.put(nm, t)
                  case PathInfo.Type.Double =>
                    val t = rs.getDouble(ind)
                    if (!rs.wasNull()) doc.put(nm, t)
                  case PathInfo.Type.Binary =>
                    val t = rs.getBytes(ind)
                    if (t != null) doc.put(nm, new Binary(t))
                  case PathInfo.Type.Decimal | PathInfo.Type.Currency =>
                    val t = rs.getBigDecimal(ind)
                    if (t != null) doc.put(nm, t)
                  case PathInfo.Type.Json =>
                    var o = rs.getObject(ind)
                    o = o match {
                      case pg:PGobject =>
                        val z = pg.getValue
                        if(z != null && z.nonEmpty){
                          new JsonSlurper().parseText(z)
                        }else z
                      case z:String =>
                        if(z != null && z.nonEmpty){
                          new JsonSlurper().parseText(z)
                        }else z
                      case a => a
                    }
                    doc.put(nm, o)
                  case PathInfo.Type.Object =>
                    val x = rs.getString(ind)
                    if (x != null) doc.put(nm, (new JsonSlurper).parseText(x))
                  case _ =>
                    doc.put(nm, rs.getObject(ind) match {
                      case pg:PGobject => pg.getValue
                      case a => a
                    })
                }
              } catch {
                case NonFatal(e) =>
                  throw new RuntimeException(mtdt.getColumnName(ind) + " at " + ind + " in "+ sql, e)
              }
            }

            doc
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

  override def first(): Document = {
    iterator() | { i =>
      if (i.hasNext) i.next() else null
    }
  }
}
