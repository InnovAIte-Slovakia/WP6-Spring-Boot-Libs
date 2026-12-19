package com.gratex.bl.utils.filters

import com.mongodb.BasicDBObject
import org.junit.jupiter.api.Test
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

import scala.jdk.CollectionConverters.*

class BsonToRqlTest extends should.Matchers {

  @Test
  def testTrue() = {
    val eq = new BasicDBObject("a", 1)
    new BsonPredicate().createRql(eq) shouldBe "eq(a,1)"
  }

  @Test
  def testAnd () = {
    val cond = new BasicDBObject("$and", List(
      new BasicDBObject("a", 1), new BasicDBObject("b", 2)
    ).asJava)

    new BsonPredicate().createRql(cond) shouldBe "eq(a,1)&eq(b,2)"
  }

}
