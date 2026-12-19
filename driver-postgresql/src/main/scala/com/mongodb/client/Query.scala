package com.mongodb.client

import com.gratex.bl.database.{DriverContext, LocalizedStringType, PathInfo}
import com.mongodb.client.Database.SqlColumn
import org.bson.types.ObjectId

import java.sql.PreparedStatement
import java.time.{Duration, LocalDate, LocalDateTime, LocalTime}
import java.util
//import org.joda.time.{Duration, LocalDate, LocalDateTime, LocalTime}

import scala.collection.mutable
import scala.jdk.CollectionConverters.*

object Query{

  def convertToJdbc(v:Object) :Object= v match {
    case t:String => t
    case t:CharSequence => t.toString
    case t:LocalTime => java.sql.Time.valueOf(t)
    case t:LocalDate => java.sql.Date.valueOf(t)
    case t:LocalDateTime => java.sql.Timestamp.valueOf(t)
    case t:ObjectId => t.toString
    case t:LocalizedStringType => t.getValue
    case t:Duration => java.lang.Long.valueOf( t.toMillis )
    case a => a
  }

  def convertToJdbcJson(v:Object) :Object= v match {
    case t:LocalTime => t.toString
    case t:LocalDate => t.toString
    case t:String => t
    case t:CharSequence => t.toString
    case t:LocalDateTime => t.toString
    case t:ObjectId => t.toString
    case t:LocalizedStringType => t.getValue
    case t:Duration => java.lang.Long.valueOf( t.toMillis)
    case a => a
  }

}

class Query (ds: SqlConnection, ti:PathInfo, mainColumns:Map[String, SqlColumn] = Map.empty, mainDataPrefix:String = ""){

  def convertToJdbc(v:Object) :Object = Query.convertToJdbcJson(v)

  case class SqlPart(sql:String, params:List[Object]){
    def setParams(ps: PreparedStatement, i:Int):Unit = {
      var ind = i
      for(p <- params){
        ps.setObject(ind, convertToJdbc(p))
        ind += 1
      }
    }
  }
  case class SqlPath(json:String, prefix:List[String], path:List[String])

  def joinRes(res: mutable.ArrayBuffer[SqlPart], join:String): SqlPart = {
    if(res.size == 1) res.head else SqlPart("( "+res.map(_.sql).mkString(join)+" )", res.flatMap(_.params).toList)
  }

  def apply(q: util.Map[String, Object]): SqlPart = {
    val pref = if(mainDataPrefix.isEmpty) "data" else mainDataPrefix+".data"
    apply(q, SqlPath(pref, Nil, Nil), true)
  }

  def apply(q: util.Map[String, Object], path:SqlPath, validate:Boolean): SqlPart = {
    val res = new mutable.ArrayBuffer[SqlPart](q.size())
    for(i <- q.asScala){
      i._1  match {
        case "$expr" if i._2.isInstanceOf[util.Map[_,_]] =>
          val v = i._2.asInstanceOf[util.Map[String,_]].asScala.head
          res += SqlPart( " ( "+ v._1.replace("{table}", mainDataPrefix) + " ) ", v._2 match {
            case null => Nil
            case c: util.Collection[_] =>
              c.asInstanceOf[util.Collection[Object]].asScala.toList
            case a:Object => List(a)
          })
        case "$and" if i._2.isInstanceOf[util.List[_]] =>
          res += andOr(i._2.asInstanceOf[util.List[_]], " AND ", path, validate)
        case "$or" if i._2.isInstanceOf[util.List[_]] =>
          res += andOr(i._2.asInstanceOf[util.List[_]], " OR ", path, validate)
        case "$not" if i._2.isInstanceOf[util.Map[_,_]] =>
          val pn = apply(i._2.asInstanceOf[util.Map[String,Object]], path, validate)
          res += SqlPart( " NOT ( "+pn.sql +" ) ", pn.params )
        case f if !f.startsWith("$") =>
          res += simplePart(i._1, i._2, path, mainColumns, mainDataPrefix, validate, i._1)
      }
    }

    joinRes(res, " AND ")
  }

  def andOr(v:util.List[_], join:String, path:SqlPath, validate:Boolean): SqlPart = {
    val res = new mutable.ArrayBuffer[SqlPart](v.size())
    for(i <- v.asScala) i match {
      case m: util.Map[_,_] =>
        res += apply(m.asInstanceOf[util.Map[String, Object]], path, validate)
    }
    joinRes(res, join)
  }

  def simplePart(f: String, v: AnyRef, path: SqlPath, columns: Map[String, SqlColumn], dataPrefix: String, validate: Boolean, modelPath:String): SqlPart = {
    var res: Option[SqlPart] = None

    val pt = f.split("\\.")
    for (i <- (1 until pt.size).reverse if res.isEmpty) {
      val jPth = pt.take(i).toList.asJava

      val ir = ti.isReference(jPth)
      if (ir || ti.isSubCollection(jPth)) {
        val (scNm, coll, ref) = if (ir) {
          val t = ti.getReference(jPth)
          (t.getV1, t.getV2, pt.take(i).mkString("."))
        } else {
          val t = ti.getSubCollection(jPth)
          (t.getV1, t.getV2, ti.getEntityId)
        }
        val joinTable = Database.schemaName(scNm)

        val str = Database.tableStructure(scNm, ds)
        val alias = newId()

        val sql = simplePart(pt.drop(i).mkString("."), v, SqlPath(path.json, Nil, Nil), str, alias, false, modelPath)

        val nRef = ref.replace(".", "_")
        val tRef = if (columns.exists(_._1 == nRef)) nRef else{
          DriverContext.language match {
            case Some(lang) =>
              val langRef = nRef+"_"+lang
              if (columns.exists(_._1 == langRef)) langRef else ref
            case None => ref
          }
        }

        res = Some(SqlPart("EXISTS( SELECT * FROM " + joinTable + " " + alias + " where " + alias + ".\"" + coll + "\" = " + dataPrefix + ".\"" + tRef + "\" and " + sql.sql + " )", sql.params))
      }
    }

    res.getOrElse(simple(f, v, path, columns, dataPrefix, validate, modelPath))
  }

  def simple(f:String, v:AnyRef, path:SqlPath, columns:Map[String, SqlColumn], dataPrefix:String, validate:Boolean, modelPath:String): SqlPart = v match {
    case m:util.Map[_,_] if m.size() == 1 && !m.containsKey("$regex") =>
      val opVal = m.asInstanceOf[util.Map[String, Object]].asScala.head
      toSql(f, opVal._1, opVal._2, path, columns, dataPrefix, validate, modelPath)
    case rm:util.Map[_,_] if rm.size() == 1 || rm.size() == 2 && rm.containsKey("$regex") =>
      val inRegex = rm.get("$regex").asInstanceOf[String]

      val sb = new mutable.StringBuilder()
      var esc = false
      var dot = false
      for(c <- inRegex.toCharArray){
        if(esc) {
          sb += c
          esc = false
        }else if(dot){
          if(c == '*'){
            sb += '%'
          }else{
            sb += '_'
            sb += c
          }
          dot = false
        }else if(c == '\\'){
          esc = true
        }else if(c == '.'){
          dot = true
        }else{
          sb += c
        }
      }
      val regex = sb.toString()

      val opt = rm.get("$options")

      if(opt == "f"){
        val indNm = f.replace(".", "_")
        SqlPart(" "+indNm+" ~ ? ", List(regex))
      }else if(opt == "i"){
        if(regex.nonEmpty && regex.head.isLetterOrDigit && regex.last.isLetterOrDigit){
          toSql(f, "$like", "%"+regex+"%", path, columns, dataPrefix, validate, Some("i"), modelPath)
        }else {
          var v = regex
          v = if(v.startsWith("^")) v.substring(1) else "%"+v
          v = if(v.endsWith("$")) v.substring(0, v.length-1) else v+"%"

          toSql(f, "$like", v, path, columns, dataPrefix, validate, Some("i"), modelPath)
        }
      }else{
        var v = regex
        v = if(v.startsWith("^")) v.substring(1) else "%"+v
        v = if(v.endsWith("$")) v.substring(0, v.length-1) else v+"%"

        toSql(f, "$like", v, path, columns, dataPrefix, validate, modelPath)
      }

    case a =>
      toSql(f, "$eq", a, path, columns, dataPrefix, validate, modelPath)
  }

  def toSql(f:String, op:String, v:Object, path:SqlPath, columns:Map[String, SqlColumn], dataPrefix:String, validate:Boolean, modelPath:String): SqlPart = {
    toSql(f, op, v, path, columns, dataPrefix, validate, None, modelPath)
  }

  def toSql(f:String, op:String, v:Object, path:SqlPath, columns:Map[String, SqlColumn], dataPrefix:String, validate:Boolean, opt:Option[String], modelPath:String): SqlPart = {
    if(op == "$elemMatch" && v.isInstanceOf[util.Map[_,_]]) {
      val jPth = f.split("\\.").toList.asJava
      if(ti.isSubCollection(jPth)) {
        val (joinTable, coll) = {
          val tmp = ti.getSubCollection(jPth)
          (tmp.getV1, tmp.getV2)
        }
        val alias = newId()
        val sql = new Query(ds, ti.getModelPathInfo(jPth), Database.tableStructure(joinTable, ds), alias).apply(v.asInstanceOf[util.Map[String, Object]])

        SqlPart("EXISTS( SELECT * FROM \"" + joinTable + "\" " + alias + " where " + alias + ".\"" + coll + "\" = " + dataPrefix + ".\"" + coll + "\" and " + sql.sql + " )", sql.params)
      }else {
        toSql(SqlPath(path.json, path.prefix, path.path ++ f.split("\\.")), Nil, v.asInstanceOf[util.Map[String, Object]], columns, dataPrefix, validate)
      }
    }else if(op == "$exists") {
      val sqlOp = v match {
        case java.lang.Boolean.TRUE => "is not null"
        case java.lang.Boolean.FALSE => "is null"
        case i:Integer if i > 0 => "is not null"
        case i:Integer if i <= 0 => "is null"
      }

      val sql = toSql(sqlOp, SqlPath(path.json, path.prefix, path.path ++ f.split("\\.")), Nil, columns, dataPrefix, validate, modelPath)
      SqlPart(sql, Nil)
    }else{

      val cast = v match{
        case iod:ObjectId => " :: uuid "
        case iod:LocalDate => " :: date "
        case iod:LocalDateTime => " :: timestamp "
        case iod:LocalTime => " :: time "
        case iod:java.lang.Boolean => " :: boolean "
        case iod:java.lang.String => " :: varchar "
        case _ =>
          ti.getType(util.Arrays.asList(modelPath.split("\\.")*)) match {
            case a if a == com.gratex.bl.database.PathInfo.Type.ObjectId => " :: uuid "
            case a if a == com.gratex.bl.database.PathInfo.Type.Date => " :: date "
            case a if a == com.gratex.bl.database.PathInfo.Type.Datetime => " :: timestamp "
            case a if a == com.gratex.bl.database.PathInfo.Type.Time => " :: time "
            case a if a == com.gratex.bl.database.PathInfo.Type.Boolean => " :: boolean "
            case _ => ""
          }
      }

      def paramString() = {
        v match {
          case c:util.Collection[_] => c.asScala.map(_ => "?"+cast).mkString(",")
          case _ => "?"+cast
        }
      }

      val sqlOp = op match {
        case "$eq" => "= ?"+cast
        case "$ne" => "!= ?"+cast
        case "$lt" => "< ?"+cast
        case "$lte" => "<= ?"+cast
        case "$gt" => "> ?"+cast
        case "$gte" => ">= ?"+cast
        case "$like" =>
          if(opt.contains("i")) {
            "like ?" + cast + " COLLATE accent_insensitive"
          }else{
            "like ?" + cast
          }
        case "$in" =>
          val sqlp = paramString()
          if(sqlp.isEmpty) "1 = 1"
          else "IN ("+sqlp+")"
        case "$nin" =>
          val sqlp = paramString()
          if(sqlp.isEmpty) "1 = 1"
          else "NOT IN ("+sqlp+")"
      }

      val catOp = " "+cast+" "+sqlOp
      val sql = toSql(catOp, SqlPath(path.json, path.prefix, path.path ++ f.split("\\.")), Nil, columns, dataPrefix, validate, modelPath)

      if(v.isInstanceOf[util.Collection[_]]){
        val col = v.asInstanceOf[util.Collection[Object]].asScala.toList
        SqlPart(sql, col)
      }else {
        SqlPart(sql, List(v))
      }
    }
  }

  def toSql(path:SqlPath, act:List[String], v:util.Map[String,Object], columns:Map[String, SqlColumn], dataPrefix:String, validate:Boolean): SqlPart = {
    val pt = act :+ path.path(act.size)
    if(pt == path.path){
      val alias = newId()
      val sql = apply(v, SqlPath(alias+".value", path.prefix ::: pt, Nil), false)
      SqlPart("EXISTS( SELECT * FROM jsonb_array_elements("+path.json+" "+ Database.toJsonPath( pt.mkString("."), false ) +" ) as "+alias+" where "+sql.sql+" )", sql.params)
    }else{
      val jPth = (path.prefix ::: pt).asJava

      if(ti.isArray(jPth)){
        val alias = newId()
        val sql = toSql(SqlPath(alias+".value", path.prefix ::: pt, path.path.drop(pt.size)), Nil, v, columns, dataPrefix, validate)
        SqlPart("EXISTS( SELECT * FROM jsonb_array_elements("+path.json+" "+ Database.toJsonPath( pt.mkString("."), false ) +" ) as "+alias+" where "+sql+" )", sql.params)
      }else{
        toSql(path, pt, v, columns, dataPrefix, validate)
      }
    }
  }

  def toSql(op:String, path:SqlPath, act:List[String], columns:Map[String, SqlColumn], dataPrefix:String, validate:Boolean, modelPath:String): String = {
    val pt = act :+ path.path(act.size)
    val jPth = modelPath.split("\\.").toList.asJava

    if(pt == path.path){
      val sPt = pt.mkString(".")
      if(ti.isArray(jPth)){
        val coll = "value"
        val tpe = ti.getType(jPth).json() match {
          case PathInfo.JsonType.String => Some("varchar")
          case PathInfo.JsonType.Boolean => Some("boolean")
          case PathInfo.JsonType.Number => Some("numeric")
          case _ => None
        }
        tpe match {
          case Some(tpeType) =>
            val ntId = newId()
            "exists( select * from jsonb_array_elements_text("+path.json+" "+Database.toJsonPath(sPt, false)+" ) as "+ntId+" where "+ntId+"."+coll+" ::  "+tpeType+" "+op+" )"
          case None =>
            if(ti.isArray(jPth)){
              "jsonb_array_length( " + path.json+" "+Database.toJsonPath(sPt, false) + " ) " + op + " :: numeric "
            }else{
              throw new RuntimeException("wrong type "+op +sPt )
            }
        }

      }else {
        if(sPt == "_id") "id "+op
        else{
          val dbc = columns.get(sPt)
          if(dbc.isDefined){
            if(dbc.get.isJson){
              val tiPath = ti.getType(jPth)
//              val pref = if (tiPath == null)
//                "JSON_VALUE"
//              else tiPath.json() match {
//                case PathInfo.JsonType.Object => "json_query"
//                case _ => "JSON_VALUE"
//                //case _ => if(ti.isArray(jPth)) "json_query" else "JSON_VALUE"
//              }

              "(" + path.json + " " + Database.toJsonPath(sPt) + " ) " + op
            }else {
              if(dataPrefix.isEmpty) "\"" + sPt + "\" " + op
              else dataPrefix + ".\"" + sPt + "\" " + op
            }
          }else{
            val alt = sPt.replace(".", "_")
            if(columns.contains(alt)){
              if(dataPrefix.isEmpty) "\""+alt + "\" " + op
              else dataPrefix + ".\""+alt + "\" " + op
            }else {
              val result = DriverContext.language match {
                case Some(lang) =>
                  val langColl = alt+"_"+lang
                  if(columns.contains(langColl)) Some(langColl) else None
                case None =>
                  None
              }

              if(result.isDefined){
                if (dataPrefix.isEmpty) "\"" + result.get + "\" " + op
                else dataPrefix + ".\"" + result.get + "\" " + op
              }else {
                val tiPath = ti.getType(jPth)
                //              val pref = if (tiPath == null)
                //                "JSON_VALUE"
                //              else tiPath.json() match {
                //                case PathInfo.JsonType.Object => "json_query"
                //                case _ => "JSON_VALUE"
                //                //case _ => if (ti.isArray(jPth)) "json_query" else "JSON_VALUE"
                //              }

                "(" + path.json + " " + Database.toJsonPath(sPt) + " ) " + op
              }
            }
          }
        }
      }
    }else{
      if(ti.isArray(jPth)){
        val nId = newId()
        val alias = nId+".value"
        val sql = toSql(op, SqlPath(alias, path.prefix ::: pt, path.path.drop(pt.size)), Nil, columns, dataPrefix, validate, modelPath)
        "EXISTS( SELECT * FROM jsonb_array_elements( "+path.json +" " + Database.toJsonPath(pt.mkString("."), false)+" ) as "+nId+" where "+sql+" )"
      }else{
        toSql(op, path, pt, columns, dataPrefix, validate, modelPath)
      }
    }
  }

  var i = 0
  def newId():String = {
    i += 1
    "x"+i
  }

}
