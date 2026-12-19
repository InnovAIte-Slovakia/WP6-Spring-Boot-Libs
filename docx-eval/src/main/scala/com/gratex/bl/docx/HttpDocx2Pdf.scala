package com.gratex.bl.docx

import com.gratex.bl.log.MdcLog
import com.gratex.bl.observability.ObservabilityUtils
import org.apache.hc.client5.http.classic.methods.{HttpGet, HttpPost}
import org.apache.hc.client5.http.config.RequestConfig
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder
import org.apache.hc.core5.http.ContentType
import org.apache.hc.core5.http.io.entity.InputStreamEntity
import org.slf4j.event.Level

import java.io.{File, FileOutputStream, InputStream, OutputStream}
import java.nio.file.Files
import java.util.concurrent.TimeUnit
//import com.gratex.opentracing.TracerX

import scala.util.Random

object HttpDocx2Pdf {

  def client() = {
    val requestBuilder = RequestConfig.custom()
    requestBuilder.setConnectTimeout(45, TimeUnit.SECONDS)
    requestBuilder.setConnectionRequestTimeout(45, TimeUnit.SECONDS)
    requestBuilder.setResponseTimeout(45, TimeUnit.SECONDS)

    val build = HttpClientBuilder.create()
    build.setDefaultRequestConfig(requestBuilder.build())

    build.build()
  }

  def restart(server:String, port:String):Unit={
    client()| { cl =>
      val r = new HttpGet(server.replaceFirst("\\:[0-9]+", ":"+port))
      cl.execute(r).close()
    }
  }

  def restart(server:String, user:String, pass:String):Unit={
    val dir = Files.createTempDirectory("rdesktop2").toFile

    classOf[Docx2Pdf].getResourceAsStream("/rdesktop2")|{ is =>
      new FileOutputStream(new File(dir, "rdesktop2"))|{ out =>
        val buff = new Array[Byte](1024)
        var r = is.read(buff)
        while (r != -1){
          out.write(buff, 0, r)
          r = is.read(buff)
        }
      }
    }

    Runtime.getRuntime.exec("chmod +x "+new File(dir, "rdesktop2").getAbsolutePath).waitFor()

    val s = "\\/\\/.+\\:".r.findAllIn(server).mkString
    val ss = s.substring(2, s.length - 1)

    val cmd = new File(dir, "rdesktop2").getAbsolutePath+" -u "+user+" -p "+pass+" "+ss

    val pr = Runtime.getRuntime.exec(cmd)
     new Thread(){
      override def run():Unit={
        //Metrics.span("sleep").addEvent(""+60000)
        Thread.sleep(60000)
        pr.destroy()
      }
    }.start()

    pr.getInputStream|{ in =>
      var r = in.read()
      while(r != -1){
        r = in.read()
      }
    }

  }

  def apply(server:String, format:String, in: InputStream, len:Int, out: OutputStream, jc:JodConverter):Unit={
    client()|{ cl =>
      val req = if(server.contains(",")){
        val srvLists = server.split("\\,").filter(_.nonEmpty)
        val s = Random.shuffle(srvLists.toList)
        new HttpPost(s.head)
      }else new HttpPost(server)

      req.addHeader("tid", ""+MdcLog.clientCallId()+" "+MdcLog.serverCallId()+" "+MdcLog.correlationId()+" "+MdcLog.transactionId())
      req.addHeader("format", format)
      req.setEntity(new InputStreamEntity(in, len, ContentType.DEFAULT_BINARY))

      cl.execute(req)|{ res =>
        JodConverter.logger.info("converted docx "+res.getCode)

        if(200 != res.getCode) throw new RuntimeException("conversion failed "+res.getCode)

        res.getEntity.getContent| { in =>
          val b = new Array[Byte](1024)
          var r = in.read(b)

          while (r != -1) {
            out.write(b, 0, r)
            r = in.read(b)
          }
        }
      }
    }
  }

}
