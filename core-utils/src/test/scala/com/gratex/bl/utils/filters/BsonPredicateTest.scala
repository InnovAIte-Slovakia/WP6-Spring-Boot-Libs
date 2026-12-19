package com.gratex.bl.utils.filters

import com.gratex.bl.`object`.{MapExt, SetModelMode}
import com.gratex.bl.boot.utils.filter.BsonFilter
import com.gratex.bl.dsl.DslObject
import com.mongodb.BasicDBObject
import com.mongodb.client.model.Filters
import org.junit.jupiter.api.Test
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

import java.util
import scala.jdk.CollectionConverters.*

class BsonPredicateTest extends should.Matchers {

  def mapExt(m:java.util.Map[String, _]) : MapExt = {
    MapExt.create(null, m)
  }

  def bsonPredicate() = {
    new BsonPredicate(){
      override def create(bson: AnyRef) = {
        val node = BsonFilter.apply(bson.asInstanceOf[util.Map[String, AnyRef]])
        (t: Object) => { node.apply(t) != null }
      }
    }
  }

  @Test
  def testTrue () = {
    val eq = new BasicDBObject("a", 1)
    val data = mapExt( Map("a" -> 1).asJava )

     new BsonPredicate().create(eq).test(data) shouldBe true
  }

  @Test
  def testFalse() = {
    val eq = new BasicDBObject("a", 1)
    val data = mapExt( Map("a" -> 2).asJava )

    new BsonPredicate().create(eq).test(data) shouldBe false
  }

  @Test
  def testAnd() = {
    val cond = new BasicDBObject("$and", List(
        new BasicDBObject("a", 1), new BasicDBObject("b", 2)
      ).asJava)

    val data = mapExt(Map("a" -> 1, "b" -> 2).asJava)

    new BsonPredicate().create(cond).test(data) shouldBe true
  }

  @Test
  def testFilters1() = {
    val cond = Filters.or(Filters.eq("a", 1), Filters.eq("b", 2))

    val data = mapExt(Map("a" -> 1, "b" -> 2).asJava)

    new BsonPredicate().create(cond).test(data) shouldBe true
  }

  @Test
  def testFilters2() = {
    val cond = Filters.and(Filters.eq("a", 1), Filters.eq("b", 2))

    val data = mapExt(Map("a" -> 1, "b" -> 2).asJava)

    new BsonPredicate().create(cond).test(data) shouldBe true
  }

  @Test
  def testFilters3() = {
    val cond = Filters.and(Filters.eq("a", 1), Filters.eq("b", 3))

    val data = mapExt(Map("a" -> 1, "b" -> 2).asJava)

    new BsonPredicate().create(cond).test(data) shouldBe false
  }

  @Test
  def testFiltersArray() = {
    val cond = Filters.eq("a", "x")

    val data = mapExt(Map("a" -> List("y", "x", "z").asJava).asJava)

    new BsonPredicate().create(cond).test(data) shouldBe true
  }

  @Test
  def testFiltersArray2() = {
    val cond = Filters.eq("a", "x")

    val data = mapExt(Map("a" -> List("y", "z").asJava).asJava)

    new BsonPredicate().create(cond).test(data) shouldBe false
  }

  @Test
  def testElemMatch1() = {
    val cond = Filters.and(Filters.elemMatch("a", Filters.eq("b", 2)))

    val dataB = mapExt(Map("b" -> 2).asJava)
    val dataA = mapExt(Map("a" -> List(dataB).asJava).asJava)

    bsonPredicate().create(cond).test(dataA) shouldBe true
  }

  @Test
  def testElemMatch2() = {
    val cond = Filters.and(Filters.elemMatch("a", Filters.eq("b", 1)))

    val dataB = mapExt(Map("b" -> 2).asJava)
    val dataA = mapExt(Map("a" -> List(dataB).asJava).asJava)

    bsonPredicate().create(cond).test(dataA) shouldBe false
  }

  @Test
  def testExists() = {
    val cond1 = Filters.exists("a.b", true)
    val cond2 = Filters.exists("a.c", true)

    val cond3 = Filters.exists("a.b", false)
    val cond4 = Filters.exists("a.c", false)

    val dataB = mapExt(Map("b" -> 2).asJava)
    val dataA = mapExt(Map("a" -> dataB).asJava)

    bsonPredicate().create(cond1).test(dataA) shouldBe true
    bsonPredicate().create(cond2).test(dataA) shouldBe false

    bsonPredicate().create(cond3).test(dataA) shouldBe false
    bsonPredicate().create(cond4).test(dataA) shouldBe true
  }

  @Test
  def testExists2() = {
    val cond1 = Filters.exists("a.b", true)
    val cond2 = Filters.exists("a.c", true)

    val cond3 = Filters.exists("a.b", false)
    val cond4 = Filters.exists("a.c", false)

    val dataC = mapExt(Map("x" -> 1).asJava)
    val dataB = mapExt(Map("b" -> dataC).asJava)
    val dataA = mapExt(Map("a" -> dataB).asJava)

    bsonPredicate().create(cond1).test(dataA) shouldBe true
    bsonPredicate().create(cond2).test(dataA) shouldBe false

    bsonPredicate().create(cond3).test(dataA) shouldBe false
    bsonPredicate().create(cond4).test(dataA) shouldBe true
  }

  @Test
  def dbpolicypolicyfindOne() = {
    val sub = new BasicDBObject()

    val subIn = new BasicDBObject()
    val al = new util.ArrayList[Object]()
    al.add("MOTOR")
    al.add("zzpc")
    subIn.put("$in", al)
    subIn.put("$ne", "FLEET")

    sub.put("product.productClassCode", subIn)
    sub.put("isFrame", new BasicDBObject("$ne", java.lang.Boolean.TRUE))
    sub.put("framePolicyContractNumber", new BasicDBObject("$exists", java.lang.Boolean.FALSE))

    val cond = Filters.or(
        Filters.eq("maintainers.contactCode", "CRM-00000000"),
        Filters.eq("_revision.created.user", "USRE-113E300406"),
        sub,
        Filters.eq("_revision.created.user", "USRE-113E300406")
      ).asInstanceOf[BasicDBObject]

    cond.put("_revision.valid", java.lang.Boolean.TRUE)
    cond.put("quoteNumber", "5400112883")

    val pred = bsonPredicate().create(cond)

    val created = new util.HashMap[String,Object]()
    created.put("user", "USRE-113E300406")

    val revision = new util.HashMap[String,Object]()
    //revision.put("created", created)
    revision.put("valid", java.lang.Boolean.TRUE)

    val product = new util.HashMap[String,Object]()
    product.put("productClassCode", "zzpc")

    val policy1 = mapExt(new util.HashMap[String,Object]())
    policy1.put("quoteNumber", "5400112883")
    policy1.put("_revision", revision)
    policy1.put("product", product)
    //policy.put("isFrame", java.lang.Boolean.FALSE)
    //policy.put("framePolicyContractNumber", java.lang.Boolean.FALSE)

//    println(JsonOutput.prettyPrint(JsonOutput.toJson(cond)))
//    println(JsonOutput.prettyPrint(JsonOutput.toJson(policy1)))

    pred.test(policy1) shouldBe true

  }

}
