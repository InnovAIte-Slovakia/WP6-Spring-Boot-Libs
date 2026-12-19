package com.gratex.bl.xlsx

import groovy.json.JsonSlurper
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should

import java.io.{File, FileInputStream, FileOutputStream}

class XlsxTemplateTest extends AnyFunSuite with should.Matchers {

  test("test") {

    val data = new JsonSlurper().parse(new File("stream-xlsx/src/test/resources/rcv.json"))
//    val template = XlsxTemplate(new FileInputStream("RI_slip_PD.xlsx"), null)
//    template.sheet(0).process(data.asInstanceOf[java.util.Map[String, Object]])
//    template.accept(new FileOutputStream("a.xlsx"))

  }

}
