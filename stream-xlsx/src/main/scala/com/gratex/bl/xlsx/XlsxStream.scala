package com.gratex.bl.xlsx

import org.apache.poi.ss.usermodel.{CellType, Row}
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.streaming.SXSSFWorkbook
import org.apache.poi.xssf.usermodel.*

import java.io.{Closeable, InputStream, OutputStream}
import java.util
import scala.collection.mutable

class XlsxStream(val tmpltWb:XSSFWorkbook, cache:Int) extends Closeable{

  def this(in: InputStream, cache:Int) = {
    this(in|(new XSSFWorkbook(_)), cache)
  }

  val writeWb = if(cache == -2) new XSSFWorkbook() else new SXSSFWorkbook(cache)
  val styles = new CloneCellStyle(tmpltWb, writeWb)

  val formats = mutable.Map[String, Short]()

  def format(f:String) = formats.getOrElseUpdate(f, {
    writeWb.getCreationHelper.createDataFormat().getFormat(f)
  })

  def sheet(n:Int, merge:Boolean, data: util.Map[String, _], sNm:String) = new StreamSheet(n, merge, data, None, sNm)

  def sheet(n:Int, merge:Boolean, data: util.Map[String, _], max:Int, sNm:String) = new StreamSheet(n, merge, data, Some(max), sNm)

  class StreamSheet(n:Int, merge:Boolean, hData: util.Map[String, _], maxRow:Option[Int], sNm:String) extends ISheet{
    val sheet = writeWb.createSheet(if(sNm == null) tmpltWb.getSheetName(n) else sNm)

    val tmplSh = tmpltWb.getSheetAt(n)

    val pi = tmplSh.getPaneInformation
    if(pi != null){
      if(pi.isFreezePane){
        sheet.createFreezePane(pi.getVerticalSplitPosition, pi.getHorizontalSplitPosition,  pi.getVerticalSplitLeftColumn, pi.getHorizontalSplitTopRow)
      }
    }

    val ops = tmplSh.getPrintSetup
    val cop = sheet.getPrintSetup.asInstanceOf[XSSFPrintSetup]
    cop.setLandscape(ops.getLandscape)
    cop.setCopies(ops.getCopies)
    cop.setDraft(ops.getDraft)
    cop.setFitHeight(ops.getFitHeight)
    cop.setFitWidth(ops.getFitWidth)
    cop.setPageOrder(ops.getPageOrder)
    cop.setFooterMargin(ops.getFooterMargin)
    cop.setHeaderMargin(ops.getHeaderMargin)
    cop.setLeftMargin(ops.getLeftMargin)
    cop.setRightMargin(ops.getRightMargin)
    cop.setPageStart(ops.getPageStart)
    cop.setUsePage(ops.getUsePage)
    cop.setPaperSize(ops.getPaperSize)
    cop.setNotes(ops.getNotes)
    cop.setNoOrientation(ops.getNoOrientation)
    cop.setNoColor(ops.getNoColor)
    cop.setLeftToRight(ops.getLeftToRight)
    cop.setVResolution(ops.getVResolution)
    cop.setHResolution(ops.getHResolution)
    cop.setValidSettings(ops.getValidSettings)
    cop.setScale(ops.getScale)

    def cloneAnchor(sa: XSSFClientAnchor) = {
      val da = writeWb.getCreationHelper.createClientAnchor()
      da.setAnchorType(sa.getAnchorType)
      da.setCol1(sa.getCol1)
      da.setCol2(sa.getCol2)
      da.setDx1(sa.getDx1)
      da.setDx2(sa.getDx2)
      da.setDy1(sa.getDy1)
      da.setDy2(sa.getDy2)
      da.setRow1(sa.getRow1)
      da.setRow2(sa.getRow2)
      da
    }

    for(sd <- Option(tmplSh.getDrawingPatriarch)){
      val dd = sheet.createDrawingPatriarch()
      import scala.jdk.CollectionConverters.*
      for(s <- sd.getShapes.asScala){
        s match {
          case p : XSSFPicture =>
            val pi = writeWb.addPicture(p.getPictureData.getData, p.getPictureData.getPictureType)
            dd.createPicture(cloneAnchor(p.getClientAnchor), pi)
          case _ =>
        }
      }
    }

    val withs = mutable.Set[Int]()

    var actRow = 0

    val tempates = mutable.Map[String, List[RowTemplate]]()

    for(rn <- tmplSh.getFirstRowNum to maxRow.getOrElse(tmplSh.getLastRowNum); row = tmplSh.getRow(rn) if row != null){

      var templateRow = false
      var wRow:Option[Row] = None

      def wrRow() = {
        if (wRow.isDefined) wRow.get
        else {
          val r = sheet.createRow(rn)
          val s = row.getRowStyle
          if (s != null) r.setRowStyle(styles(s))
          if(row.getHeightInPoints > 0) r.setHeightInPoints(row.getHeightInPoints)
          wRow = Some(r)
          r
        }
      }

      for(k <- row.getFirstCellNum.toInt until row.getLastCellNum.toInt; c = row.getCell(k) if c != null){

        if(withs.add(k)){
          sheet.setColumnWidth(k, tmplSh.getColumnWidth(k))
          sheet.setDefaultColumnStyle(k, styles(tmplSh.getColumnStyle(k)))
        }

        if(c.getCellType == CellType.STRING) {
          val cVal = c.getStringCellValue

          if (k == 0 && cVal.startsWith("#")) {
            templateRow = true
            val ind = cVal.indexOf(':')
            if(ind == -1) throw new RuntimeException("expecting ':'")

            val tInd = cVal.substring(1, ind)
            val act = tempates.get(tInd)
            if(act.isDefined){
              tempates(tInd) = act.get :+ new RowTemplate(rn, row)
            }else{
              tempates(tInd) = List( new RowTemplate(rn, row) )
            }

          }

          if (!templateRow) {
            val r = wrRow()
            val rc = r.createCell(k)

            StringCellTemplate(cVal, Option(c.getCellStyle), XlsxStream.this).apply(rc, hData)
          }
        }else if (!templateRow) {
          val r = wrRow()
          val rc = r.createCell(k)

          c.getCellType match {
            case CellType.BLANK =>
              rc.setBlank()
            case CellType.BOOLEAN =>
              rc.setCellValue(c.getBooleanCellValue)
            case CellType.ERROR =>
              //rc.setCellType(CellType.ERROR)
            case CellType.FORMULA =>
              rc.setCellFormula(c.getCellFormula)
            case CellType.NUMERIC =>
              rc.setCellValue(c.getNumericCellValue)
            case t => throw new RuntimeException("wrong CellType "+t)
          }

          val s = c.getCellStyle
          if (s != null) rc.setCellStyle(styles(s))
        }

        for(r <- wRow) {
          hData.get(DynamicRow.rowId) match {
            case dr: DynamicRow =>
              dr.apply(r)
            case _ =>
          }
        }

      }

      if(!templateRow) actRow += 1
    }

    class Merge(val firstColumn:Int, val lastColumn:Int)

    for(i <- 0 until tmplSh.getNumMergedRegions){
      val r = tmplSh.getMergedRegion(i)
      if(r.getLastRow < actRow){
        sheet.addMergedRegion(r)
      }else if(merge){
        val ri = r.getFirstRow
        tempates.values.flatten.find(_.ind == ri).get.merge += new Merge(r.getFirstColumn, r.getLastColumn)
      }
    }

    class RowTemplate(val ind:Int, row: XSSFRow){
      val rowHeight = row.getHeightInPoints
      val style = Option(row.getRowStyle).map(styles(_))

      val cels = for(k <- row.getFirstCellNum.toInt until row.getLastCellNum.toInt; c = row.getCell(k) if c != null) yield new CellTemplate(k, c)

      val merge = mutable.ListBuffer[Merge]()

      class CellTemplate(k:Int, c: XSSFCell){
        val cs = if(c.getCellType == CellType.STRING) None else Option(c.getCellStyle).map(s => styles(s))

        val t = c.getCellType match {
          case CellType.BLANK => (CellType.BLANK, null)
          case CellType.BOOLEAN => (CellType.BOOLEAN, c.getBooleanCellValue)
          case CellType.ERROR => (CellType.ERROR, null)
          case CellType.FORMULA => (CellType.FORMULA, c.getCellFormula)
          case CellType.NUMERIC => (CellType.NUMERIC, c.getNumericCellValue)
          case CellType.STRING =>
            var t = c.getStringCellValue
            if(k == 0 && t.startsWith("#")) t = t.substring(t.indexOf(':') + 1)

            (CellType.STRING, StringCellTemplate(t, Option(c.getCellStyle), XlsxStream.this) )
          case ct => throw new RuntimeException("wrong CellType "+ct)
        }

        def set(r: Row, data: util.Map[String, _]):Unit={
          val c = r.createCell(k)
          val f = t._1 match {
            case CellType.BLANK =>
              //c.setCellType(CellType.BLANK)
              c.setBlank()
              true
            case CellType.BOOLEAN =>
              //c.setCellType(CellType.BOOLEAN)
              c.setCellValue(t._2.asInstanceOf[Boolean])
              true
            case CellType.ERROR =>
              //c.setCellType(CellType.ERROR)
              true
            case CellType.FORMULA =>
              //c.setCellType(CellType.FORMULA)
              c.setCellFormula(t._2.toString)
              true
            case CellType.NUMERIC =>
              //c.setCellType(CellType.NUMERIC)
              c.setCellValue(t._2.asInstanceOf[Double])
              true
            case CellType.STRING =>
              t._2.asInstanceOf[StringCellTemplate].apply(c, data)
              false
            case ct => throw new RuntimeException("wrong CellType "+ct)
          }

          if(f && cs.isDefined) c.setCellStyle(cs.get)

        }

      }

      def set(r:Row, data: util.Map[String, _]):Unit={
        if(rowHeight > 0) r.setHeightInPoints(rowHeight)
        style.foreach(r.setRowStyle(_))

        for(c <- cels) c.set(r, data)

        data.get(DynamicRow.rowId) match {
          case dr: DynamicRow =>
            dr.apply(r)
          case _ =>
        }

        for(m <- merge) sheet.addMergedRegion(new CellRangeAddress(actRow, actRow, m.firstColumn, m.lastColumn))
      }

    }

    override def add(tpe: String, data: util.Map[String, _]): Unit = {
      for(x <- tempates(tpe)) {
        val r = sheet.createRow(actRow)
        x.set(r, data)
        actRow += 1
      }
    }
  }

  def write(out: OutputStream, eval:Boolean): Unit ={
    if(eval) writeWb.getCreationHelper.createFormulaEvaluator().evaluateAll()
    writeWb.setForceFormulaRecalculation(true)
    writeWb.write(out)
  }

  def write(out: OutputStream): Unit ={
    write(out, false)
  }

  override def close(): Unit ={
    try{
      tmpltWb.close()
    }finally {
      try {
        writeWb match {
          case w : SXSSFWorkbook =>
            w.dispose()
          case _ : XSSFWorkbook =>
        }

      }finally {
        writeWb.close()
      }
    }
  }

}
