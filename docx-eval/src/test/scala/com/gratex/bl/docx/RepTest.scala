package com.gratex.bl.docx

import java.io.{File, FileOutputStream, InputStream}
import java.util
import java.util.function

import groovy.json.JsonSlurper
import groovy.lang.Closure
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers._

class RepTest extends AnyFunSuite with should.Matchers {

  test("sx") {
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

    val m = (new JsonSlurper).parse(getClass.getResourceAsStream("/CasualtyPrimaryQuoteSheetv2.json")).asInstanceOf[java.util.Map[String, AnyRef]]

    val f = new File("some3.docx")
    new DocxEval(fn){
      override def resource[T](nm: String, fn: function.Function[InputStream, T]) = {
        fn.apply(this.getClass.getResourceAsStream("/"+nm))
      }
    }.call( this.getClass.getResourceAsStream("/CasualtyPrimaryQuoteSheetv2.docx"), m, new FileOutputStream(f) )

  }

  test("sx merge") {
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

    val m = (new JsonSlurper).parse(getClass.getResourceAsStream("/mumMerge/CertScheduleWordings.json")).asInstanceOf[java.util.Map[String, AnyRef]]

    val f = new File("some3.docx")
    new DocxEval(fn){
      override def resource[T](nm: String, fn: function.Function[InputStream, T]) = {
        fn.apply(this.getClass.getResourceAsStream("/mumMerge/"+nm))
      }
    }.call( this.getClass.getResourceAsStream("/mumMerge/CertScheduleWordings.docx"), m, new FileOutputStream(f) )
  }

  test("sx merge 2") {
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

    val m = (new JsonSlurper).parse(getClass.getResourceAsStream("/mumMerge/CertScheduleWordings.json")).asInstanceOf[java.util.Map[String, AnyRef]]

    val f = new File("some2.docx")
    new DocxEval(fn){
      override def resource[T](nm: String, fn: function.Function[InputStream, T]) = {
        fn.apply(this.getClass.getResourceAsStream("/mumMerge/"+nm))
      }
    }.call( this.getClass.getResourceAsStream("/mumMerge/PropertyWordings.docx"), m, new FileOutputStream(f) )
    //}.call( this.getClass.getResourceAsStream("/mumMerge/CertScheduleWordings.docx"), m, new FileOutputStream(f) )
  }

}
