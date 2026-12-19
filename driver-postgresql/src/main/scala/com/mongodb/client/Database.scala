package com.mongodb.client

import com.gratex.*
import com.gratex.bl.database.{MapInfo, SqlColumnDefinition}

import java.sql.ResultSet
import java.util
import java.util.concurrent.ConcurrentHashMap
import scala.collection.mutable
import scala.util.control.NonFatal

object Database {

  @volatile
  var trackQuery = false

  def trackQuery(t: Boolean): Unit = {
    trackQuery = t
  }

  def schemaName(nm:String) = {
    if(nm.contains("#")){
      val s = nm.split("#")
      "\""+s(0)+"\".\""+s(1)+"\""
    }else "public.\""+nm+"\""
  }

  def tableName(nm:String) = {
    if(nm.contains("#")){
      val s = nm.split("#")
      s(1)
    }else nm
  }

  def tableSchema(nm:String) = {
    if(nm.contains("#")){
      val s = nm.split("#")
      Some(s(0))
    }else None
  }

  def tableNames(ds: SqlConnection):util.List[String] = {
    val l = new util.ArrayList[String]()
    ds.session{ c =>
      c.prepareStatement("SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES", ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)|{ ps =>
        ps.executeQuery()|{ rs =>
          while (rs.next()) {
            l.add(rs.getString(1))
          }
        }
      }
    }
    l
  }

  val cached = new ConcurrentHashMap[String, Map[String, SqlColumn]]()

  def tableStructure(nm:String, ds: SqlConnection):Map[String, SqlColumn] = {
    val r = cached.get(nm)
    if(r != null) r
    else {
      val m = mutable.Map[String, SqlColumn]()
      ds.session { c =>
        val tnm = tableName(nm)
        val sch = tableSchema(nm).map { s => " and TABLE_SCHEMA = '" + s + "'" }.getOrElse("")
        c.prepareStatement(
          s"""select i.COLUMN_NAME, i.DATA_TYPE, '' as definition, i.IS_NULLABLE, i.CHARACTER_MAXIMUM_LENGTH, i.NUMERIC_PRECISION, i.NUMERIC_PRECISION_RADIX, i.DATETIME_PRECISION
             | from INFORMATION_SCHEMA.COLUMNS i
             |	 where i.TABLE_NAME = '$tnm'""".stripMargin + sch, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY) | { ps =>

          ps.executeQuery() | { rs =>
            while (rs.next()) {
              m.put(rs.getString(1), SqlColumn(rs.getString(2), rs.getString(3),
                rs.getBoolean(4), rs.getLong(5), rs.getInt(6), rs.getInt(7), rs.getInt(8)))
            }
          }
        }
      }
      val nr = m.toMap
      cached.put(nm, nr)
      nr
    }
  }

  case class SqlColumn(tpe:String, definition:String, nullable:Boolean, charLength:Long, numPrecision:Int, numRadixPrecision:Int, datePrecision:Int){
      def isJson: Boolean = {
        definition != null && {
          val d = definition.toLowerCase()
          d.contains("->")
        }
      }
  }

  val existsSet = util.Collections.synchronizedSet(new util.HashSet[String]())

  def exists(ds: SqlConnection, nm:String) :Boolean = {
    if(existsSet.contains(nm)) true
    else {
      ds.session { c =>
        val tnm = tableName(nm)
        val sch = tableSchema(nm).map{ s => " and table_schema = '"+s+"'" }.getOrElse("")
        c.prepareStatement("SELECT count(*) FROM information_schema.tables WHERE table_name = '" + tnm + "'"+sch, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY) | { ps =>
          ps.executeQuery() | { rs =>
            rs.next()
            if(rs.getInt(1) > 0){

              existsSet.add(nm)
              true
            }else false
          }
        }
      }
    }
  }

  val viewSet = util.Collections.synchronizedSet(new util.HashSet[String]())

  def view(ds: SqlConnection, nm: String): Boolean = {
    if (viewSet.contains(nm)) true
    else {
      ds.session { c =>
        val tnm = tableName(nm)
        val sch = tableSchema(nm).map { s => " and table_schema = '" + s + "'" }.getOrElse("")
        c.prepareStatement("SELECT count(*) FROM information_schema.tables WHERE table_type  = 'VIEW' and table_name = '" + tnm + "'" + sch, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY) | { ps =>
          ps.executeQuery() | { rs =>
            rs.next()
            if (rs.getInt(1) > 0) {

              viewSet.add(nm)
              true
            } else false
          }
        }
      }
    }
  }

  def toJsonPath(path:String, obj:Boolean = true) ={
    val p = path.split("\\.").map("'"+_+"'")
    val sb = new StringBuilder()
    for(i <- p.indices){
      if(i > 0) sb ++= " "

      if(obj && i + 1 == p.length) sb ++= "->> "
      else sb ++= "-> "
      sb ++= p(i)
    }
    sb.toString()
  }

  def createColumn(ds: SqlConnection, colNm:String, coll:String, path:String):Unit = {
    ds.newConnection()| { c =>
      c.setAutoCommit(true)
      c.prepareStatement(
        s"""
           |ALTER TABLE ${schemaName(colNm)}
           |ADD $coll  GENERATED ALWAYS AS data ${toJsonPath(path)} STORED
           |""".stripMargin) | { ps =>

        try {
          ps.execute()
        } catch {
          case NonFatal(e) =>
            e.printStackTrace()
        }
      }
    }
  }

  case class Index(nm:String, key:List[String], unique:Boolean)

  def index(ds: SqlConnection, colNm:String) = {
    val l = mutable.ArrayBuffer[Index]()
    ds.session { c =>
      c.prepareStatement(
        s"""
           | select indexname , indexdef
           | from pg_indexes where tablename = '${colNm}'
           |
           |""".stripMargin) | { ps =>
        ps.executeQuery() | { rs =>
          while (rs.next) {
            // CREATE UNIQUE INDEX pk_doc_type ON public."doc.type" USING btree (code)
            val nm = rs.getString(1)
            val idef = rs.getString(2)
            val unique  = idef.toUpperCase().contains(" UNIQUE ")

            var keys:List[String] = Nil

            val zs = idef.indexOf("(")
            val ze = idef.lastIndexOf(")")

            if(zs > 0 && ze > zs ) {
              val cls = idef.substring(zs + 1, ze)
              for(c <-  cls.split("\\,")){
                if(c.contains("->>")){
                  val qs = c.indexOf("'")
                  val qe = c.lastIndexOf("\'")
                  if(qs > 0 && qe > qs ) {
                    keys = c.substring(qs + 1, qe).trim :: keys
                  }
                }else {
                  keys = c.trim :: keys
                }
              }
            }

            l += Index(nm, keys, unique)
          }
        }
      }
    }
    l
  }

  def index(ds: SqlConnection, colNm:String, nm:List[String], unique:Boolean, fullText:Boolean, userIndNm:String, filter:Option[Query#SqlPart], collate:String) :Unit = {
    val existing = index(ds, colNm)
    val find = existing.exists( x => x.key.toSet == nm.toSet )
    if(!find) {
      val inm = if(userIndNm == null) colNm + nm.mkString("_")+"_idx" else colNm+"_"+userIndNm
      // CREATE UNIQUE INDEX doc_rule__revision_created_user_idx ON public."doc.rule" (_revision_created_user);
      val tab = tableStructure(colNm, ds)

      var using = ""
      var options = ""
      val col = if(collate == null) "" else {
        using = " USING gin "
        options = " gin_trgm_ops "
        s" COLLATE $collate "
      }


      var ddl = s" CREATE ${ if(unique) " UNIQUE " else "" } INDEX \"$inm\" ON public.\"$colNm\" $using (${ nm.map(x =>
        if(tab.contains(x) ) {
          "\"" + x + "\"" + col
        }else if(tab.contains(x.replace(".", "_"))){
          "\"" + x.replace(".", "_") + "\"" + col
        } else {
          " ( data ->> '" + x + "' ) " + col
        }
      ).mkString(" , ") } $options ) "

      if(filter.isDefined) {
        val f = filter.get
        var s = f.sql
        for(p <- f.params){
          val x = p match {
            case _:String => "'" + p + "'"
            case _ => p.toString
          }
          s = s.replaceFirst("\\?", x)
        }
        ddl += " WHERE " + s
      }

      try {
        ds.session { c =>
          c.prepareStatement(ddl) | { ps =>
            ps.executeUpdate()
          }
        }
      }catch {
        case NonFatal(e) =>
          MongoClient.LOGGER.error(e.getMessage)
      }

    }
  }

  def drop(ds: SqlConnection, nm:String) :Unit = {
    if(exists(ds, nm)) {
      ds.session{ c =>
        c.prepareStatement(
          s"""
             |DROP TABLE IF EXISTS ${schemaName(nm)};
             |""".stripMargin) | { ps =>
          ps.execute()
        }
      }
      existsSet.remove(nm)
      cached.remove(nm)
    }
  }

  @volatile
  var dropCreate: Boolean = false

  @volatile
  var dropExclude: String = ""

  val dropCreateSet = util.Collections.synchronizedSet(new util.HashSet[String]())

  def create(ds: SqlConnection, nm:String, mi: MapInfo) :Unit = {
    if (dropCreate) {
      if (dropCreateSet.add(nm)) {
        var dr = true
        val de = dropExclude.trim

        if (de != null && de.nonEmpty) {
          for (ss <- de.split("\\,") if dr && ss.trim.nonEmpty) {
            val s = ss.trim
            if (s.endsWith("*")) {
              if (nm.toLowerCase.startsWith(s.toLowerCase.dropRight(1))) {
                dr = false
              }
            } else if (s.startsWith("*")) {
              if (nm.toLowerCase.endsWith(s.toLowerCase.drop(1))) {
                dr = false
              }
            } else {
              if (s.equalsIgnoreCase(nm)) {
                dr = false
              }
            }
          }
        }

        if (dr) {
          drop(ds, nm)
        }

      }
    }

    if(!exists(ds, nm)) {
      ds.newConnection() | { c =>

        if(mi == null || (!mi.createModel(nm, c)) ){
          c.prepareStatement(
            s"""
               |create table ${schemaName(nm)} (
               |    id character varying not null,
               |    data jsonb,
               |    version bigint,
               |
               |    PRIMARY KEY (id)
               |)
               |""".stripMargin) | { ps =>
            ps.execute()
          }

        }
      }
    }else if(mi != null) {

      if (!view(ds, nm)) {

        val str = tableStructure(nm, ds)
        val l = new util.ArrayList[SqlColumnDefinition](str.size)
        for (c <- str) l.add(new SqlColumnDefinition {
          override def name(): String = c._1
          override def `type`(): String = c._2.tpe
          override def definition(): String = c._2.definition
          override def nullable(): Boolean = c._2.nullable
          override def charLength(): Long = c._2.charLength
          override def numPrecision(): Int = c._2.numPrecision
          override def numRadixPrecision(): Int = c._2.numRadixPrecision
          override def datePrecision(): Int = c._2.datePrecision
        })
        ds.newConnection() | { c =>
          if (mi.updateModel(nm, l, c)) {
            cached.remove(nm)
          }
        }
      }

    }
  }

  def clear():Unit = {
    cached.clear()
    existsSet.clear()
  }

}
