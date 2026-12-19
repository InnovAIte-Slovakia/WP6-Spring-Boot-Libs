package com.gratex.bl.interfaces.ranges

import com.gratex.bl.interfaces.ranges.WeightedValue

import java.{io, lang, util}
import java.util.Collections
import scala.jdk.CollectionConverters.*

object ListInterval{

  def apply[T](data:lang.Iterable[_ <: T]):Interval[T] = {
    val l = new util.ArrayList[T]()
    for(i <- data.asScala) l.add(i)
    new ListInterval(l, 1, -1)
  }

  def apply[T](data:lang.Iterable[WeightedValue[T]], size:Int, maxWeight:Int):Interval[Range[T]] = {
    require(size > 0, "range size must be > 0")

    val l = new util.ArrayList[Range[T]]()

    var weight = 0
    var cnt = 0

    var start: Option[T] = None
    var end: Option[T] = None

    val it = data.iterator()
    try {
      while (it.hasNext) {
        val i = it.next()

        weight += i.getWeight

        if(weight > maxWeight){
          if (cnt > 0) l.add(new WeightRange(start.get, end.get, weight - i.getWeight))

          weight = i.getWeight
          cnt = 0
        }

        if (cnt == 0) start = Some(i.getValue)
        end = Some(i.getValue)

        cnt += 1
        if (cnt == size) {
          l.add(new WeightRange(start.get, end.get, weight))
          weight = 0
          cnt = 0
        }

      }
    } finally {
      it match {
        case closeable: AutoCloseable => closeable.close()
        case _ =>
      }
    }

    if (cnt > 0) l.add(new WeightRange(start.get, end.get, weight))

    new ListInterval(l, size, maxWeight)
  }

  def apply[T](data:lang.Iterable[_ <: T], size:Int):Interval[Range[T]] = {
    require(size > 0, "range size must be > 0")

    val l = new util.ArrayList[Range[T]]()

    var cnt = 0
    var start:Option[T] = None
    var end:Option[T] = None

    val it = data.iterator()
    try {
      while (it.hasNext) {
        val i = it.next()

        if (cnt == 0) start = Some(i)
        end = Some(i)

        cnt += 1
        if (cnt == size) {
          l.add(new Range(start.get, end.get))
          cnt = 0
        }
      }
    }finally {
      it match {
        case closeable: AutoCloseable => closeable.close()
        case _ =>
      }
    }

    if(cnt > 0) l.add(new Range(start.get, end.get))

    new ListInterval(l, size, -1)
  }

}

class ListInterval[T](val data: util.ArrayList[T], val ps:Int, val weight:Int) extends Interval[T] with Serializable {

  override def iterator() = Collections.unmodifiableList(data).iterator()

  override def pageSize():Int = ps

  override def maxWeight(): Int = weight

  override def size() = data.size()

  override def split(count: Int) = {
    val dt = for(_ <- 0 until count.min(size())) yield new util.ArrayList[T]()
    var i = 0

    val it = data.iterator()
    try {
      while (it.hasNext) {
        val e = it.next()

        dt(i).add(e)
        i += 1
        if (i == dt.size) i = 0
      }
    }finally {
      it match {
        case closeable: AutoCloseable => closeable.close()
        case _ =>
      }
    }
    dt.map(new ListInterval(_, ps, weight).asInstanceOf[Interval[T]]).asJava
  }

  override def toString = s"Interval($data)"

  override def hashCode() = data.hashCode()

  override def equals(other: Any) = other match {
    case that: ListInterval[_] => data == that.data
    case _ => false
  }

}
