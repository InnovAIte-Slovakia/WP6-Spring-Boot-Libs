package com.gratex.bl.docx.zip

import java.io.{Closeable, File, FileInputStream, InputStream}
import java.nio.file.{FileSystems, Files, StandardCopyOption}
import java.util

import com.gratex.bl.docx.DocxEval

import scala.jdk.CollectionConverters._

class ReplaceEntry(val in:InputStream, file:File) extends Closeable{
  override def close(): Unit = {
    if(file != null) file.delete()
  }
}

object ReplaceEntry {

  def apply(in: InputStream, data: util.Map[String, Any], ev:DocxEval):ReplaceEntry = {
    val mt = if(!data.containsKey("docx:replace")){
      var m : util.Map[String, _] = new util.HashMap[String, Object]()

      for(o <- data.values().asScala){
        if(o.isInstanceOf[util.Map[_, _]]){
          val n = o.asInstanceOf[util.Map[String, _]]
          if(n.containsKey("docx:replace")) m = n
        }
      }

      m
    } else data

    mt.get("docx:replace") match {
      case ll : util.Map[_, _] =>
        val l = ll.asInstanceOf[util.Map[String, String]]
        val tmp = Files.createTempFile("docx", "replace")
        try {
          Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING)
        }finally {
          in.close()
        }

        val fs = FileSystems.newFileSystem(tmp, null.asInstanceOf[ClassLoader])
        try{
          for(e <- l.asScala){
            ev.resource(e._2, (is: InputStream) => {
              if(is == null) throw new RuntimeException("not found: "+e._2)
              Files.copy(is, fs.getPath(e._1), StandardCopyOption.REPLACE_EXISTING)
            })
          }
        }finally {
          fs.close()
        }

        val f = tmp.toFile
        new ReplaceEntry(new FileInputStream(f), f)
      case _ =>
        new ReplaceEntry(in, null)
    }
  }

}
