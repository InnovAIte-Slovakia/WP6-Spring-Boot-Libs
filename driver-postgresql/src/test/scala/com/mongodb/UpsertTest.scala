package com.mongodb

import com.gratex.bl.database.PathInfo.Type
import com.gratex.bl.database.{IMapInfo, PathInfo}
import com.mongodb.client.MongoClient
import com.mongodb.client.model.{Filters, FindOneAndUpdateOptions, ReturnDocument, Updates}
import groovy.lang
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

import java.sql.Connection
import java.util
import java.util.Collections

class UpsertTest extends AnyFunSuite with should.Matchers {

  def pi2mi(pi:PathInfo) = new IMapInfo{
    override def getSchema: String = "dbo"
    override def pathInfo(): PathInfo = pi
  }

  test("upsert"){
    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=test;", false)
    val db = mc.getDatabase("test")

    val tx1 = db.beginTransaction(Connection.TRANSACTION_READ_COMMITTED)
    val tx2 = db.beginTransaction(Connection.TRANSACTION_READ_COMMITTED)

    val col = db.getCollection("upserttest", pi2mi(new PathInfo{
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
      override def isArray(paths: util.List[String]): Boolean = false
      override def getType(paths: util.List[String]): Type = PathInfo.Type.String
      override def getSchema: String = ""
    }))

    val ret = col.findOneAndUpdate( Filters.eq("_id", "abc"),
                                    Updates.inc("seq", 10),
              new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER) )

    tx2.commit()
    tx2.close()

    println(ret)

    tx1.commit()
    tx1.close()



  }
  test("upsert1"){
    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=test;", false)

    val col = mc.getDatabase("test").getCollection("upserttest",pi2mi( new PathInfo{
      override def localized(paths: util.List[String]): String = ???
      override def getType(paths: util.List[String], exception: Boolean): Type = ???
      override def getModelPathInfo(paths: util.List[String]): PathInfo = ???
      override def isDiacriticRemoved(paths: util.List[String]): Boolean = ???
      override def isSubCollection(paths: util.List[String]): Boolean = ???
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def isReference(paths: util.List[String]): Boolean = ???
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = ???
      override def getEntityId: String = ???
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = false
      override def getType(paths: util.List[String]): Type = PathInfo.Type.String
      override def getSchema: String = ""
    }))

    val ret = col.findOneAndUpdate( Filters.eq("some", "abc"),
                                    Updates.inc("seq", 10),
              new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER) )

    println(ret)

  }

}
