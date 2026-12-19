package com.gratex.bl.docx

import com.gratex.bl.docx.ParseF5.Row
import org.apache.poi.xssf.usermodel.XSSFWorkbook

import java.io.{File, FileOutputStream}
import scala.collection.mutable
import scala.io.Source

object ParseF5asm {

  class Row {
    val data = mutable.ArrayBuffer[String]()
  }

  def create(els:Array[String]):Row = {
    val r = new Row
    for(s <- els){
      r.data += s.replace("\\r", "\r").replace("\\n", "\n")
    }
    r
  }

  def main(args:Array[String]) : Unit = {
    val rows1 = mutable.ArrayBuffer[Row]()
    val rows2 = mutable.ArrayBuffer[Row]()
    val rows3 = mutable.ArrayBuffer[Row]()


    val s = Source.fromFile(new File("/a.txt"), "ISO-8859-15")
    s.getLines().foreach{ l =>
      if(l.contains("<> ASM <>")) {
        val start = l.indexOf("\"")
        val end = l.lastIndexOf("\"")
        val els = l.substring(start+1, end-1).split("\\\"\\:\\\"")
        rows1 += create(els)
      }else{
        val start = l.indexOf("\"")
        val end = l.lastIndexOf("\"")
        val ll = l.substring(start + 1, end - 1)
        if(l.matches(".*\\\"\\:\\\"[0-9]+\\\"\\#[0-9]{3}$")){
          val els = l.substring(0, l.lastIndexOf("#")).split("\\\"\\:\\\"")
          rows2 += create(els)
        }else{
          val els = l.split("\\\"\\,\\\"")
          rows3 += create(els)
        }

      }

    }

    val xlsx = new XSSFWorkbook()
    for(r <- Seq(rows1, rows2, rows3).zipWithIndex ){
      val s = xlsx.createSheet("Sheet"+r._2)
      for(rr <- r._1.zipWithIndex)
        val row = s.createRow(rr._2)
        for(c <- rr._1.data.zipWithIndex){
          row.createCell(c._2).setCellValue(c._1)
      }
    }

    val out = new FileOutputStream("/a.xlsx")
    xlsx.write(out)
    xlsx.close()
    out.close()

  }

}
