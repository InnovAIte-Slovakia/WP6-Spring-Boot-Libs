package com.gratex.bl.sql

import com.gratex.*
import com.mongodb.client.SqlConnection

import java.sql.ResultSet
import scala.jdk.CollectionConverters.*

class TableDiff(ds: SqlConnection, nm:String, model:ModelMap) {

  def sqlType(tpe:String) = {
    tpe match {
      case "string" => "varchar"
      case "boolean" => "int"
      case "int" => "int"
      case "long" => "bigint"
      case "date" => "date"
      case "datetime" => "datetime"
      case "time" => "time"
      case "decimal" => "decimal"
      case "currency" => "decimal"
    }
  }

  def alter() = {
    val sb = new StringBuilder()

    val props = new java.util.HashMap(model.get("properties").asInstanceOf[ModelMap])

    ds.newConnection()|{ c =>
      c.prepareStatement("select COLUMN_NAME, DATA_TYPE from INFORMATION_SCHEMA.COLUMNS where TABLE_NAME = '"+nm+"'", ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)|{ ps =>
        ps.executeQuery()|{ rs =>
          while (rs.next()){
            val cnm = rs.getString(1)
            val tpe = rs.getString(2)

            val prop = props.remove(cnm).asInstanceOf[ModelMap]
            if(prop == null){
              sb ++= "ALTER TABLE ["+nm+"] DROP COLUMN "+cnm+";\n"
            }else{
              val t = sqlType(prop.get("type").toString)
              if(t != tpe){
                sb ++= "ALTER TABLE ["+nm+"] ALTER COLUMN "+cnm+" "+t+";\n"
              }
            }

          }
        }

      }
    }

    for(p <- props.asScala){
      sb ++= "ALTER TABLE ["+nm+"] ADD "+p._1+" "+sqlType(p._2.asInstanceOf[ModelMap].get("type").toString)+";\n"
    }

    sb.toString()
  }

}
