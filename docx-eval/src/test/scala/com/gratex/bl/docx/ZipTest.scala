package com.gratex.bl.docx

import java.io.{FileOutputStream, InputStream}
import java.util
import java.util.function

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers._

class ZipTest extends AnyFunSuite with should.Matchers {

  test("zt") {
    val ev = new DocxEval(){
      override def resource[T](nm: String, fn: function.Function[InputStream, T]): T = {
        val s = classOf[ZipTest].getResourceAsStream(nm)
        val r = fn.apply(s)
        s.close()
        r
      }
    }

    val s = classOf[ZipTest].getResourceAsStream("/zip/doc02a.docx")
    val fout = new FileOutputStream("out.docx")
    val m = new util.HashMap[String, Any]()
    val r = new util.HashMap[String, String]()
    m.put("docx:replace", r)
    r.put("/word/media/image2.png", "/zip/icon_cizinci.png")

    ev.call(s, m, fout)

    fout.close()
  }

}
