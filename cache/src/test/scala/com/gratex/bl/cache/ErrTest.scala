package com.gratex.bl.cache

import com.gratex.bl.interfaces.cache.{AutoEnumCacheProvider, EnumCachePartialProvider, TypedEnumCache}
import org.junit.jupiter.api.Test
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

import java.util
import scala.util.control.NonFatal

class ErrTest extends should.Matchers {
  import scala.jdk.CollectionConverters.*

  val c1 = new util.HashMap[String,String](Map("code" -> "c1", "some" -> "x").asJava)

  @Test
  def err() = {
    var cnt = 0

    val prov = new EnumCachePartialProvider[util.Map[String, String]] with AutoEnumCacheProvider[util.Map[String, String]]{
      override def getName = "loadingSimple"
  //    override def securityFilter(entity: util.Map[String, String]) = true

      override def load(code:Object) = {
        cnt += 1
        if(cnt == 1) throw new RuntimeException
        code match {
          case "c1" => c1
        }
      }

      override def load(codes: util.Set[Object]) = {
        cnt += 1
        val m = new util.HashMap[Object, util.Map[String, String]]()
        for(c <- codes.asScala) m.put(c, load(c))
        m
      }

      override def getTag(entity: util.Map[String, String]) = entity.get("code")
    }

    EnumCacheMock(prov) { ec =>
      val ecProv = ec.`type`("loadingSimple").asInstanceOf[TypedEnumCache[util.Map[String, String]]]
      try {
        ecProv.get("c1")
      }catch {
        case NonFatal(exc) => exc.printStackTrace()
      }

      ecProv.get("c1") shouldEqual c1
      ecProv.get("c1") shouldEqual c1

      cnt shouldEqual 2

    }
  }

}
