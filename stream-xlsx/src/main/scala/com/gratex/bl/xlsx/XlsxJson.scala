package com.gratex.bl.xlsx

import org.apache.poi.xssf.usermodel.{XSSFCell, XSSFRow, XSSFSheet, XSSFWorkbook}

import java.io.OutputStream
import scala.collection.mutable
import scala.jdk.CollectionConverters.*

class XlsxJson extends AutoCloseable{

  val wb = new XSSFWorkbook()
  val sh = wb.createSheet("json")

  val bold = wb.createFont()
  bold.setBold(true)

  val boldStyle = wb.createCellStyle()
  boldStyle.setFont(bold)

  val boldItalic = wb.createFont()
  boldItalic.setBold(true)
  boldItalic.setItalic(true)

  val boldItalicStyle = wb.createCellStyle()
  boldItalicStyle.setFont(boldItalic)

  var maxColl = 0

  class Node(val nm:String, val v:Object) {
    val subNodes = {
      val l = mutable.ArrayBuffer[Node]()
      v match {
        case m:java.util.Map[?,?] =>
          for(i <- m.asScala){
            l += Node(i._1.toString, i._2)
          }
        case m:java.util.Collection[?] =>
          for(i <- m.asScala){
            l += Node("", i)
          }
        case _ =>
      }
      l
    }

    def isValue:Boolean = {
      nm.nonEmpty && ( v match {
        case m: java.util.Map[?, ?] => false
        case m: java.util.Collection[?] => false
        case _ => true
      } )
    }

    def isRow:Boolean = {
      subNodes.forall(_.nm.isEmpty) && ( v match {
        case m: java.util.Map[?, ?] => false
        case m: java.util.Collection[?] => true
        case _ => false
      } ) && subNodes.forall(_.subNodes.forall(_.isValue))
    }

    def getRow(row:Int): XSSFRow = {
      var r = sh.getRow(row)
      if(r == null){
        r = sh.createRow(row)
      }
      r
    }

    def getCell(row:Int, coll:Int): XSSFCell = {
      val r = getRow(row)
      var c = r.getCell(coll)
      if(c == null){
        c = r.createCell(coll)
      }
      c
    }

    def setValue(row:Int, coll:Int, vv:Object):Unit = {
      val c = getCell(row, coll)
      vv match {
        case n:Number =>
          c.setCellValue(n.doubleValue())
        case null =>
          c.setBlank()
        case a =>
          c.setCellValue(a.toString)
      }
    }

    def write(row:Int, coll:Int):Int = {
      if(isRow) {
        val ch = getCell(row, coll)
        ch.setCellStyle(boldStyle)
        ch.setCellValue(nm)

        val header = subNodes.flatMap(_.subNodes.map(_.nm)).toSet
        for (i <- header.zipWithIndex) {
          maxColl = maxColl.max(coll + 1 + i._2)
          val ct = getCell(row, coll + 1 + i._2)
          ct.setCellStyle(boldItalicStyle)
          ct.setCellValue(i._1)
        }

        if(header.isEmpty){
          v match {
            case m: java.util.Collection[?] =>
              val x = m.asScala.mkString(", ")
              setValue(row, coll + 1, x)
          }
          row + 1
        }else{
          var ri = row + 1
          for (s <- subNodes) {
            for (i <- header.zipWithIndex) {
              val fv = s.subNodes.find(_.nm == i._1)
              if (fv.isDefined) setValue(ri, coll + 1 + i._2, fv.get.v)
            }
            ri += 1
          }
          ri
        }

      } else if(nm.isEmpty) {
        var ri = row

        val sn = subNodes.filter(_.isValue).grouped(inRow)
        for(v <- sn){
          for(x <- v.zipWithIndex){
            x._1.write(ri, coll + x._2 * (inRow + 1))
          }
          ri += 1
        }

        for(v <- subNodes.filter(!_.isValue)){
          ri = v.write(ri, coll)
        }
        ri
      }else{
        val ch = getCell(row, coll)
        ch.setCellStyle(boldStyle)
        ch.setCellValue(nm)

        if(subNodes.isEmpty){
          maxColl = maxColl.max(coll + 1)
          setValue(row, coll + 1, v)
        }

        var ri = row + 1

        val sn = subNodes.filter(_.isValue).grouped(inRow)
        for (v <- sn) {
          for (x <- v.zipWithIndex) {
            x._1.write(ri, coll + 1 + x._2 * (inRow + 1))
          }
          ri += 1
        }

        for (v <- subNodes.filter(!_.isValue)) {
          ri = v.write(ri, coll + 1)
        }
        ri
      }
    }

  }

  var inRow = 2

  def wrap(n:Int) : this.type = {
    inRow = n
    this
  }

  def write(o:Object, out:OutputStream):Unit = {
    val n = Node("", o)

    n.write(0, 0)
    for(i <- 0 to maxColl) sh.autoSizeColumn(i)
    for (i <- 0 to maxColl){
      var v = sh.getColumnWidth(i) + 500
      if(v >= 255*256) v = 255*256
      sh.setColumnWidth(i, v)
    }

    wb.write(out)
  }

  override def close(): Unit = {
    wb.close()
  }
}
