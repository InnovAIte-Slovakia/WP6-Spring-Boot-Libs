package com.gratex.bl.events.ranges

import com.gratex.bl.interfaces.ranges.{ListInterval, WeightRange, WeightedValue}
import org.scalatest.funsuite.AnyFunSuite

import scala.jdk.CollectionConverters.*
import scala.util.Random

class ListIntervalTest extends AnyFunSuite{

  test("weihtIntervalTest"){
    val r = (1 to 100).toList.map{ i =>
      new WeightedValue[Int](i, i)
    }

    val q = ListInterval.apply(r.asJava, 10, 90)
    q.forEach{ c =>
      println(c)
      c match {
        case w : WeightRange[Int] =>
          assert( w.weight() == (w.from() to w.to() ).sum )
      }
    }
  }

}
