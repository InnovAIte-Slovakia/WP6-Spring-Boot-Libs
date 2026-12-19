package com.mongodb

import com.gratex.bl.database.PathInfo.Type
import com.gratex.bl.database.{IMapInfo, PathInfo, SqlQuery}
import com.mongodb.client.MongoClient
import com.mongodb.client.model.{Filters, Projections, Sorts}
import groovy.lang
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

import java.util
import java.util.{Collections, UUID}

// SET TRANSACTION ISOLATION LEVEL READ UNCOMMITTED
class SqlQueryTest extends AnyFunSuite with should.Matchers {

  def pi2mi(pi:PathInfo) = new IMapInfo{
    override def getSchema: String = "dbo"
    override def pathInfo(): PathInfo = pi
  }

  test("array2Test") {
    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=test;", false)
    val db = mc.getDatabase("test")

    val col = db.getCollection("test.oneof", pi2mi( new PathInfo {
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
      override def isArray(paths: util.List[String]): Boolean = {
        (paths.size() == 1 && paths.get(0) == "a") || (
         paths.size() == 2 && paths.get(0) == "a" && paths.get(1) == "b" )
      }
      override def getType(paths: util.List[String]): PathInfo.Type = PathInfo.Type.Object
      override def getSchema: String = ""
    }))

    val res = col.find(Filters.and(
      Filters.eq("a.b.c", true)
    ))
    val it = res.iterator()
    while (it.hasNext){
      println(it.next())
    }
    it.close()

  }


  // select JSON_VALUE(data, '$.code') from [test.oneof] where JSON_VALUE(data, '$._revision.valid') = 'true'
  test("boolTest") {
    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=test;", false)
    val db = mc.getDatabase("test")

    val col = db.getCollection("test.oneof", pi2mi( new PathInfo {
      override def getType(paths: util.List[String], exception: Boolean): Type = ???
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = false
      override def getType(paths: util.List[String]): PathInfo.Type = PathInfo.Type.Object
      override def getSchema: String = ""
      override def localized(paths: util.List[String]): String = ???
      override def getModelPathInfo(paths: util.List[String]): PathInfo = ???
      override def isDiacriticRemoved(paths: util.List[String]): Boolean = ???
      override def isSubCollection(paths: util.List[String]): Boolean = ???
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def isReference(paths: util.List[String]): Boolean = ???
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def getEntityId: String = ???
    }))

    val res = col.find(Filters.and(
      Filters.eq("_revision.valid", true),
      Filters.eq("code", "ODT-20-000005")
    ))
    val it = res.iterator()
    while (it.hasNext){
      println(it.next())
    }
    it.close()

  }

  test("sqlQuery project sales") {
    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=test;", false)
    val db = mc.getDatabase("test")

    val col = db.getCollection("sales", pi2mi( new PathInfo {
      override def getType(paths: util.List[String], exception: Boolean): Type = ???
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = false
      override def getType(paths: util.List[String]): PathInfo.Type = PathInfo.Type.String
      override def getSchema: String = ""
      override def localized(paths: util.List[String]): String = ???
      override def getModelPathInfo(paths: util.List[String]): PathInfo = ???
      override def isDiacriticRemoved(paths: util.List[String]): Boolean = ???
      override def isSubCollection(paths: util.List[String]): Boolean = ???
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def isReference(paths: util.List[String]): Boolean = ???
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def getEntityId: String = ???
    }))

    val res = col.find(SqlQuery.sqlQuery(
      """
        |select {projection}
        |   from [sales]
        |   {where}
        |""".stripMargin),
      Filters.eq("phone", 916)).projection(Projections.include("first_name")).sort(Sorts.ascending("last_name")).limit(10)

    val it = res.iterator()
    while (it.hasNext){
      println(it.next()) // {contactType=PERSON, count=3}
    }

    it.close()

  }

  test("sqlQuery project") {
    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=test;", false)
    val db = mc.getDatabase("test")

    val col = db.getCollection("test.oneof", pi2mi( new PathInfo {
      override def getType(paths: util.List[String], exception: Boolean): Type = ???
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = paths.size() == 1 && "pokus" == paths.get(0)
      override def getType(paths: util.List[String]): PathInfo.Type = PathInfo.Type.String
      override def getSchema: String = ""
      override def localized(paths: util.List[String]): String = ???
      override def getModelPathInfo(paths: util.List[String]): PathInfo = ???
      override def isDiacriticRemoved(paths: util.List[String]): Boolean = ???
      override def isSubCollection(paths: util.List[String]): Boolean = ???
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def isReference(paths: util.List[String]): Boolean = ???
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def getEntityId: String = ???
    }))

    val res = col.find(SqlQuery.sqlQuery(
      """
        |select {projection}
        |   from [test.oneof]
        |   {where}
        |""".stripMargin),
        Filters.ne("pokus", true)
      ).projection(Projections.include("code")).sort(Sorts.ascending("code")).limit(10)

    val it = res.iterator()
    while (it.hasNext){
      println(it.next()) // {contactType=PERSON, count=3}
    }

    it.close()

  }

  test("sqlQuery") {
    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=test;", false)
    val db = mc.getDatabase("test")

    val col = db.getCollection("test.oneof", pi2mi( new PathInfo {
      override def getType(paths: util.List[String], exception: Boolean): Type = ???
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = false
      override def getType(paths: util.List[String]): PathInfo.Type = PathInfo.Type.String
      override def getSchema: String = ""
      override def localized(paths: util.List[String]): String = ???
      override def getModelPathInfo(paths: util.List[String]): PathInfo = ???
      override def isDiacriticRemoved(paths: util.List[String]): Boolean = ???
      override def isSubCollection(paths: util.List[String]): Boolean = ???
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def isReference(paths: util.List[String]): Boolean = ???
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def getEntityId: String = ???
    }))

    val res = col.find(SqlQuery.sqlQuery(
      """
        |select JSON_VALUE(data, '$.contact.contactType') as 'contactType', count(JSON_VALUE(data, '$.code')) as 'count'
        |   from [test.oneof]
        |   {where}
        |   group by JSON_VALUE(data, '$.contact.contactType')
        |""".stripMargin)
          .map("count", PathInfo.Type.Long),
      Filters.eq("_revision.valid", true))

    val it = res.iterator()
    while (it.hasNext){
      println(it.next()) // {contactType=PERSON, count=3}
    }

    it.close()

  }

  test("sqlQuery params") {
    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=test;", false)
    val db = mc.getDatabase("test")

    val col = db.getCollection("test.oneof", pi2mi( new PathInfo {
      override def getType(paths: util.List[String], exception: Boolean): Type = ???
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = false
      override def getType(paths: util.List[String]): PathInfo.Type = PathInfo.Type.String
      override def getSchema: String = ""
      override def localized(paths: util.List[String]): String = ???
      override def getModelPathInfo(paths: util.List[String]): PathInfo = ???
      override def isDiacriticRemoved(paths: util.List[String]): Boolean = ???
      override def isSubCollection(paths: util.List[String]): Boolean = ???
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def isReference(paths: util.List[String]): Boolean = ???
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def getEntityId: String = ???
    }))

    val res = col.find(SqlQuery.sqlQuery(
      """
        |select JSON_VALUE(data, '$.contact.contactType') as 'contactType', count(JSON_VALUE(data, '$.code')) as 'count'
        |   from [test.oneof]
        |   where JSON_VALUE(data, '$.contact.contactType') = {contactType}
        |   {and}
        |   group by JSON_VALUE(data, '$.contact.contactType')
        |""".stripMargin)
      .map("count", PathInfo.Type.Long)
      .param("contactType", "PERSON"),
      Filters.eq("_revision.valid", true))

    val it = res.iterator()
    while (it.hasNext){
      println(it.next()) // {contactType=PERSON, count=3}
    }

    it.close()

  }

  test("selectTest") {
    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=test;", false)
    val db = mc.getDatabase("test")

    val col = db.getCollection("test.oneof", pi2mi( new PathInfo {
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = {
        println(paths)
        false
      }
      override def getType(paths: util.List[String]): PathInfo.Type = PathInfo.Type.String
      override def getType(paths: util.List[String], exception: Boolean): Type = ???
      override def getSchema: String = ""
      override def localized(paths: util.List[String]): String = ???
      override def getModelPathInfo(paths: util.List[String]): PathInfo = ???
      override def isDiacriticRemoved(paths: util.List[String]): Boolean = ???
      override def isSubCollection(paths: util.List[String]): Boolean = ???
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def isReference(paths: util.List[String]): Boolean = ???
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def getEntityId: String = ???
    }))

    val res = col.find(Filters.eq("_revision.valid", true)).projection(
      Projections.include("contact.contactType", "displayName", "code", "contact.person.firstName", "contact.person.ssn")
    )

    val it = res.iterator()
    while (it.hasNext){
      println(it.next()) // {contactType=PERSON, count=3}
    }
    it.close()

  }

  test("prepareStatementTest") {
    import com.gratex.*

    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=test;", false)
    val db = mc.getDatabase("test")

    db.session{ (conn : java.sql.Connection) =>
      conn.prepareStatement("insert into [enum.enumSimple](id, data, version) values(?,?,?)")|{ (ps : java.sql.PreparedStatement) =>
        for(i <- 10 to 100000){
          ps.setString(1, UUID.randomUUID().toString)
          ps.setString(2, s"""{"name" : "Code $i", "code" : "c$i"}""")
          ps.setInt(3, 0)
          ps.addBatch()
        }
        ps.executeBatch()

      }
    }

  }

  /** CREATE TABLE sales (
    visit_id INT PRIMARY KEY IDENTITY (1, 1),
    first_name VARCHAR (50) NOT NULL,
    last_name VARCHAR (50) NOT NULL,
    visited_at DATETIME,
    phone VARCHAR(20)
); */
  test("custom table test") {

    import com.gratex.*

    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=test;", false)
    val db = mc.getDatabase("test")

    val col = db.getCollection("sales", pi2mi( new PathInfo {
      override def getType(paths: util.List[String], exception: Boolean): Type = ???
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = false

      override def getType(paths: util.List[String]): PathInfo.Type = {
        if (paths.size() == 1 && "visited_at" == paths.get(0)) PathInfo.Type.Datetime
        else if (paths.size() == 1 && "visit_id" == paths.get(0)) PathInfo.Type.Int
        else PathInfo.Type.String
      }

      override def getSchema: String = ""
      override def localized(paths: util.List[String]): String = ???
      override def getModelPathInfo(paths: util.List[String]): PathInfo = ???
      override def isDiacriticRemoved(paths: util.List[String]): Boolean = ???
      override def isSubCollection(paths: util.List[String]): Boolean = ???
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def isReference(paths: util.List[String]): Boolean = ???
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def getEntityId: String = ???
    }))

    col.find().iterator() | { c =>
      while (c.hasNext) {
        println(c.next())
      }
    }
  }

  test("custom table test cnd"){
    import com.gratex.*

    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=test;", false)
    val db = mc.getDatabase("test")

    val col = db.getCollection("sales", pi2mi( new PathInfo {
      override def getType(paths: util.List[String], exception: Boolean): Type = ???
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = false
      override def getType(paths: util.List[String]): PathInfo.Type ={
        if(paths.size() == 1 && "visited_at" == paths.get(0)) PathInfo.Type.Datetime
        else if(paths.size() == 1 && "visit_id" == paths.get(0)) PathInfo.Type.Int
        else PathInfo.Type.String
      }
      override def getSchema: String = ""
      override def localized(paths: util.List[String]): String = ???
      override def getModelPathInfo(paths: util.List[String]): PathInfo = ???
      override def isDiacriticRemoved(paths: util.List[String]): Boolean = ???
      override def isSubCollection(paths: util.List[String]): Boolean = ???
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def isReference(paths: util.List[String]): Boolean = ???
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def getEntityId: String = ???
    }))

    col.find(Filters.eq("first_name", "abc"))
       .projection(Projections.include("last_name"))
       .sort(Sorts.ascending("last_name"))
       .iterator()|{ c =>
      while (c.hasNext){
        println(c.next())
      }
    }

  }

  test("index table test cnd"){
    import com.gratex.*

    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=demo;", false)
    val db = mc.getDatabase("demo")

    val col = db.getCollection("batch.instance",pi2mi(  new PathInfo {
      override def getType(paths: util.List[String], exception: Boolean): Type = ???
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = false
      override def getType(paths: util.List[String]): PathInfo.Type ={
        if(paths.size() == 1 && "visited_at" == paths.get(0)) PathInfo.Type.Datetime
        else if(paths.size() == 1 && "visit_id" == paths.get(0)) PathInfo.Type.Int
        else PathInfo.Type.String
      }
      override def getSchema: String = ""
      override def localized(paths: util.List[String]): String = ???
      override def getModelPathInfo(paths: util.List[String]): PathInfo = ???
      override def isDiacriticRemoved(paths: util.List[String]): Boolean = ???
      override def isSubCollection(paths: util.List[String]): Boolean = ???
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def isReference(paths: util.List[String]): Boolean = ???
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def getEntityId: String = ???
    }))

    val i = col.listIndexes().iterator()
    while(i.hasNext){
      println(i.next())
    }

  }

  test("custom op"){
    import com.gratex.*

    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=test;", false)
    val db = mc.getDatabase("test")

    val col = db.getCollection("rei.contact",pi2mi(  new PathInfo {
      override def getType(paths: util.List[String], exception: Boolean): Type = ???
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = false
      override def getType(paths: util.List[String]): PathInfo.Type = PathInfo.Type.String
      override def getSchema: String = ""
      override def localized(paths: util.List[String]): String = ???
      override def getModelPathInfo(paths: util.List[String]): PathInfo = ???
      override def isDiacriticRemoved(paths: util.List[String]): Boolean = ???
      override def isSubCollection(paths: util.List[String]): Boolean = ???
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def isReference(paths: util.List[String]): Boolean = ???
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def getEntityId: String = ???
    }))

    // select  [id], [data] from [rei.contact]  where (  ( code in (select 'RIR-000016' union select 'RIR-000001' ) )  AND JSON_VALUE(data, '$.contactNumber') = ? )
    col.find(Filters.and(
        Filters.expr("code in (select 'RIR-000016' union select 'RIR-000001' )"),
        Filters.eq("contactNumber", "991025")
      )).hint(new BasicDBObject("contactNumber", 1)).forEach{ i =>
      println(i)
    }

    val params = new util.ArrayList[String](2)
    params.add("RIR-000016")
    params.add("RIR-000001")

    col.find(Filters.and(
      Filters.expr("code in (select ? union select ? )", params),
      Filters.eq("contactNumber", "991025")
    )).forEach{ i =>
      println(i)
    }

  }

}
