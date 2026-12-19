package com.gratex.bl.xlsx

import groovy.json.JsonSlurper
import org.scalatest.funsuite.AnyFunSuite

import java.io.FileOutputStream

class Json extends AnyFunSuite{

  val json =
    """
      |{"menu": {
      |  "id": "file",
      |  "value": "File",
      |  "popup": {
      |    "menuitem": [
      |      {"value": "New", "onclick": {"":"", "":"CreateNewDoc()" } },
      |      {"value": "Open", "onclick": "OpenDoc()"},
      |      {"value": "Close", "onclick": "CloseDoc()"}
      |    ]
      |  },
      |  "id2": "file2"
      |}}
      |""".stripMargin

  test("menu"){
    val v = new JsonSlurper().parseText(json)
//    val out = new FileOutputStream("a.xlsx")
//    new XlsxJson().write(v, out)
//    out.close()
  }

}
