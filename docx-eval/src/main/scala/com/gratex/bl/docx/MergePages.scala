/* package com.gratex.bl.docx

import java.io.{File, FileInputStream, FileOutputStream}

import com.itextpdf.text.{Document, Rectangle}
import com.itextpdf.text.pdf.parser.{PdfReaderContentParser, TextMarginFinder}
import com.itextpdf.text.pdf.{PdfReader, PdfWriter}

import scala.jdk.CollectionConverters._

class MergePages {

  def merge(pdfs:java.util.List[File], out:File, max:Float):Unit = {

    new FileOutputStream(out)|{ outputStream =>
      val document = new Document
      val writer = PdfWriter.getInstance(document, outputStream)
      document.open()
      document.setMargins(0, 0, 0, 0)

      var act:Option[Float] = None

      val cb = writer.getDirectContent
      for(f <- pdfs.asScala){

        if(f == null){
          act = None
        }else {

          new FileInputStream(f) | { in =>
            val reader = new PdfReader(in)
            val page = writer.getImportedPage(reader, 1)

            if (act.isEmpty) {
              document.setPageSize(new Rectangle(page.getWidth, page.getHeight))
            }

            val parser = new PdfReaderContentParser(reader)
            val mf = parser.processContent(1, new TextMarginFinder)
            val height = mf.getHeight

            if (act.isEmpty) {
              document.newPage()
              cb.addTemplate(page, 0, 0)
              act = Some(height)
            } else {
              val off = act.get + height
              if (off < max) {
                cb.addTemplate(page, 0, -act.get)
                act = Some(off)
              } else {
                document.newPage()
                cb.addTemplate(page, 0, 0)
                act = Some(height)
              }
            }
          }
        }

      }

      document.close()

    }


  }

}
*/