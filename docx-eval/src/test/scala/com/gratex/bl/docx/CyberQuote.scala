package com.gratex.bl.docx

import java.io.{File, FileOutputStream, InputStream}
import java.util
import java.util.function

import groovy.json.JsonSlurper
import groovy.lang.Closure

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers._

class CyberQuote extends AnyFunSuite with should.Matchers {

  test("CyberQuote"){
    val m = (new JsonSlurper).parse(getClass.getResourceAsStream("/CyberQuote.json")).asInstanceOf[java.util.Map[String, AnyRef]]

    val f = new File("some.docx")
    f.deleteOnExit()
    new DocxEval(){
      override def resource[T](nm: String, fn: function.Function[InputStream, T]) = {
        fn.apply(this.getClass.getResourceAsStream("/"+nm))
      }
    }.call( this.getClass.getResourceAsStream("/CyberQuote.docx"), m, new FileOutputStream(f) )
    f.delete()

  }

  test("CertSchedule"){
    val m = (new JsonSlurper).parse(getClass.getResourceAsStream("/CertSchedule.json")).asInstanceOf[java.util.Map[String, AnyRef]]

    val fn = new util.HashMap[String, Object]()
    fn.put("date", new Closure[Object](null) {
      def doCall(a:String) = a
      def doCall(a:String, b:String) = a
    })
    fn.put("currency", new Closure[Object](null) {
      def doCall(a:String) = a
      def doCall(a:String, b:String) = a
    })
    fn.put("percentage", new Closure[Object](null) {
      def doCall(a:String) = a
      def doCall(a:String, b:String) = a
    })

    val f = new File("/some.docx")
    //f.deleteOnExit()
    new DocxEval(fn){
      override def resource[T](nm: String, fn: function.Function[InputStream, T]) = {
        fn.apply(this.getClass.getResourceAsStream("/"+nm))
      }
    }.call( this.getClass.getResourceAsStream("/CertSchedule.docx"), m, new FileOutputStream(f) )
    //f.delete()

  }

}
