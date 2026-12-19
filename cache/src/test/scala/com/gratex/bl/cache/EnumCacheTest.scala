package com.gratex.bl.cache

import com.gratex.bl.interfaces.cache.*
import org.junit.jupiter.api.Test
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

import java.security.MessageDigest
import java.util
import java.util.Base64
import java.util.function.Consumer
import scala.collection.mutable

class EnumCacheTest extends should.Matchers {
  import scala.jdk.CollectionConverters.*

  val c1 = new util.HashMap[String,String](Map("code" -> "c1", "some" -> "x").asJava)
  val c2 = new util.HashMap[String,String](Map("code" -> "c2", "some" -> "y").asJava)

  @Test
  def loadingSimple() = {
    var cnt = 0

    val prov = new EnumCachePartialProvider[util.Map[String, String]] with AutoEnumCacheProvider[util.Map[String, String]]{
      override def getName = "loadingSimple"
    //  override def securityFilter(entity: util.Map[String, String]) = true

      override def load(code:Object) = {
        cnt += 1
        code match {
          case "c1" => c1
          case "c2" => c2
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

    EnumCacheMock(prov){ ec =>
      val ecProv = ec.`type`("loadingSimple").asInstanceOf[TypedEnumCache[util.Map[String, String]]]

      for(_ <- 0 to 1) {
        ecProv.get("c1") shouldEqual c1
        ecProv.get("c2") shouldEqual c2

        ecProv.getWithTag("c1") shouldEqual new TaggedEntity(c1, "c1")
        ecProv.getWithTag("c2") shouldEqual new TaggedEntity(c2, "c2")
      }

      val m = ecProv.get(Set("c1", "c2").asJava.asInstanceOf[java.util.Set[Object]])
      m.get("c1") shouldEqual c1
      m.get("c2") shouldEqual c2

      cnt shouldEqual 2
    }

    EnumCacheMock(prov){ ec =>
      val ecProv = ec.`type`("loadingSimple").asInstanceOf[TypedEnumCache[util.Map[String, String]]]

      val m = ecProv.get(Set("c1", "c2").asJava.asInstanceOf[java.util.Set[Object]])
      m.get("c1") shouldEqual c1
      m.get("c2") shouldEqual c2

      cnt shouldEqual 5
    }

  }

  @Test
  def traverseSimple() = {
    var cnt = 0

    val prov = new EnumCacheFullProvider[util.Map[String, String]] with AutoEnumCacheProvider[util.Map[String, String]]{
      override def getName = "traverseSimple"
      override def uniqueId(t: util.Map[String, String]) = t.get("code")
    //  override def securityFilter(entity: util.Map[String, String]) = true

      override def load() = (block: Consumer[_ >: util.Map[String, String]]) => {
        cnt += 1
        block.accept(c1)
        block.accept(c2)
      }

      override def getTag(entity: util.Map[String, String]) = "+"+entity.get("code")
    }

    EnumCacheMock(prov){ ec =>
      val ecProv = ec.`type`("traverseSimple").asInstanceOf[TraversableTypedEnumCache[util.Map[String, String]]]

      for(_ <- 0 to 1) {
        ecProv.get("c1") shouldEqual c1
        ecProv.get("c2") shouldEqual c2
      }

      val ret = mutable.Set[Any]()
      ecProv.forEach{ (i) => ret +=i }

      val m = ecProv.get(Set("c1", "c2").asJava.asInstanceOf[java.util.Set[Object]])
      m.get("c1") shouldEqual c1
      m.get("c2") shouldEqual c2

      ret shouldEqual Set(c1, c2)

      cnt shouldEqual 1

      val md = MessageDigest.getInstance("SHA-512")
      for (t <- Array("+c1", "+c2")) md.update(t.getBytes("UTF-8"))
      val tag = Base64.getEncoder.encodeToString(md.digest)

      ecProv.tag() shouldEqual tag
    }

  }

/*
  test("memorySimple"){
    var cnt = 0

    val prov = new EnumCacheMemoryProvider[util.Map[String, String]] with AutoEnumCacheProvider[util.Map[String, String]]{
      override def getName = "traverseSimple"
      override def entityId(t: util.Map[String, String]) = t.get("code")
   //   override def securityFilter(entity: util.Map[String, String]) = true

      override def loadAfterRelease(): Boolean = false

      override def load() = (block: Consumer[_ >: util.Map[String, String]]) => {
        cnt += 1
        block.accept(c1)
        block.accept(c2)
      }

      override def getTag(entity: util.Map[String, String]) = "+"+entity.get("code")
    }

    EnumCacheMock(prov){ ec =>
      val ecProv = ec.`type`("traverseSimple").asInstanceOf[TraversableTypedEnumCache[util.Map[String, String]]]

      for(_ <- 0 to 1) {
        ecProv.get("c1") shouldEqual c1
        ecProv.get("c2") shouldEqual c2
      }

      val ret = mutable.Set[Any]()
      ecProv.forEach{ (i) => ret +=i }

      val m = ecProv.get(Set("c1", "c2").asJava)
      m.get("c1") shouldEqual c1
      m.get("c2") shouldEqual c2

      ret shouldEqual Set(c1, c2)

      cnt shouldEqual 1

      val md = MessageDigest.getInstance("SHA-512")
      for (t <- Array("+c1", "+c2")) md.update(t.getBytes("UTF-8"))
      val tag = Base64.getEncoder.encodeToString(md.digest)

      ecProv.tag() shouldEqual tag
    }

  }
*/

}
