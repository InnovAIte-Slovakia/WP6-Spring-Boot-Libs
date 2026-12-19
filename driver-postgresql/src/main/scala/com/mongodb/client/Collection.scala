package com.mongodb.client

import com.gratex.*
import com.gratex.bl.database.*
import com.gratex.rqlAntlr.xpath.XSelect
import com.mongodb.MongoNamespace
import com.mongodb.bulk.BulkWriteResult
import com.mongodb.client.Database.SqlColumn
import com.mongodb.client.model.*
import com.mongodb.client.result.{DeleteResult, UpdateResult}
import org.bson.codecs.configuration.CodecRegistry
import org.bson.conversions.Bson
import org.bson.{BsonString, Document}

import java.sql.{Connection, PreparedStatement, ResultSet, Statement, Types}
import java.util
import java.util.UUID
import scala.collection.mutable
import scala.collection.mutable.ArrayBuffer
import scala.jdk.CollectionConverters.*

class Collection(val nm:String, val db:MongoDatabase, var mi: MapInfo) extends MongoCollection[Document] with SqlConnection{
  Database.create(this, nm, mi)

  override def setMapInfo(mapInfo: IMapInfo): Unit = {
    mi = MongoDatabase.map(mapInfo)
  }

  override def getMapInfo() = { mi }

  override def getCodecRegistry: CodecRegistry = db.getCodecRegistry
  override def getNamespace: MongoNamespace = new MongoNamespace(db.database, nm)
  override def drop(): Unit = Database.drop(db, nm)

  override def newConnection(): Connection = db.newConnection()
  override def session(): Connection = db.session()

  override def sqlWhere(filter: Any, prefix: String, op: String): SqlWhere = {
    if (filter == null) new SqlWhere("", new util.ArrayList[AnyRef](0))
    else {
      val wh = query(prefix).apply(filter.asInstanceOf[util.Map[String, Object]])
      new SqlWhere(" " + op + " (" + wh.sql + ")", wh.params.asJava)
    }
  }

  override def dropCreate(): Unit = {
    drop()
    Database.create(this, nm, mi)
  }

  override def renameCollection(namespace: MongoNamespace, p: RenameCollectionOptions): Unit = {
    val nNm = namespace.getCollectionName

    val exists = Database.exists(this, nm)

    if (exists) {
      db.session { c =>
        if(p != null && p.isDropTarget){
          val existsTarget = Database.exists(this, nNm)
          if(existsTarget){
            Database.drop(db, nNm)
          }
        }

        val tnm = Database.tableName(nm)

        //c.prepareStatement(s"RENAME OBJECT [$nm] TO [$nNm]") | (_.execute())
        c.prepareStatement(s"ALTER TABLE \"$tnm\" RENAME TO \"$nNm\"") | (_.execute())
      }
    }

  }

  override def aggregate(pipeline: util.List[Bson]): AggregateIterable[Document] = {

    var agg:Option[AggregateBson] = None
    var cnd:Option[util.Map[String,Object]] = None
    var sort:Option[util.Map[String,Object]] = None
    var limit:Long = -1
    var offset:Long = -1
    var xSelect:Option[XSelect] = None

    var count = false

    for(eb <- pipeline.asScala){
      val e = eb match {
        case m: util.Map[_,_] if m.isEmpty => m
        case x => Unescape.apply(x)
      }

      e match {
        case sql:IsSql =>
          agg = Some(sql.aggregateBson())
        case m: util.Map[_,_] if m.size() == 1 =>
          val h = m.asScala.head
          h._1.toString match {
            case "$match" =>
              cnd = Some(m.asScala.head._2.asInstanceOf[util.Map[String,Object]])

            case "$sort" =>
              sort = Some(m.asScala.head._2.asInstanceOf[util.Map[String,Object]])

            case "$limit" =>
              limit = h._2 match {
                case i:java.lang.Integer => i.longValue()
                case i:java.lang.Long => i.longValue()
              }

            case "$skip" =>
              offset = h._2 match {
                case i:java.lang.Integer => i.longValue()
                case i:java.lang.Long => i.longValue()
              }

            case "$project" =>
              val sc = h._2.asInstanceOf[util.Map[String,Object]].keySet().asScala.map{ x =>
                "[]/"+x.replace(".", "/")
              }.toList.asJava

              xSelect = Some(new XSelect(sc).nodeMode())

            case "$count" =>
              count = true
          }
      }
    }

    Aggregation.apply(agg.get, count, this, cnd, sort, limit, offset, xSelect)
  }

  def emptyFilter(filter: Bson) = {
    if(filter == null) true
    else filter match {
      case value: util.Map[_, _] => value.isEmpty
      case _ => true
    }
  }

  override def find(): FindIterable[Document] = find(null, null)

  @volatile
  var columns:Option[Map[String, SqlColumn]] = None

  def dbColumns() = {
    var cols = columns
    if(cols.isEmpty){
      cols = Some(Database.tableStructure(nm, this))
      columns = cols
    }
    cols.get
  }

  def query(pref:String = "") = {
    new Query(this, mi.pathInfo(), dbColumns(), pref)
  }

  def orderBy() = {
    new OrderBy(this, mi.pathInfo(), dbColumns())
  }

  def merge() = {
    new Merge(mi.pathInfo(), db.mc.convertRecord())
  }

  def toJson() = {
    new ToJson(mi.pathInfo(), db.mc.convertRecord())
  }

  override def find(filter: Bson): FindIterable[Document] = {
    new ResultSetIterable(None, filter, this, new SqlOptions(None))
  }

  override def find(sql: SqlQuery): FindIterable[Document] = find(sql, null)

  override def find(sql: SqlQuery, filter: Object): FindIterable[Document] = {
    val options = new SqlOptions(Option(sql))
    new ResultSetIterable(options.template(), options.filter(filter).asInstanceOf[Bson], this, options)
  }

  override def distinct[TResult](fieldName: String, resultClass: Class[TResult]): DistinctIterable[TResult] = distinct(fieldName, null, resultClass)

  override def distinct[TResult](fieldName: String, filter: Bson, resultClass: Class[TResult]): DistinctIterable[TResult] = {
    new ResultSetDistinct[Object](fieldName, filter, resultClass, this).asInstanceOf[DistinctIterable[TResult]]
  }

  override def countDocuments(): Long = countDocuments(null)

  override def countDocuments(filter: Bson): Long = {
    val wh = if(emptyFilter(filter)) None else Some(query("t").apply(filter.asInstanceOf[util.Map[String, Object]]))
    val where = wh.map(w => "where "+w.sql).getOrElse("")

    val snm = Database.schemaName(nm)
    val sql = s"select count(*) from $snm t $where"
    if (SqlQuery.logger.isTraceEnabled)
      SqlQuery.logger.trace("sql: "+Debug.debugParams(sql, wh.map(_.params).getOrElse(Nil)))

    session { c =>
      c.prepareStatement(sql, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY) | { ps =>
        for (w <- wh) w.setParams(ps, 1)
        ps.executeQuery() | { rs =>
          rs.next()
          rs.getLong(1)
        }
      }
    }
  }

  override def insertOne(document: Document): Unit = {
    insert(Seq(document))
  }

  def insert(documents: collection.Seq[Document]):Unit = {
    if(documents.nonEmpty) {
      val snm = Database.schemaName(nm)

      val skip = session { c =>
        mi.insert(snm, c, documents.asJava)
      }

      if(!skip) {
        val sql = s"insert into $snm(\"id\", \"data\", \"version\") values (?, ? ::jsonb , 0)"
        if ( SqlQuery.logger.isTraceEnabled )
          SqlQuery.logger.trace("sql: " + sql)

        session { c =>
          c.prepareStatement(sql) | { ps =>

            for (document <- documents) {
              val filterId = document.get("_id")
              val id = if (filterId == null) UUID.randomUUID().toString else filterId.toString

              val dt = toJson().toSql(document)

              ps.setString(1, id)
              ps.setString(2, dt)
              ps.addBatch()
            }
            ps.executeBatch()
          }
        }
      }
    }
  }

  override def replaceOne(filter: Bson, replacement: Document, updateOptions: UpdateOptions): UpdateResult = {
    val opt = new ReplaceOptions
    if(updateOptions != null) opt.upsert(updateOptions.isUpsert)
    replaceOne(filter, replacement, opt)
  }

  override def replaceOne(filter: Bson, replacement: Document): UpdateResult = replaceOne(filter, replacement, new ReplaceOptions)

  override def replaceOne(filter: Bson, replacement: Document, updateOptions: ReplaceOptions): UpdateResult = replaceOne(filter, replacement, updateOptions, true)

  def replaceOne(l:util.ArrayList[Replace]): UpdateResult = {
    var matchCount = 0L
    var updatedCount = 0L

    val snm = Database.schemaName(nm)
    val (unmatched, groups) = groupWhere[Replace](l, _.getFilter)

    session { c =>
      var insertPs : Option[PreparedStatement] = None
      var updatePs : Option[PreparedStatement] = None

      try {
        for (g <- groups) {
          for(i <- g){
            var inserted = false

            val where = i.sql.sql
            val json = toJson().toSql(i.obj.getReplacement)

            if (i.obj.getOptions != null && i.obj.getOptions.isUpsert) {

              val sqlSel = s"select * from $snm $where"
              if (SqlQuery.logger.isTraceEnabled)
                SqlQuery.logger.trace("sql: " + sqlSel)

              val exists = c.prepareStatement(sqlSel, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY) | { ps =>
                i.sql.setParams(ps, 1)
                ps.executeQuery() | { q =>
                  q.next()
                }
              }

              if (!exists) {


                val filterId = i.obj.getReplacement.get("_id")
                val id = if (filterId == null) UUID.randomUUID().toString else filterId.toString



                if(insertPs.isEmpty){
                  val sql = s"insert into $snm(\"id\", \"data\", \"version\") values (?, ? ::jsonb , 0)"

                  if (SqlQuery.logger.isTraceEnabled)
                    SqlQuery.logger.trace("sql: " + sql)

                  insertPs = Some(c.prepareStatement(sql))
                }

                for(ps <- insertPs) {
                  ps.setString(1, id)
                  ps.setString(2, json)
                  ps.addBatch()
                }

                inserted = true
              }

            }

            if(!inserted){
              if(updatePs.isEmpty){
                val sql = s"UPDATE $snm set \"data\" = ? ::jsonb $where"
                if (SqlQuery.logger.isTraceEnabled)
                  SqlQuery.logger.trace("sql: " +sql)

                updatePs = Some(c.prepareStatement(sql))
              }

              for(ps <- updatePs){
                ps.setString(1, json)
                i.sql.setParams(ps, 2)
                ps.addBatch()
              }
            }

          }
        }

        for(ps <- insertPs){
          val r = ps.executeBatch()
          updatedCount += r.sum
        }

        for(ps <- updatePs){
          val r = ps.executeBatch()
          val cnt = r.sum
          matchCount += cnt
          updatedCount += cnt
        }

      }finally {
        try {
          for (p <- insertPs) p.close()
        }finally {
          for (p <- updatePs) p.close()
        }
      }
    }

    for(i <- unmatched){
      val r = replaceOne(i.getFilter, i.getReplacement, i.getOptions, false)
      matchCount += r.getMatchedCount
      updatedCount += r.getModifiedCount
    }

    UpdateResult.acknowledged(matchCount, updatedCount, null)
  }

  def replaceOne(filter: Bson, replacement: Document, updateOptions: ReplaceOptions, useMi:Boolean): UpdateResult = {
    val snm = Database.schemaName(nm)

    val resMi = if(!useMi) null else session{ c =>
      mi.replace(snm, c, util.Collections.singletonList(new Replace(filter, replacement, updateOptions)) )
    }

    if(resMi != null) resMi
    else{
      val wh = if(emptyFilter(filter)) None else Some(query().apply(filter.asInstanceOf[util.Map[String, Object]]))
      val where = wh.map(w => " where "+w.sql).getOrElse("")

      val json = toJson().toSql(replacement)
      var res:Option[UpdateResult] = None

      session { c =>

        if (updateOptions != null && updateOptions.isUpsert) {
          val sqlSel = s"select * from $snm $where"
            if (SqlQuery.logger.isTraceEnabled)
              SqlQuery.logger.trace("sql: " + Debug.debugParams(sqlSel, wh.map(_.params).getOrElse(Nil)))

          val exists = c.prepareStatement(sqlSel, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY) | { ps =>
            for (w <- wh) w.setParams(ps, 1)
            ps.executeQuery() | { q =>
              q.next()
            }
          }

          if (!exists) {
            val sql = s"insert into $snm(\"id\", \"data\", \"version\") values (?, ? ::jsonb , 0)"
            if (SqlQuery.logger.isTraceEnabled)
              SqlQuery.logger.trace("sql: " + sql)

            val filterId = replacement.get("_id")
            val id = if (filterId == null) UUID.randomUUID().toString else filterId.toString

            val cnt = c.prepareStatement(sql) | { ps =>
              ps.setString(1, id)
              ps.setString(2, json)
              ps.executeUpdate()
            }

            res = Some(UpdateResult.acknowledged(0L, cnt.toLong, new BsonString(id)))
          }
        }

        if (res.isEmpty) {
          val sql = s"UPDATE $snm set \"data\" = ? ::jsonb $where"
            if (SqlQuery.logger.isTraceEnabled)
              SqlQuery.logger.trace("sql: " +Debug.debugParams(sql, "?" :: wh.map(_.params).getOrElse(Nil)))

          c.prepareStatement(sql) | { ps =>
            ps.setString(1, json)
            for (w <- wh) w.setParams(ps, 2)
            val mod = ps.executeUpdate().toLong
            UpdateResult.acknowledged(mod, mod, null)
          }
        } else res.get
      }
    }
  }

  def deleteOne(l: util.ArrayList[Bson]): Int = {
    val snm = Database.schemaName(nm)

    val (unmatched, groups) = groupWhere[Bson](l, identity)
    var cnt = 0

    session { c =>
      for(g <- groups){
        val where = "where "+g.head.sql.sql

        val sql = s"DELETE FROM $snm $where"

        c.prepareStatement(sql) | { ps =>
          val sb = new StringBuilder()
          for (i <- g){
            sb ++= "[" + i.sql.params.map(i => "'"+i+"'").mkString(", ") + "]"

            i.sql.setParams(ps, 1)
            ps.addBatch()
          }

          if (SqlQuery.logger.isTraceEnabled)
            SqlQuery.logger.trace("sql: " + sql+" "+sb)
          val rb = ps.executeBatch()
          cnt += rb.sum
        }
      }
    }

    for(x <- unmatched){
      val z = deleteOne(x, false)
      cnt += z
    }

    cnt
  }

  override def deleteOne(filter: Bson) = {
    deleteOne(filter, true)
  }

  def deleteOne(filter: Bson, useMi:Boolean): Int = {
    val snm = Database.schemaName(nm)

    val skip = if(!useMi) null else session { c =>
      mi.delete(snm, c, true, util.Collections.singletonList(filter))
    }

    if(skip != null) skip.getDeletedCount.toInt
    else {
      val wh = if (emptyFilter(filter)) None else Some(query().apply(filter.asInstanceOf[util.Map[String, Object]]))
      val where = wh.map(w => "where " + w.sql).getOrElse("")

      val sql = s"DELETE FROM $snm $where"
      if (SqlQuery.logger.isTraceEnabled)
        SqlQuery.logger.trace("sql: " + Debug.debugParams(sql, wh.map(_.params).getOrElse(Nil)))

      session { c =>
        c.prepareStatement(sql) | { ps =>
          for (w <- wh) w.setParams(ps, 1)
          ps.executeUpdate()
        }
      }
    }
  }

  override def deleteMany(bson: Bson, top: Int): DeleteResult = {
    val r = deleteOne(bson, true)
    new DeleteResult(r)
  }

  override def deleteMany(bson: Any, top: Int): AnyRef = {
    val r = deleteOne(bson.asInstanceOf[Bson], true)
    new DeleteResult(r)
  }

  class BsonQuery[T](val group:FilterGroup.Part, val obj: T){
    val sql = query().apply(group.toBson().asInstanceOf[util.Map[String, Object]])

    def sameTree(a:BsonQuery[T]) = group.sameTree(a.group) && sql.sql == a.sql.sql
  }

  def groupWhere[T](l: util.ArrayList[T], fn : (T => Bson)): (ArrayBuffer[T], ArrayBuffer[ArrayBuffer[BsonQuery[T]]]) = {
    val unmatched = new ArrayBuffer[T]()
    val groups = new ArrayBuffer[ArrayBuffer[BsonQuery[T]]]()

    for(b <- l.asScala){
      FilterGroup.apply(fn(b)) match {
        case Some(f) =>
          val g = new BsonQuery(f, b)

          var fl:Option[ArrayBuffer[BsonQuery[T]]] = None
          for(i <- groups if fl.isEmpty && i.head.sameTree(g) ){
            fl = Some(i)
          }

          fl match {
            case Some(z) =>
              z += g

            case None =>
              val n = new ArrayBuffer[BsonQuery[T]]()
              groups += n

              n += g
          }

        case None => unmatched += b
      }
    }

    (unmatched, groups)
  }

  def deleteMany(l: util.ArrayList[Bson]): DeleteResult = {
    val snm = Database.schemaName(nm)

    val (unmatched, groups) = groupWhere[Bson](l, identity)
    var cnt = 0L

    session { c =>
      for(g <- groups){
        val where = "where "+g.head.sql.sql

        val sql = s"DELETE FROM $snm $where"

        if (SqlQuery.logger.isTraceEnabled)
          SqlQuery.logger.trace("sql: " + sql)

        c.prepareStatement(sql) | { ps =>
          for(i <- g){
            i.sql.setParams(ps, 1)
            ps.addBatch()
          }
          val rb = ps.executeBatch()
          cnt += rb.sum
        }
      }
    }

    for(x <- unmatched){
      val z = deleteMany(x, false)
      cnt += z.getDeletedCount
    }

    new DeleteResult(cnt)
  }

  override def deleteMany(filter: Bson): DeleteResult = deleteMany(filter, true)

  def deleteMany(filter: Bson, useMi: Boolean): DeleteResult = {
    val snm = Database.schemaName(nm)

    val skip = if(!useMi) null else session { c =>
      mi.delete(snm, c, false, util.Collections.singletonList(filter))
    }

    if(skip != null) skip
    else {
      val wh = if (emptyFilter(filter)) None else Some(query().apply(filter.asInstanceOf[util.Map[String, Object]]))
      val where = wh.map(w => "where " + w.sql).getOrElse("")

      val sql = s"DELETE FROM $snm $where"
      if (SqlQuery.logger.isTraceEnabled)
        SqlQuery.logger.trace("sql: " + Debug.debugParams(sql, wh.map(_.params).getOrElse(Nil)))

      session { c =>
        c.prepareStatement(sql) | { ps =>
          for (w <- wh) w.setParams(ps, 1)
          val cnt = ps.executeUpdate()
          new DeleteResult(cnt)
        }
      }
    }
  }

  override def updateMany(filter: Bson, update: Bson): UpdateResult = updateMany(filter, update, null)

  override def updateMany(filter: Bson, update: Bson, options: UpdateOptions): UpdateResult = {
    val filterMap = filter.asInstanceOf[util.Map[String, Object]]

    val snm = Database.schemaName(nm)

    val res  = session { c =>
      mi.update(snm, c, false, util.Collections.singletonList(new Update(filter, update, options)))
    }

    if(res != null) res
    else{
      val wh = if (emptyFilter(filter)) None else Some(query().apply(filterMap))
      val where = wh.map(w => "where " + w.sql).getOrElse("")
      val updater = merge()

      session { c =>

        val id = mi.pathInfo().getEntityId
        val cools = dbColumns().filter(q => !q._2.isJson && !q._1.equalsIgnoreCase(id) && !q._1.equalsIgnoreCase("data") && !q._1.equalsIgnoreCase("version")).map(_._1)
        var selCls = cools.map(q => "\""+q+"\"" ).mkString(",")
        if(selCls.nonEmpty) selCls = ", " + selCls

        val hasVersion = dbColumns().keySet.contains("version")
        val ver = if(hasVersion) ", \"version\"" else ""

        val sql = s"select \"$id\", \"data\" $ver $selCls from $snm $where"

        val dSql = Debug.debugParams(sql, wh.map(_.params).getOrElse(Nil))
        if (SqlQuery.logger.isTraceEnabled) SqlQuery.logger.trace("sql: " + dSql)

        c.prepareStatement(sql, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY) | { ps =>
          for (w <- wh) w.setParams(ps, 1)
          ps.executeQuery() | { rs =>

            var updSet = cools.map(q => "\""+q+"\" = ?" ).mkString(", ")
            if (updSet.nonEmpty) updSet = ", " + updSet

            val verUpd = if(hasVersion) ", \"version\" = \"version\" + 1" else ""
            val verSet = if(hasVersion) " and \"version\" = ? " else ""

            val cast = mi.pathInfo().getType(id.split("\\.").toList.asJava) match {
              case com.gratex.bl.database.PathInfo.Type.ObjectId => " :: uuid "
              case _ => ""
            }

            val sqlUpdate = s"update $snm set \"data\" = ? ::jsonb $verUpd $updSet where \"$id\" = ? $cast $verSet "
            if (SqlQuery.logger.isTraceEnabled)
              SqlQuery.logger.trace("sql: " + sqlUpdate)

            val asJson = toJson()

            c.prepareStatement(sqlUpdate) | { psUpdate =>

              var cnt = 0L
              while (rs.next()) {
                cnt += 1

                val id = rs.getString(1)
                val data = rs.getString(2)
                val version = if(hasVersion) rs.getLong(3) else 0

                val act = asJson.fromSql(data)
                val verInd = if(hasVersion) 1 else 0
                for(i <- cools.zipWithIndex){
                  act.put(i._1, rs.getObject( 3 + verInd + i._2 ))
                }

                val res = updater.apply(act, update, null, false)

                val jsonMap = new util.HashMap[String, Object](res)
                for (i <- cools) jsonMap.remove(i)

                val json = asJson.toSql(jsonMap)

                psUpdate.setString(1, json)
                psUpdate.setString(2 + cools.size, id)
                if(hasVersion) {
                  psUpdate.setLong(3 + cools.size, version)
                }

                for (i <- cools.zipWithIndex) {
                  val v = res.get(i._1)
                  if(v == null) {
                    psUpdate.setNull(2 + i._2, Types.VARCHAR)
                  }else {
                    psUpdate.setObject(2 + i._2, v)
                  }
                }

                psUpdate.addBatch()
              }

              val res = psUpdate.executeBatch()

              new UpdateResult(cnt, res.sum.toLong, null).withSql(dSql)
            }
          }
        }

      }
    }

  }

  override def updateOne(filter: Bson, update: Bson): UpdateResult = updateOne(filter, update, null)

  override def updateOne(filter: Bson, update: Bson, options: UpdateOptions): UpdateResult = updateOne(filter, update, options, true)

  def updateOne(l:util.ArrayList[Update]): UpdateResult = {
    val snm = Database.schemaName(nm)
    var matchCount = 0
    var modifiedCount = 0

    val updater = merge()

    session { c =>
      var insertPs:Option[PreparedStatement] = None
      var updatePs:Option[PreparedStatement] = None
      try {
        for (g <- l.asScala) {
          val filterMap = g.getFilter.asInstanceOf[util.Map[String, Object]]

          val wh = if (emptyFilter(g.getFilter)) None else Some(query().apply(filterMap))
          val where = wh.map(w => "where " + w.sql).getOrElse("")

          val sql = s"select \"id\", \"data\", \"version\" from $snm $where"
          if (SqlQuery.logger.isTraceEnabled)
            SqlQuery.logger.trace("sql: " +Debug.debugParams(sql, wh.map(_.params).getOrElse(Nil)))

          val obj = c.prepareStatement(sql, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY) | { ps =>
            for (w <- wh) w.setParams(ps, 1)
            ps.executeQuery() | { rs =>
              if (rs.next()) {
                val id = rs.getString(1)
                val data = rs.getString(2)
                val version = rs.getLong(3)
                Some((id, data, version))
              } else None
            }
          }

          def update = g.getUpdate

          if (obj.isDefined) {
            val af = if (g.getOptions == null) null else g.getOptions.getArrayFilters
            val act = toJson().fromSql(obj.get._2)
            val res = updater.apply(act, update, af, false)
            val json = toJson().toSql(res)

            if(updatePs.isEmpty){
              val sql = s"update $snm set \"data\" = ? ::jsonb , \"version\" = \"version\" + 1 where \"id\" = ? and \"version\" = ?"
              if (SqlQuery.logger.isTraceEnabled)
                SqlQuery.logger.trace("sql: " +sql)

              updatePs = Some( c.prepareStatement(sql) )
            }

            val id = obj.get._1
            val version = obj.get._3

            for(ps <- updatePs){
              ps.setString(1, json)
              ps.setString(2, id)
              ps.setLong(3, version)
              ps.addBatch()
            }

          } else {
            if (g.getOptions != null && g.getOptions.isUpsert) {
              val res = updater.apply(new util.HashMap[String, Object](), update, g.getOptions.getArrayFilters, true)
              val json = toJson().toSql(res)

              if(insertPs.isEmpty){
                val sql = s"insert into $snm(\"id\", \"data\", \"version\") values (?, ? ::jsonb , 0)"
                if (SqlQuery.logger.isTraceEnabled)
                  SqlQuery.logger.trace("sql: " + sql)

                insertPs = Some(c.prepareStatement(sql))
              }

              val filterId = filterMap.get("_id")
              val id = if (filterId == null) UUID.randomUUID().toString else filterId.toString

              for(ps <- insertPs){
                ps.setString(1, id)
                ps.setString(2, json)
                ps.addBatch()
              }

            }
          }

        }

        for(ps <- updatePs){
          val res = ps.executeBatch()
          for(cnt <- res){
            if (cnt > 1) {
              throw new SqlSateException("update count > 1")
            }

            matchCount += cnt
            modifiedCount += cnt
          }
        }

        for(ps <- insertPs){
          val res = ps.executeBatch()
          matchCount += res.sum
        }

      }finally {
        try {
          for (ps <- insertPs) ps.close()
        }finally {
          for(ps <- updatePs) ps.close()
        }
      }
    }

    new UpdateResult(matchCount.toLong, modifiedCount.toLong, null)
  }

  def updateOne(filter: Bson, update: Bson, options: UpdateOptions, useMi:Boolean): UpdateResult = {
    val snm = Database.schemaName(nm)


    val res  = if(!useMi) null else session { c =>
      mi.update(snm, c, true, util.Collections.singletonList(new Update(filter, update, options)))
    }

    if(res != null) res
    else {
      var result:Option[UpdateResult] = None

      val filterMap = filter.asInstanceOf[util.Map[String, Object]]

      val wh = if (emptyFilter(filter)) None else Some(query().apply(filterMap))
      val where = wh.map(w => "where " + w.sql).getOrElse("")
      val updater = merge()

      session { c =>

        val sql = s"select \"id\", \"data\", \"version\" from $snm $where"
        if (SqlQuery.logger.isTraceEnabled)
          SqlQuery.logger.trace("sql: " +Debug.debugParams(sql, wh.map(_.params).getOrElse(Nil)))

        val obj = c.prepareStatement(sql, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY) | { ps =>
          for (w <- wh) w.setParams(ps, 1)
          ps.executeQuery() | { rs =>
            if (rs.next()) {
              val id = rs.getString(1)
              val data = rs.getString(2)
              val version = rs.getLong(3)
              Some((id, data, version))
            } else None
          }
        }

        if (obj.isDefined) {
          val af = if (options == null) null else options.getArrayFilters
          val act = toJson().fromSql(obj.get._2)
          val res = updater.apply(act, update, af, false)
          val json = toJson().toSql(res)

          val sql = s"update $snm set \"data\" = ? ::jsonb , \"version\" = \"version\" + 1 where \"id\" = ? and \"version\" = ?"
          if (SqlQuery.logger.isTraceEnabled)
            SqlQuery.logger.trace("sql: " +sql)

          val id = obj.get._1
          val version = obj.get._3

          c.prepareStatement(sql) | { ps =>
            ps.setString(1, json)
            ps.setString(2, id)
            ps.setLong(3, version)
            val cnt = ps.executeUpdate()
            if (cnt > 1) {
              throw new SqlSateException("update count " + id + " > 1")
            } else if (cnt == 0) {
              result = Some( UpdateResult.acknowledged(0L, 0L, null) )
            }
          }

          if(result.isEmpty) {
            result = Some(UpdateResult.acknowledged(1L, 1L, null))
          }


        } else {
          if (options != null && options.isUpsert) {
            val res = updater.apply(new util.HashMap[String, Object](), update, options.getArrayFilters, true)
            val json = toJson().toSql(res)

            val sql = s"insert into $snm(\"id\", \"data\", \"version\") values (?, ? ::jsonb , 0)"
            if (SqlQuery.logger.isTraceEnabled)
              SqlQuery.logger.trace("sql: " + sql)

            val filterId = filterMap.get("_id")
            val id = if (filterId == null) UUID.randomUUID().toString else filterId.toString

            c.prepareStatement(sql) | { ps =>
              ps.setString(1, id)
              ps.setString(2, json)
              ps.execute()
            }

            result = Some( UpdateResult.acknowledged(0L, 1L, new BsonString(id)) )
          } else {
            result = Some( UpdateResult.acknowledged(0L, 0L, null) )
          }
        }
      }

      result.get
    }


  }

  override def findOneAndUpdate(filter: Bson, update: Bson, options: FindOneAndUpdateOptions): Document = {
    findOneAndUpdateTry(filter, update, options)
  }

  def findOneAndUpdateTry(filter: Bson, update: Bson, options: FindOneAndUpdateOptions): Document = {
    session { c =>

      val filterMap = filter.asInstanceOf[util.Map[String, Object]]
      val wh = if (emptyFilter(filter)) None else Some(query().apply(filterMap))
      val where = wh.map(w => " where " + w.sql).getOrElse("")

      val snm = Database.schemaName(nm)

      val updater = merge()

      val sql = s"select \"id\", \"data\", \"version\" from $snm $where"
      if (SqlQuery.logger.isTraceEnabled)
        SqlQuery.logger.trace("sql: " +Debug.debugParams(sql, wh.map(_.params).getOrElse(Nil)))

      val obj = c.prepareStatement(sql, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY) | { ps =>
        for (w <- wh) w.setParams(ps, 1)
        ps.executeQuery() | { rs =>
          if (rs.next()) {
            val id = rs.getString(1)
            val data = rs.getString(2)
            val version = rs.getLong(3)
            Some((id, data, version))
          } else None
        }
      }

      if (obj.isDefined) {
        val act = toJson().fromSql(obj.get._2)
        val res = updater.apply(act, update, null, false)
        val json = toJson().toSql(res)

        val sql = s"update $snm set \"data\" = ? ::jsonb , \"version\" = \"version\" + 1 where \"id\" = ? and \"version\" = ?"
        if (SqlQuery.logger.isTraceEnabled)
          SqlQuery.logger.trace("sql: " +sql)

        val id = obj.get._1
        val version = obj.get._3

        c.prepareStatement(sql) | { ps =>
          ps.setString(1, json)
          ps.setString(2, id)
          ps.setLong(3, version)
          val cnt = ps.executeUpdate()
          if (cnt != 1)
            throw new RuntimeException("update " + id + " failed")
        }

        if (options == null || options.getReturnDocument == ReturnDocument.BEFORE) new Document(act) else new Document(res)
      } else {
        if (options != null && options.isUpsert) {
          val res = updater.apply(if (filterMap == null) new util.HashMap[String, Object]() else filterMap, update, null, true)
          val json = toJson().toSql(res)

          val sql = s"insert into $snm(\"id\", \"data\", \"version\") values (?, ? ::jsonb , 0)"
          if (SqlQuery.logger.isTraceEnabled)
            SqlQuery.logger.trace("sql: " + sql)

          val filterId = filterMap.get("_id")
          val id = if (filterId == null) UUID.randomUUID().toString else filterId.toString

          c.prepareStatement(sql) | { ps =>
            ps.setString(1, id)
            ps.setString(2, json)
            ps.execute()
          }

          if (options.getReturnDocument == ReturnDocument.AFTER) new Document(res) else null
        } else {
          null
        }
      }

    }
  }

  override def bulkWrite(requests: util.List[WriteModel[Document]], options: BulkWriteOptions): BulkWriteResult = {
    var insertedCount = 0L
    var matchedCount = 0L

    if(requests != null){
      val toInsert = mutable.ArrayBuffer[Document]()
      val toReplace = new util.ArrayList[Replace]()
      val toUpdate = new util.ArrayList[Update]()
      val toDelete = new util.ArrayList[Bson]()
      val toDeleteMany = new util.ArrayList[Bson]()

      for(w <- requests.asScala) w match {

        case rm: ReplaceOneModel[_] =>
          val r = new ReplaceOptions()
          val uo = rm.getOptions
          if(uo != null) r.upsert(uo.isUpsert)

          toReplace.add(new Replace(rm.getFilter, rm.getReplacement.asInstanceOf[Document], r))

//          val res = replaceOne(rm.getFilter, rm.getReplacement.asInstanceOf[Document], rm.getOptions)
//          matchedCount += res.getMatchedCount
//          if(res.getModifiedCount == 1 && res.getMatchedCount == 0) insertedCount += 1

        case rm: UpdateOneModel[_] =>
          toUpdate.add(new Update(rm.getFilter, rm.getUpdate, rm.getOptions))
//          val res = updateOne(rm.getFilter, rm.getUpdate, rm.getOptions)
//          matchedCount += res.getMatchedCount
//          if(res.getModifiedCount == 1 && res.getMatchedCount == 0) insertedCount += 1

        case rm: DeleteOneModel[_] =>
          toDelete.add(rm.getFilter)

        case rm: DeleteManyModel[_] =>
          toDeleteMany.add(rm.getFilter)
          // val res = deleteOneImpl(rm.getFilter)
          // matchedCount += res

        case io:InsertOneModel[_] =>
          toInsert += io.getDocument.asInstanceOf[Document]
          insertedCount += 1
      }

      if(!toReplace.isEmpty){
        val r =  session { c =>
          val snm = Database.schemaName(nm)
          mi.replace(snm, c, toReplace)
        }

        if(r != null) {
          matchedCount += r.getMatchedCount
          if(r.getModifiedCount == 1 && r.getMatchedCount == 0) insertedCount += 1
        }else{
            val res = replaceOne(toReplace)
            matchedCount += res.getMatchedCount
            if(res.getModifiedCount == 1 && res.getMatchedCount == 0) insertedCount += 1
        }

      }

      if(!toUpdate.isEmpty){
        val r =  session { c =>
          val snm = Database.schemaName(nm)
          mi.update(snm, c, true, toUpdate)
        }

        if(r != null) {
          matchedCount += r.getMatchedCount
          if(r.getModifiedCount == 1 && r.getMatchedCount == 0) insertedCount += 1
        }else{
          val res = updateOne(toUpdate)
          matchedCount += res.getMatchedCount
          if(res.getModifiedCount == 1 && res.getMatchedCount == 0) insertedCount += 1
        }

      }

      if(!toDelete.isEmpty){
        val r =  session { c =>
          val snm = Database.schemaName(nm)
          mi.delete(snm, c, true, toDelete)
        }

        if(r != null) {
          matchedCount += r.getDeletedCount
        }else{
          val res = deleteOne(toDelete)
          matchedCount += res
        }

      }

      if(!toDeleteMany.isEmpty){
        val r =  session { c =>
          val snm = Database.schemaName(nm)
          mi.delete(snm, c, false, toDeleteMany)
        }

        if(r != null) {
          matchedCount += r.getDeletedCount
        }else{
          val res = deleteMany(toDeleteMany)
          matchedCount += res.getDeletedCount
        }

      }

      if(toInsert.nonEmpty){
        insert(toInsert)
      }

    }

    new BulkWriteResult(insertedCount.toInt, matchedCount.toInt)
  }

  override def insertMany(documents: util.List[Document]): Unit = {
    insert(documents.asScala)
  }

  override def createVirtualColumn(name:String, path: String): Unit = {
    Database.createColumn(this, nm, name, path)
  }

  override def createIndex(p: Bson): Unit = createIndex(p, null)

  override def createIndex(p: Bson, o: IndexOptions): Unit = {
    p match {
      case mm: util.Map[_, _] =>
        val m = mm.asInstanceOf[util.Map[String, Object]].asScala
        val fullText = if(o == null || o.getTextVersion == null) false else o.getTextVersion > 0

        val f = if(o != null && o.filter != null){
          val p = query().apply(o.filter.asInstanceOf[util.Map[String, Object]])
          Some(p)
        }else{
          None
        }

        var col: String = null
        if(o != null && o.getCollate != null){
          col = o.getCollate
        }

        Database.index(this, nm, m.keys.toList, if(o == null) false else o.isUnique, fullText, if(o == null) null else o.getName, f, col)
      case a =>
    }
  }

  override def dropIndex(indexName: String): Unit = {}

  override def listIndexes(): ListIndexesIterable[Document] = {
    new ListIndexesIterable[Document]{

      override def iterator(): MongoCursor[Document] = new MongoCursor[Document]{
        val l = Database.index(Collection.this, nm).iterator

        override def hasNext(): Boolean = l.hasNext
        override def next(): Document = {
          val x = l.next()

          val k = new Document()
          for(j <- x.key) {
            k.put(j, java.lang.Integer.valueOf(1))
          }

          val d = new Document()
          d.put("name", x.nm)
          d.put("key", k)
          d.put("unique", java.lang.Boolean.valueOf(x.unique))
          d
        }

        override def close(): Unit = {}
      }
      override def first(): Document = {
        val i = iterator()
        if(i.hasNext()) i.next()
        else null
      }
    }
  }
}
