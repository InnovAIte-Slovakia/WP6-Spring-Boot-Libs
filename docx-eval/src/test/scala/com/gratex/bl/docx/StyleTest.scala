package com.gratex.bl.docx

import java.io.{File, FileOutputStream, InputStream}
import java.util.function

import groovy.json.JsonSlurper
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers._

class StyleTest extends AnyFunSuite with should.Matchers {

  test("st") {
    val m = (new JsonSlurper).parse(getClass.getResourceAsStream("/mumMerge/style.json")).asInstanceOf[java.util.Map[String, AnyRef]]

    val f = new File("d:\\LOG\\some3.docx")
    new DocxEval(){
      override def resource[T](nm: String, fn: function.Function[InputStream, T]) = {
        fn.apply(this.getClass.getResourceAsStream("/mumMerge/"+nm))
      }
    }.call( this.getClass.getResourceAsStream("/mumMerge/CertScheduleWordings.docx"), m, new FileOutputStream(f) )
  }

}
