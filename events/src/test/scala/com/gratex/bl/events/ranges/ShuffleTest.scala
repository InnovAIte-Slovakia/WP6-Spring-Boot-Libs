package com.gratex.bl.events.ranges

import org.scalatest.funsuite.AnyFunSuite

import java.util
import scala.collection.mutable

class ShuffleTest extends AnyFunSuite{

  test("shuffleTest"){

    val data = (1 until 9).toList

    val al = new util.ArrayList[Int]()
    data.foreach(e => al.add(e))

    var sqrt = Math.sqrt(al.size()).toInt
    if (sqrt == 0) sqrt = 1

    val ints = new Array[mutable.ArrayBuffer[Int]](sqrt)
    for (i <- 0 until sqrt) ints(i) = new mutable.ArrayBuffer[Int](sqrt + 1)

    var i = 0
    al.forEach { e =>
      ints(i).addOne(e)
      i += 1
      if (i == sqrt) i = 0
    }

    val dt = new mutable.Stack[Int](al.size())
    for (j <- 0 until sqrt) dt.addAll(ints(j))

    println( dt )
  }

}
