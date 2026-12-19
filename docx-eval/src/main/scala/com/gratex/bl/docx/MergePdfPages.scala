/* package com.gratex.bl.docx

import java.io.{Closeable, InputStream, OutputStream}

import com.itextpdf.text.Document
import com.itextpdf.text.pdf.{PdfReader, PdfSmartCopy}

class MergePdfPages(out:OutputStream) extends Closeable{

  val document = new Document
  val writer = new PdfSmartCopy(document, out)
  document.open()

  def add(in:InputStream):Unit = {
    val reader = new PdfReader(in)
    try{
      writer.addDocument(reader)
    }finally {
      try {
        reader.close()
      }finally {
        in.close()
      }
    }
  }

  override def close(): Unit = {
    try {
      document.close()
    }finally {
      try{
        writer.close()
      }finally {
        out.close()
      }
    }
  }

}
*/