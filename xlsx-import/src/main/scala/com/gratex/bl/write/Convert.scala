package com.gratex.bl.write

import com.gratex.bl.application.ApplicationEnvironmentStatic
import org.apache.poi.ss.usermodel.{CellStyle, Workbook}
import org.apache.poi.xssf.streaming.SXSSFCell

import java.time.ZoneId
import java.util

class Convert {

  val m = new util.HashMap[String, CellStyle]()
  def format(w: Workbook, f: String): CellStyle = {
    var s = m.get(f)
    if(s == null){
      s = w.createCellStyle()
      s.setDataFormat(w.createDataFormat().getFormat(f))
      m.put(f, s)
    }
    s
  }

  def toTime(m: java.time.LocalDateTime): java.util.Date = {
    java.util.Date.from(m.atZone(ZoneId.systemDefault()).toInstant)
  }

  def toTime(m: java.time.LocalDate): java.util.Date = {
    java.util.Date.from(m.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant)
  }


  def dateTimeFormat(w: Workbook): CellStyle = format(w, "yyyy-MM-dd h:mm:ss")
  def dateFormat(w: Workbook): CellStyle = format(w, "yyyy-MM-dd")

  def apply(c: SXSSFCell, v:Object, f:String):Unit = {
    v match {
      case n:java.lang.Number =>
        c.setCellValue(n.doubleValue())
      case b:java.lang.Boolean =>
        c.setCellValue(b.booleanValue())
      case t:java.time.LocalDate =>
        c.setCellValue(toTime(t))
        if(f == null) c.setCellStyle(dateFormat(c.getRow.getSheet.getWorkbook))
      case t:java.util.Date =>
        c.setCellValue(t)
        if(f == null) c.setCellStyle(dateTimeFormat(c.getRow.getSheet.getWorkbook))
      case t:java.time.ZonedDateTime =>
        val tt = t.withZoneSameInstant(ApplicationEnvironmentStatic.getDefaultTimeZone).toLocalDateTime
        c.setCellValue(toTime(tt))
        if (f == null) c.setCellStyle(dateTimeFormat(c.getRow.getSheet.getWorkbook))
      case t:java.time.LocalDateTime =>
        c.setCellValue(toTime(t))
        if(f == null) c.setCellStyle(dateTimeFormat(c.getRow.getSheet.getWorkbook))
      case a =>
        c.setCellValue(a.toString)
    }
    if(f != null){
      c.setCellStyle(format(c.getRow.getSheet.getWorkbook, f))
    }
  }

}
