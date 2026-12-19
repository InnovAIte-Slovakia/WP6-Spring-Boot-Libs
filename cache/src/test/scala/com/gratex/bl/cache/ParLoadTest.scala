package com.gratex.bl.cache

import com.gratex.bl.interfaces.cache.*
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

import java.util
import java.util.concurrent.atomic.AtomicLong
import java.util.function.Consumer
import scala.collection.mutable
import scala.util.Random

class ParLoadTest extends AnyFunSuite with should.Matchers {

  def run(con:Int)(fn: Int => Unit):Unit = {
    val t = mutable.ListBuffer[Thread]()
    for(i <- 1 to con){
      val th = new Thread(() => fn(i))
      t += th
      th.start()
    }
    for(x <- t) x.join()
  }

  test("complexCache"){

    val provPar = for(i <- 1 to 100) yield new EnumCachePartialProvider[util.Map[String, Any]] with AutoEnumCacheProvider[util.Map[String, Any]] {
      override def getName = "par"+i

      //     override def securityFilter(entity: util.Map[String, Any]) = true

      override def load(code: Object) = {
        val m = new util.HashMap[String, Any]()
        m.put("id", "par"+i)
        m.put("code", code)
        m.put("iCode", code.toString.toInt)
        m
      }

      override def load(codes: util.Set[Object]) = {
        import scala.jdk.CollectionConverters.*

        val m = new util.HashMap[Object, util.Map[String, Any]]()
        for(c <- codes.asScala) m.put(c, load(c))
        m
      }

      override def getTag(entity: util.Map[String, Any]) = entity.get("code").toString
    }

    val provFull = for(i <- 1 to 100) yield new EnumCacheFullProvider[util.Map[String, Any]] with AutoEnumCacheProvider[util.Map[String, Any]]{
      override def getName = "ful"+i
      override def uniqueId(t: util.Map[String, Any]) = t.get("code").toString
      //     override def securityFilter(entity: util.Map[String, Any]) = true

      override def load() = (block: Consumer[_ >: util.Map[String, Any]]) => {
        for (j <- 0 to 10000) {
          val m = new util.HashMap[String, Any]()
          m.put("id", "ful" + i)
          m.put("code", j.toString)
          m.put("iCode", j)

          block.accept(m)
        }
      }

      override def getTag(entity: util.Map[String, Any]) = entity.get("code").toString
    }

    EnumCacheMock(provPar ++ provFull:_*){ ec =>
      def par(i:Int) =  ec.`type`("par"+i).asInstanceOf[TypedEnumCache[util.Map[String, Any]]]
      def ful(i:Int) =  ec.`type`("ful"+i).asInstanceOf[TraversableTypedEnumCache[util.Map[String, Any]]]

      val ops = new AtomicLong()
      val start = System.currentTimeMillis()

      def tstPar(k:Int, n:Int, v: util.Map[String, Any]) : Unit = {
        ops.incrementAndGet()

        v.get("id") shouldEqual "par"+n
        v.get("code") shouldEqual k.toString
        v.get("iCode") shouldEqual k
      }

      def tstFul(k:Int, n:Int, v: util.Map[String, Any]) : Unit = {
        ops.incrementAndGet()

        v.get("id") shouldEqual "ful"+n
        v.get("code") shouldEqual k.toString
        v.get("iCode") shouldEqual k
      }

      run(16){ _ =>
        val rnd = new Random()
        val cache = par(1)
        for(_ <- 1 to 10000){
          val k = rnd.nextInt(1000)
          tstPar(k, 1, cache.get(k.toString))
        }
      }

      run(16){ _ =>
        val rnd = new Random()
        val cache = ful(1)
        for(_ <- 1 to 1000){
          for(_ <- 1 to 100) {
            val k = rnd.nextInt(10000)
            for(_ <- 1 to 3) tstFul(k, 1, cache.get(k.toString))
          }
          var j = 0
          cache.forEach{ i =>
            tstFul(i.get("iCode").asInstanceOf[Int], 1, i)
            j += 1
          }
          j shouldEqual 10001
        }
      }

      run(32){ cn =>
        val rnd = new Random()
        val f = ful(cn)

        for(_ <- 0 to 3) {
          var j = 0
          f.forEach { i =>
            tstFul(i.get("iCode").asInstanceOf[Int], cn, i)
            j += 1
          }
          j shouldEqual 10001

          val p = par(cn)
          for (_ <- 1 to 100) {
            val k = rnd.nextInt(100)
            for(_ <- 1 to 3) tstPar(k, cn, p.get(k.toString))
          }

          ec.release("ful" + cn)
          ec.release("par" + cn)
        }

      }

      ec.releaseAll(System.currentTimeMillis())

      run(16){ _ =>
        val rnd = new Random()
        val cn = 1+rnd.nextInt(10)
        val f = ful(cn)

        for(_ <- 1 to 100) {
          val k = rnd.nextInt(100)
          tstFul(k, cn, f.get(k.toString))
        }

        var j = 0
        f.forEach{ i =>
          tstFul(i.get("iCode").asInstanceOf[Int], cn, i)
          j += 1
        }
        j shouldEqual 10001

        val p = par(cn)
        for(_ <- 1 to 100) {
          val k = rnd.nextInt(100)
          tstPar(k, cn, p.get(k.toString))
        }

      }

      val d = System.currentTimeMillis() - start
      println(""+d + " -> "+ ops.get())

    }

  }

}
