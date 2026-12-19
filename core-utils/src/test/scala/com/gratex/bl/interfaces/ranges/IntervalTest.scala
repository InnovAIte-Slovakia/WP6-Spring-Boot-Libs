package com.gratex.bl.interfaces.ranges

import org.junit.jupiter.api.Test
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

import java.util
import scala.jdk.CollectionConverters.*

class IntervalTest extends should.Matchers {
/*
  test("listInterval"){
    val i = Intervals.create((1 to 10).map(Integer.valueOf).asJava)
    i.size() shouldBe 10
    i.iterator().asScala.map(_.intValue()).sum shouldBe 55

    val sp = i.split(2).asScala.toList
    sp.size shouldBe 2
    sp(0).iterator().asScala.map(_.intValue()).sum shouldBe 25
    sp(1).iterator().asScala.map(_.intValue()).sum shouldBe 30
  }

  test("rangeInterval"){
    val i = Intervals.create((1 to 100).map(Integer.valueOf).asJava, 10)
    i.size() shouldBe 10

    i.iterator().asScala.toList.head shouldBe new Range[Integer](1, 10)
  }


  test("distinct 1"){
    val l = new util.ArrayList[String]()
    l.add("a"); l.add("a"); l.add("b"); l.add("c"); l.add("c"); l.add("d"); l.add("e"); l.add("e")

    val i = Intervals.map(l, true, { (i:String) => i } ).iterator()
    i.hasNext shouldBe true
    i.hasNext shouldBe true
    i.next() shouldBe "a"
    i.hasNext shouldBe true
    i.next() shouldBe "b"
    i.hasNext shouldBe true
    i.hasNext shouldBe true
    i.next() shouldBe "c"
    i.hasNext shouldBe true
    i.next() shouldBe "d"
    i.hasNext shouldBe true
    i.next() shouldBe "e"
    i.hasNext shouldBe false
    i.hasNext shouldBe false
  }

  test("distinct 2"){
    val l = new util.ArrayList[String]()
    //l.add("a"); l.add("a"); l.add("b"); l.add("c"); l.add("c"); l.add("d"); l.add("e"); l.add("e")

    val i = Intervals.map(l, true, { (i:String) => i } ).iterator()
    i.hasNext shouldBe false
  }

  test("distinct 3"){
    val l = new util.ArrayList[String]()
    l.add("a") //; l.add("a"); l.add("b"); l.add("c"); l.add("c"); l.add("d"); l.add("e"); l.add("e")

    val i = Intervals.map(l, true, {(i:String) => i} ).iterator()
    i.hasNext shouldBe true
    i.next() shouldBe "a"
    i.hasNext shouldBe false
  }

  test("distinct 4"){
    val l = new util.ArrayList[String]()
    l.add("a"); l.add("a") //; l.add("a"); l.add("b"); l.add("c"); l.add("c"); l.add("d"); l.add("e"); l.add("e")

    val i = Intervals.map(l, true, {(i:String) => i} ).iterator()
    i.hasNext shouldBe true
    i.next() shouldBe "a"
    i.hasNext shouldBe false
  }

  test("distinct 5"){
    val l = new util.ArrayList[String]()
    l.add("a"); l.add("a"); l.add("a"); l.add("b") //; l.add("a"); l.add("b"); l.add("c"); l.add("c"); l.add("d"); l.add("e"); l.add("e")

    val i = Intervals.map(l, true, { (i:String) => i } ).iterator()
    i.hasNext shouldBe true
    i.next() shouldBe "a"
    i.hasNext shouldBe true
    i.hasNext shouldBe true
    i.next() shouldBe "b"
    i.hasNext shouldBe false
  }

  test("distinct 6"){
    val l = new util.ArrayList[String]()
    l.add("a"); l.add("b"); l.add("b") //; l.add("a"); l.add("b"); l.add("c"); l.add("c"); l.add("d"); l.add("e"); l.add("e")

    val i = Intervals.map(l, true, { (i:String) => i } ).iterator()
    i.hasNext shouldBe true
    i.hasNext shouldBe true
    i.next() shouldBe "a"
    i.hasNext shouldBe true
    i.next() shouldBe "b"
    i.hasNext shouldBe false
    i.hasNext shouldBe false
  }

  test("distinct 7"){
    val l = new util.ArrayList[String]()
    l.add("a"); l.add("a"); l.add("a"); l.add("b"); l.add("b") //; l.add("a"); l.add("b"); l.add("c"); l.add("c"); l.add("d"); l.add("e"); l.add("e")

    val i = Intervals.map(l, true, { (i:String) => i } ).iterator()
    i.hasNext shouldBe true
    i.hasNext shouldBe true
    i.next() shouldBe "a"
    i.hasNext shouldBe true
    i.next() shouldBe "b"
    i.hasNext shouldBe false
  }
*/

  @Test
  def distinct8() = {
    val l = new util.ArrayList[(String, Integer)]()
    l.add( ( "z-20", Integer.valueOf(25) ) )

    l.add( ( "a-5", Integer.valueOf(5) ) )
    l.add( ( "b-5", Integer.valueOf(5) ) )
    l.add( ( "c-10", Integer.valueOf(5) ) )

    l.add( ( "d-5", Integer.valueOf(10) ) )
    l.add( ( "e-15", Integer.valueOf(5) ) )

    l.add( ( "f-25", Integer.valueOf(25) ) )

    l.add( ( "g-10", Integer.valueOf(10) ) )
    l.add( ( "h-10", Integer.valueOf(10) ) )

    l.add( ( "i-25", Integer.valueOf(25) ) )
    l.add( ( "j-5", Integer.valueOf(5) ) )

    val i = Intervals.map(l, true, { (i: (String, Integer)) => i._1 }, { (i: (String, Integer)) => i._2 })
    val ci = Intervals.create(i, 10, 20).iterator()
    while (ci.hasNext) println(ci.next())
  }

}
