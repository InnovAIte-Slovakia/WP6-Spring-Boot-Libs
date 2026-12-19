package com.mongodb.client

import com.gratex.bl.database.SqlQuery
import com.mongodb.client.model.Filters
import org.bson.conversions.Bson

class SqlOptions(q: Option[SqlQuery]) {

  def applyWith(a:String): String = {
    if(q.isDefined && q.get.getWith != null) a +" "+q.get.getWith+" " else a
  }
  def template():Option[SqlQuery] = {
    if(q.isDefined && q.get.getSql != null) q else None
  }

  def filter(filter: Object):Object = {
    val f = q.map(_.getFilter).orNull
    if(filter != null && f != null){
      Filters.and(filter.asInstanceOf[Bson], f.asInstanceOf[Bson])
    }else{
      if(f != null) f else filter
    }
  }

}
