package com.mongodb

import com.gratex.bl.database.PathInfo
import com.gratex.bl.database.PathInfo.Type
import com.mongodb.client.Query
import com.mongodb.client.model.Filters
import groovy.lang
import org.junit.jupiter.api.Test
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

import java.util
import java.util.Collections
import scala.jdk.CollectionConverters.*

/*{
	"info": {
		"type": 1,
		"address": [{
			"town": "Bristol",
			"county": "Avon",
			"country": "England",
            "tags": ["Sport", "Water polo"],
            "info":[{
                "tpe": "A1"
            },{
                "tpe": "A2"
            }]
		},{
			"town": "Melbern",
			"county": "Wels",
			"country": "England",
            "tags": ["Sport", "Golf"],
            "info":[{
                "tpe": "A1"
            },{
                "tpe": "A3"
            }]
		}],
		"tags": ["Sport", "Water polo"]
	},
	"type": "Basic",
    "tpes": [{
        "bool": true,
        "num" : 12,
        "real" : 12.5
    }]
}*/
class QueryTest extends should.Matchers {

  val pathInfo = new PathInfo{
    override def getType(paths: util.List[String], exception: Boolean): Type = ???
    override def localized(paths: util.List[String]): String = ???
    override def getModelPathInfo(paths: util.List[String]): PathInfo = ???
    override def isDiacriticRemoved(paths: util.List[String]): Boolean = ???
    override def isSubCollection(paths: util.List[String]): Boolean = ???
    override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = ???
    override def isReference(paths: util.List[String]): Boolean = ???
    override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = ???
    override def getEntityId: String = ???
    override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
    override def isArray(path: util.List[String]): Boolean = {
      if(path == List("info", "address").asJava) true
      else if(path == List("info", "address", "tags").asJava) true
      else if(path == List("info", "address", "info").asJava) true
      else if(path == List("info", "tags").asJava) true
      else false
    }

    override def getType(path: util.List[String]): Type = {
      if(path == List("info").asJava) PathInfo.Type.Object
      else if(path == List("type").asJava) PathInfo.Type.String
      else if(path == List("info", "type").asJava) PathInfo.Type.Decimal
      else if(path == List("info", "tags").asJava) PathInfo.Type.String
      else if(path == List("info", "address", "town").asJava) PathInfo.Type.String
      else if(path == List("info", "address", "county").asJava) PathInfo.Type.String
      else if(path == List("info", "address", "tags").asJava) PathInfo.Type.String
      else if(path == List("info", "address", "info").asJava) PathInfo.Type.Object
      else if(path == List("info", "address", "info", "tpe").asJava) PathInfo.Type.String
      else if(path == List("info", "address").asJava) PathInfo.Type.Object
      else throw new IllegalArgumentException()
    }

    override def getSchema: String = ""
  }

  @Test
  def simple() = {
    val q = new Query(null, pathInfo)

    val sql = q.apply(Filters.and(
      Filters.eq("info.type", 1),
      Filters.eq("type", "Basic")
    ))

    println(sql.sql)
    assert(sql.sql == "( (data -> 'info' ->> 'type' ) = ? AND (data ->> 'type' ) = ? )")
    assert(sql.params == List(1, "Basic"))
  }

  @Test
  def array() = {
    val q = new Query(null, pathInfo)

    val sql = q.apply(
      Filters.eq("info.address.town", "Bristol")
    )

    println(sql.sql)
    assert(sql.sql == "EXISTS( SELECT * FROM OPENJSON(data, '$.info.address') WITH (x1 NVARCHAR(max) '$' AS JSON ) as x2 where JSON_VALUE(x1, '$.town') = ? )")
    assert(sql.params == List("Bristol"))
  }

  @Test
  def arrayValue() = {
    val q = new Query(null, pathInfo)

    val sql = q.apply(
      Filters.eq("info.tags", "Sport")
    )

    assert(sql.sql == "exists( select * from OPENJSON(data, '$.info.tags') WITH (x1 varchar(max) '$' ) as x2 where x1 = ? )")
    assert(sql.params == List("Sport"))
  }

  @Test
  def arrayValueInArray() = {
    val q = new Query(null, pathInfo)

    val sql = q.apply(
      Filters.eq("info.address.tags", "Golf")
    )

    assert(sql.sql == "EXISTS( SELECT * FROM OPENJSON(data, '$.info.address') WITH (x1 NVARCHAR(max) '$' AS JSON ) as x4 where exists( select * from OPENJSON(x1, '$.tags') WITH (x2 varchar(max) '$' ) as x3 where x2 = ? ) )")
    assert(sql.params == List("Golf"))
  }

  @Test
  def valueInArray() = {
    val q = new Query(null, pathInfo)

    val sql = q.apply(
      Filters.eq("info.address.info.tpe", "A1")
    )

    assert(sql.sql == "EXISTS( SELECT * FROM OPENJSON(data, '$.info.address') WITH (x1 NVARCHAR(max) '$' AS JSON ) as x4 where EXISTS( SELECT * FROM OPENJSON(x1, '$.info') WITH (x2 NVARCHAR(max) '$' AS JSON ) as x3 where JSON_VALUE(x2, '$.tpe') = ? ) )")
    assert(sql.params == List("A1"))
  }

  @Test
  def elemMatch() = {
    val q = new Query(null, pathInfo)

    val sql = q.apply(
      Filters.elemMatch("info.address", Filters.and(
        Filters.eq("town", "Bristol"),
        Filters.eq("county", "Avon")
        )
      )
    )

    assert(sql.sql == "EXISTS( SELECT * FROM OPENJSON(data, '$.info.address') WITH (x1 NVARCHAR(max) '$' AS JSON ) as x2 where ( JSON_VALUE(x1, '$.town') = ? AND JSON_VALUE(x1, '$.county') = ? ) )")
    assert(sql.params == List("Bristol", "Avon"))
  }

  @Test
  def elemMatchArray() = {
    val q = new Query(null, pathInfo)

    val sql = q.apply(
      Filters.elemMatch("info.address", Filters.and(
        Filters.eq("town", "Bristol"),
        Filters.eq("tags", "Sport")
      ))
    )

    assert(sql.sql == "EXISTS( SELECT * FROM OPENJSON(data, '$.info.address') WITH (x1 NVARCHAR(max) '$' AS JSON ) as x4 where ( JSON_VALUE(x1, '$.town') = ? AND exists( select * from OPENJSON(x1, '$.tags') WITH (x2 varchar(max) '$' ) as x3 where x2 = ? ) ) )")
    assert(sql.params == List("Bristol", "Sport"))
  }

  @Test
  def regex2() = {
    val q = new Query(null, pathInfo)

    val sql = q.apply(
      Filters.regex("info", "abc")
    )

    println(sql.sql)
    println(sql.params)
  }

  @Test
  def contains() = {
    val q = new Query(null, pathInfo)

    val sql = q.apply(
      Filters.regex("test", "abc", "f")
    )

    println(sql.sql)
    println(sql.params)
  }

}
