package com.mongodb

import com.gratex.*
import com.mongodb.client.MongoClient
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

class MongoClientTest extends AnyFunSuite with should.Matchers {

  test("connect"){
    val mc = new MongoClient(null,true)
    mc.getDatabase("test").createCollection("col1")
  }

}
