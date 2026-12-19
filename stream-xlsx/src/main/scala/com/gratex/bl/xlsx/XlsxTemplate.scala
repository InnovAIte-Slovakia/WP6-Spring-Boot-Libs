package com.gratex.bl.xlsx

import groovy.lang.{Binding, Closure, GroovyShell, Script}
import groovy.text.GStringTemplateEngine
import org.apache.poi.ss.usermodel.{BuiltinFormats, CellCopyPolicy, CellType}
import org.apache.poi.ss.util.{CellRangeAddress, SheetUtil}
import org.apache.poi.xssf.usermodel.*

import java.awt.font.{FontRenderContext, LineBreakMeasurer, TextAttribute}
import java.io.{InputStream, OutputStream}
import java.text.AttributedString
import java.time.{LocalDate, LocalDateTime}
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Consumer
import scala.jdk.CollectionConverters.*
import scala.util.control.NonFatal

object XlsxTemplate{

  def apply(is:InputStream, dc:DateConvertor): XlsxTemplate = {
    new XlsxTemplate(new XSSFWorkbook(is), dc)
  }

  val eng = new GStringTemplateEngine
  val shell = new GroovyShell

  val cacheExpr = new ConcurrentHashMap[String, Script]()

  def evaluate(s:String, data:java.util.Map[String, Object]) : Object = {
    var sc = cacheExpr.get(s)
    if(sc == null){
      sc = shell.parse(s)
      cacheExpr.put(s, sc)
    }

    val ns = sc.getClass.getDeclaredConstructor().newInstance()
    val m = data match {
      case x: java.util.Map[_, _] => x
    }

    ns.setBinding(new Binding(m))
    try {
      ns.run()
    }catch{
      case NonFatal(e) =>
        throw new RuntimeException(s, e)
    }
  }

}

class XlsxTemplate (wb:XSSFWorkbook, dc:DateConvertor) extends Consumer[OutputStream]{
  wb.setForceFormulaRecalculation(true)

  class Sheet(sh: XSSFSheet){

    class Row(r: XSSFRow){
      var autoHeight:List[XSSFCell] = Nil
      var rowRemoved = false

      class Cell(c: XSSFCell){

        def process(data: java.util.Map[String, Object]): Unit = {
          if(c.getCellType == CellType.STRING){
            val s = c.getStringCellValue
            if(s.startsWith("${") && s.endsWith("}")){
              val template = s.substring(2, s.length - 1)

              val bindig = new java.util.HashMap[String, Object](data)

              bindig.put("autoHeight", new Closure[AnyRef](this) {
                def doCall(args: Array[AnyRef]): AnyRef = {
                  autoHeight = c :: autoHeight
                  args(0)
                }
              })

              bindig.put("shortDate", new Closure[AnyRef](this) {

                lazy val short = wb.createDataFormat().getFormat("d.m.yyyy")

                def doCall(args: Array[AnyRef]): AnyRef = {
                  val prev = c.getCellStyle
                  val st = if(prev == null) wb.createCellStyle() else prev.copy()
                  st.setDataFormat(short)
                  c.setCellStyle(st)

                  if(args == null) null else args(0)
                }
              })

              bindig.put("cleanStyle", new Closure[AnyRef](this) {
                def doCall(args: Array[AnyRef]): AnyRef = {
                  val len = args(0) match {
                    case n: java.lang.Number => n.intValue()
                  }

                  val remove = args(1) match {
                    case c: java.util.Collection[_] => !c.isEmpty
                    case b:java.lang.Boolean => !b
                    case s:String => s.isEmpty
                    case n => n == null
                  }

                  if(!remove){
                    def cleanStyle(cc:XSSFCell):Unit = {
                      if(cc != null){
                        cc.setCellStyle(null)
                      }
                    }

                    cleanStyle(c)
                    for(i <- c.getColumnIndex + 1 until c.getColumnIndex + len){
                      cleanStyle(r.getCell(i))
                    }

                  }

                  if (args.length > 2) args(2) else ""
                }
              })

              bindig.put("format", new Closure[AnyRef](this) {
                def doCall(args: Array[AnyRef]): AnyRef = {

                  args(1) match {
                    case s:String =>
                        val prev = c.getCellStyle
                        val st = if(prev == null) wb.createCellStyle() else prev.copy()
                        if(s.nonEmpty) {
                          st.setDataFormat(wb.createDataFormat().getFormat(s))
                        }else{
                          st.setDataFormat(BuiltinFormats.getBuiltinFormat("General").asInstanceOf[Short])
                        }
                        c.setCellStyle(st)
                  }

                  args(0)
                }
              })

              bindig.put("test", new Closure[AnyRef](this) {
                def doCall(args: Array[AnyRef]): AnyRef = {
                  val fromRow = r.getRowNum
                  val len = args(0) match {
                    case n: java.lang.Number => n.intValue()
                  }
                  val toRow = fromRow + len

                  val remove = args(1) match {
                    case c: java.util.Collection[_] => c.isEmpty
                    case b:java.lang.Boolean => !b
                    case s:String => s.isEmpty
                    case n => n == null
                  }

                  if (remove) {
                    rowRemoved = true

                    for(ri <- (0 until sh.getNumMergedRegions).reverse){
                      val r = sh.getMergedRegion(ri)
                      if(r.getFirstRow >= fromRow && r.getLastRow <= toRow){
                        sh.removeMergedRegion(ri)
                      }
                    }
                    for (i <- fromRow until toRow) sh.removeRow(sh.getRow(i))
                    if(lastRow >= toRow) {
                      sh.shiftRows(toRow, lastRow, -len)
                    }
                    lastRow -= len
                  }

                  // return last or empty
                  if (args.length > 2) args(2) else ""
                }
              })

              // iterate(81,sections,'section')
              bindig.put("iterate", new Closure[AnyRef](this) {
                def doCall(args: Array[AnyRef]): AnyRef = {
                  val fromRow = r.getRowNum + 1
                  val len = args(0) match {
                    case n:java.lang.Number => n.intValue()
                  }
                  val toRow = fromRow + len

                  val col = args(1) match {
                    case c:java.util.Collection[_]  => c
                  }
                  val variable = args(2).toString

                  if(col.isEmpty){
                    for (ri <- (0 until sh.getNumMergedRegions).reverse) {
                      val r = sh.getMergedRegion(ri)
                      if (r.getFirstRow >= fromRow && r.getLastRow <= toRow) {
                        sh.removeMergedRegion(ri)
                      }
                    }

                    for(i <- fromRow until toRow){
                      val r = sh.getRow(i)
                      if(r != null) sh.removeRow(r)
                    }
                    sh.shiftRows(toRow, lastRow, -len)
                    lastRow -= len
                  }else if(col.size() == 1){
                    data.put("first", java.lang.Boolean.TRUE) // ${ first ? 'Territory:' : '' }
                    data.put(variable, col.iterator().next())
                  }else{
                    if(lastRow >= toRow ) {
                      sh.shiftRows(toRow, lastRow, len * (col.size() - 1))
                    }

                    for(i <- 1 until col.size()){
                      sh.copyRows(fromRow, toRow, fromRow + ((col.size() - i) * len), new CellCopyPolicy)
                    }

                    var ind = 0
                    for(v <- col.asScala){
                      data.put("first", java.lang.Boolean.valueOf(ind == 0)) // ${ first ? 'Territory:' : '' }
                      data.put(variable, v)
                      for(j <- 0 until len){
                        val rr = sh.getRow(fromRow + j + (ind * len))
                        if(rr != null) {
                          val nr = new Row(rr)
                          nr.process(data)
                        }
                      }
                      ind += 1
                    }

                    actRow += len * col.size()
                    lastRow += len * (col.size() - 1)
                  }

                  // return last or empty
                  if(args.length > 3) args(3) else ""
                }
              })

              XlsxTemplate.evaluate(template, bindig) match {

                case a:java.lang.Boolean =>
                  if(!rowRemoved) {
                    c.setCellValue(a)
                  }

                case a: LocalDate =>
                  if(!rowRemoved) {
                    c.setCellValue(dc.convertLocalDate(a))
                  }

                case a: LocalDateTime =>
                  if(!rowRemoved) {
                    c.setCellValue(dc.convertLocalDateTime(a))
                  }

                case a:java.util.Date =>
                  if(!rowRemoved) {
                    c.setCellValue(a)
                  }
                  
                case a:java.lang.Number =>
                  if(!rowRemoved) {
                    c.setCellValue(a.doubleValue())
                  }

                case null =>
                  if(!rowRemoved) {
                    c.setBlank()
                  }
                  //throw new IllegalStateException(s)

                case a =>
                  if(!rowRemoved) {
                    c.setCellValue(a.toString)
                  }
              }

            }
          }
        }
      }

      var cellIndex = r.getFirstCellNum.toInt
      var toCell = r.getLastCellNum.toInt

      def process(data: java.util.Map[String, Object]): Unit = {
        while(cellIndex < toCell && !rowRemoved){
          val t = r.getCell(cellIndex)
          if(t != null){
            val c = new Cell(t)
            c.process(data)
          }
          cellIndex += 1
        }
        if(!rowRemoved) {
          var maxLineCount = 0
          for (c <- autoHeight) {
            val wrapText = c.getStringCellValue
            if(!wrapText.isBlank) {
              val pxWith = mergedRegionForCell(c) match {
                case Some(r) =>
                  var sum: Float = 0
                  for (i <- r.getFirstColumn to r.getLastColumn) {
                    sum += sh.getColumnWidthInPixels(i)
                  }
                  sum
                case None =>
                  sh.getColumnWidthInPixels(c.getColumnIndex)
              }

              val fontName = c.getCellStyle.getFont.getFontName
              val font = new java.awt.Font(fontName, 0, c.getCellStyle.getFont.getFontHeightInPoints)
              val frc = new FontRenderContext(null, true, true)

              val attrStr = new AttributedString(wrapText)
              attrStr.addAttribute(TextAttribute.FONT, font)

              var lineCnt = 0
              val styledText = attrStr.getIterator()
              val measurer = new LineBreakMeasurer(styledText, frc)
              while (measurer.getPosition < wrapText.length) {
                measurer.nextLayout(pxWith)
                lineCnt += 1
              }

              if (lineCnt > 0) {
                maxLineCount = maxLineCount.max(lineCnt)
              }
            }
          }

          if(maxLineCount > 0) {
            r.setHeight((r.getHeight * maxLineCount).asInstanceOf[Short])
          }

        }
      }
    }

    private var lastRow:Int = sh.getLastRowNum
    private var actRow:Int = sh.getFirstRowNum

    def process(data: java.util.Map[String, Object]): Unit = {
      while(actRow <= lastRow){
        val t = sh.getRow(actRow)
        if(t != null) {
          val r = new Row(t)
          r.process(data)
          if(!r.rowRemoved){
            actRow += 1
          }
        }else {
          actRow += 1
        }
      }
    }

    def mergedRegionForCell(c: XSSFCell): Option[CellRangeAddress] = {
      var ret:Option[CellRangeAddress] = None
      val s = c.getRow.getSheet
      for (mergedRegion <- s.getMergedRegions.asScala) {
        if (mergedRegion.isInRange(c.getRowIndex, c.getColumnIndex)) {
          // This region contains the cell in question
          ret = Some(mergedRegion)
        }
      }
      // Not in any
      ret
    }

  }

  def sheet(i:Int) : Sheet = {
    new Sheet(wb.getSheetAt(i))
  }

  override def accept(t: OutputStream): Unit = {
    XSSFFormulaEvaluator.evaluateAllFormulaCells(wb)
    wb.write(t)
  }
}
