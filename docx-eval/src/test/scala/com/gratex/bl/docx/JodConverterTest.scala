package com.gratex.bl.docx

import org.apache.hc.client5.http.classic.methods.HttpGet
import org.apache.hc.client5.http.config.RequestConfig
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder

import java.io.{File, FileInputStream, FileOutputStream}
import org.junit.jupiter.api.Test

import java.util.concurrent.TimeUnit
import scala.util.control.NonFatal

class JodConverterTest{

  @Test
  def toPdf():Unit = {
    //System.setProperty("office.converter.type", "MSOFFICE-SERVER")
    System.setProperty("office.converter.type", "LIBRE-SERVER")

    System.setProperty("svccli.libre.docx2pdf.accept.string", "socket,host=127.0.0.1,port=8100")
    System.setProperty("svccli.libre.docx2pdf.connect.string", "socket,host=127.0.0.1,port=8100,tcpNoDelay=1")

    //System.setProperty("svccli.msoffice.docx2pdf.endpoint", "http://localhost:8080/docx2pdf")


    try {
      for (_ <- 0 until 1) {
        val f = new File("out2.pdf")
        //    f.deleteOnExit()
        //new JodConverter().convert("docx", new FileInputStream("
        // new JodConverter().convert("docx", this.getClass.getResourceAsStream("/CertSchedule.docx"), "pdf", new FileOutputStream(f))
        //new JodConverter().convert("xlsx", this.getClass.getResourceAsStream("/Book1.xlsx"), "pdf", new FileOutputStream(f))
        //    f.delete()
      }
    }catch{
      case NonFatal(exc) =>
        exc.printStackTrace()
        Thread.sleep(2 * 60 * 1000)
    }
  }

  @Test
  def toPdfCheck():Unit = {
    val requestBuilder = RequestConfig.custom()
    requestBuilder.setConnectTimeout(45, TimeUnit.SECONDS)
    requestBuilder.setConnectionRequestTimeout(45, TimeUnit.SECONDS)
    requestBuilder.setResponseTimeout(45, TimeUnit.SECONDS)

    val build = HttpClientBuilder.create()
    build.setDefaultRequestConfig(requestBuilder.build())

    val c = build.build()
    val g = new HttpGet("http://localhost:8081/docx2pdf")
    c.execute(g)
  }

}
