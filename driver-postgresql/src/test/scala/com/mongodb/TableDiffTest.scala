package com.mongodb

import com.gratex.bl.sql.TableDataDiff
import com.mongodb.client.MongoClient
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

class TableDiffTest extends AnyFunSuite with should.Matchers {

  test("diffTest") {
    val mc = new MongoClient("jdbc:sqlserver://localhost;user=sa;password=Admin123;databaseName=test;", false)
    val db = mc.getDatabase("test")

    val td = new TableDataDiff("sales", "visit_id", db)

    println(td.diff().inserted())

  }

}
