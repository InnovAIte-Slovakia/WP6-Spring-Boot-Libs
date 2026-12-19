package com.gratex.bl.docx

import java.io.{File, FileOutputStream}
import java.util

import org.docx4j.jaxb.Context
import org.jsoup.Jsoup

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers._

import scala.io.Source

class HtmlTest extends AnyFunSuite with should.Matchers {

  test("htmlTest"){
    val in = Source.fromInputStream(classOf[HtmlTest].getResourceAsStream("/test.html"), "UTF-8").mkString
    val p = Context.getWmlObjectFactory.createP()
    new HtmlPText(p, Jsoup.parse(in).body(), null).apply()
  }

  test("htmlTest2"){
    val in = Source.fromInputStream(classOf[HtmlTest].getResourceAsStream("/test2.html"), "UTF-8").mkString
    val p = Context.getWmlObjectFactory.createP()
    new HtmlPText(p, Jsoup.parse(in).body(), null).apply()
  }

  test("sx"){

    val html = Source.fromInputStream(classOf[HtmlTest].getResourceAsStream("/test2.html"), "UTF-8").mkString

    val m = new util.HashMap[String, Object]
    m.put("test", html)

    val f = new File("some.docx")
    //f.deleteOnExit()
    new DocxEval().call( this.getClass.getResourceAsStream("/sx.docx"), m, new FileOutputStream(f) )
    //f.delete()
  }

  test("PiCheshamEndorsementDocument"){

    val html = Source.fromInputStream(classOf[HtmlTest].getResourceAsStream("/test3.html"), "UTF-8").mkString

    val m = new util.HashMap[String, Object]
    m.put("pokus", "abc")
    m.put("policy", null)
    m.put("html", html)

    val f = new File("some.docx")
    //f.deleteOnExit()
    new DocxEval().call( this.getClass.getResourceAsStream("/PiCheshamEndorsementDocument.docx"), m, new FileOutputStream(f) )
    //f.delete()
  }

  test("sx pre"){

    val html = "abc\ndef"

    val m = new util.HashMap[String, Object]
    m.put("test", html)

    val f = new File("some.docx")
    //f.deleteOnExit()
    new DocxEval().call( this.getClass.getResourceAsStream("/pre.docx"), m, new FileOutputStream(f) )
    //f.delete()
  }

}
