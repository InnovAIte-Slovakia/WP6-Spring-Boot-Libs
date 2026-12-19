package com.gratex.bl.docx

import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.jsoup.Jsoup

import java.io.{File, FileOutputStream}
import scala.collection.mutable
import scala.jdk.CollectionConverters.*

object ParseF5 {

  class Row{
    val m = mutable.Map[Int, String]()
  }

  def main(args:Array[String]) : Unit = {
    val rows = mutable.ArrayBuffer[Row]()
    val inds = mutable.Map[String, Int]()

    val j = Jsoup.parse(new File("b.html"), "UTF-8")

    val divs = j.select("div")
    for(div <- divs.asScala if div.attr("class") == "ng-scope" && div.attr("ng-repeat") == "suggestion in ::suggestions") {
      val row = new Row
      rows += row

      val tables = div.select("table")
      for (t <- tables.asScala ) { // if t.attr("class") == "configuration nohead"

        val trs = t.select("tr")
        for (r <- trs.asScala) {
          val tds = r.select("td")
          if (tds.size() == 2) {
            val h = tds.get(0).text()
            val v = tds.get(1).text()

            if (h != null && h.nonEmpty && v != null && v.nonEmpty) {
              val i = inds.get(h)
              if (i.isEmpty) {
                val j = inds.size
                inds(h) = j

                row.m(j) = v
              } else {
                row.m(i.get) = v
              }
            }

          }
        }
      }

    }

    val xlsx = new XSSFWorkbook()
    val sh = xlsx.createSheet("f5")
    val r = sh.createRow(0)
    for(i <- inds) r.createCell(i._2).setCellValue(i._1)
    var i = 1
    for(rr <- rows) {
      val n = sh.createRow(i)
      for(j <- rr.m) n.createCell(j._1).setCellValue(j._2)
      i += 1
    }
    val out = new FileOutputStream("a.xlsx")
    xlsx.write(out)
    xlsx.close()
    out.close()

  }

}
