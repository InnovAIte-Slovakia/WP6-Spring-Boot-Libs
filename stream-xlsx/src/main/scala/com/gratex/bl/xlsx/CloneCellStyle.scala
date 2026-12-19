package com.gratex.bl.xlsx

import org.apache.poi.ss.usermodel.{CellStyle, Workbook}
import org.apache.poi.xssf.usermodel.{XSSFCellStyle, XSSFColor, XSSFFont, XSSFWorkbook}

import scala.collection.mutable

class CloneCellStyle(inWb:XSSFWorkbook, outWb: Workbook) {
  val fonts = mutable.Map[Int, XSSFFont]()

  def apply(c: CellStyle, format:Option[String] = None) = {
    val n = outWb.createCellStyle().asInstanceOf[XSSFCellStyle]

    n.setBorderTop(c.getBorderTop)
    n.setBorderBottom(c.getBorderBottom)
    n.setBorderLeft(c.getBorderLeft)
    n.setBorderRight(c.getBorderRight)

    n.setTopBorderColor(c.getTopBorderColor)
    n.setBottomBorderColor(c.getBottomBorderColor)
    n.setLeftBorderColor(c.getLeftBorderColor)
    n.setRightBorderColor(c.getRightBorderColor)

    if (c.getFillForegroundColorColor != null) {
      val col = c.getFillForegroundColorColor.asInstanceOf[XSSFColor]
      n.setFillForegroundColor(col)
    }
    if (c.getFillBackgroundColorColor != null) {
      val col = c.getFillBackgroundColorColor.asInstanceOf[XSSFColor]
      n.setFillBackgroundColor(col)
    }
    n.setFillPattern(c.getFillPattern)

    n.setAlignment(c.getAlignment)
    n.setVerticalAlignment(c.getVerticalAlignment)

    n.setRotation(c.getRotation)

    if(format.isDefined){
      n.setDataFormat(outWb.createDataFormat().getFormat(format.get))
    }else {
      n.setDataFormat(outWb.createDataFormat().getFormat(c.getDataFormatString))
    }

    n.setIndention(c.getIndention)
    n.setWrapText(c.getWrapText)
    n.setShrinkToFit(c.getShrinkToFit)

    n.setHidden(c.getHidden)
    n.setLocked(c.getLocked)

    val f = fonts.getOrElseUpdate(c.getFontIndex, {
      val f = outWb.createFont.asInstanceOf[XSSFFont]
      val tf = inWb.getFontAt(c.getFontIndex)

      val col = tf.getXSSFColor
      f.setColor(col)
      f.setBold(tf.getBold)
      f.setItalic(tf.getItalic)
      f.setUnderline(tf.getUnderline)
      f.setFontHeight(tf.getFontHeight)
      f.setFontHeightInPoints(tf.getFontHeightInPoints)
      f.setFontName(tf.getFontName)
      f.setCharSet(tf.getCharSet)
      f.setStrikeout(tf.getStrikeout)
      f.setTypeOffset(tf.getTypeOffset)

      f
    })

    n.setFont(f)
    n
  }

}
