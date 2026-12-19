package com.gratex.bl.xlsx

import groovy.lang.*
import groovy.text.{GStringTemplateEngine, Template}
import org.apache.poi.ss.usermodel.{Cell, CellStyle}
import org.apache.poi.xssf.usermodel.XSSFCellStyle

import java.util
import java.util.Date
import java.util.concurrent.ConcurrentHashMap
import scala.collection.mutable
import scala.util.control.NonFatal

object StringCellTemplate {
  val cache = new ConcurrentHashMap[String, Template]()
  val cacheExpr = new ConcurrentHashMap[String, Script]()

  val eng = new GStringTemplateEngine
  val shell = new GroovyShell

  val lock = new Object

  val rex = "\\$\\{[a-zA-Z0-9_]*(\\:.+)?\\}".r.pattern
  val rexExp = "\\$\\{[^\\$]*(\\|.+)?\\}".r.pattern

  def apply(template:String, style: Option[CellStyle], xs:XlsxStream) = {
    if(rex.matcher(template).matches()) {
      val ind = template.indexOf(':')
      val prop = template.substring(2, if (ind == -1) template.length() - 1 else ind)

      val ts = if (ind != -1) {
        val format = template.substring(ind + 1, template.length() - 1)
        Some(xs.styles(style.getOrElse(xs.writeWb.createCellStyle()), Some(format)))
      } else style.map(s => xs.styles(s, None))

      new SimpleTemplate(prop, ts, xs)
    }else if(rexExp.matcher(template).matches()){
      val ind = template.lastIndexOf('|')
      val prop = template.substring(2, if (ind == -1) template.length() - 1 else ind)

      val ts = if (ind != -1) {
        val format = template.substring(ind + 1, template.length() - 1)
        Some(xs.styles(style.getOrElse(xs.writeWb.createCellStyle()), Some(format)))
      } else style.map(s => xs.styles(s, None))

      var scr = cacheExpr.get(prop)
      if(scr == null) lock.synchronized {
        scr = cacheExpr.get(prop)
        if(scr == null){
          scr = shell.parse(prop)
          cacheExpr.put(prop, scr)
        }
      }

      new ScriptTemplate(scr.getClass.getDeclaredConstructor().newInstance(), ts, xs)
    } else {
      var t = cache.get(template)
      if (t == null) lock.synchronized {
        t = cache.get(template)
        if (t == null) {
          t = eng.createTemplate(template)
          cache.put(template, t)
        }
      }

      new GroovyTemplate(t, style.map(s => xs.styles(s, None)))
    }
  }

  class ScriptTemplate(script:Script, style:Option[XSSFCellStyle], xlsxStream:XlsxStream) extends AbstractTemplate(style, xlsxStream){
    override def get(data: util.Map[String, _]) = {
      script.setBinding(new Binding(data))
      script.run()
    }
  }

  class SimpleTemplate(prop:String, style:Option[XSSFCellStyle], xlsxStream:XlsxStream) extends AbstractTemplate(style, xlsxStream){
    override def get(data: util.Map[String, _]) = data.get(prop)
  }

  abstract class AbstractTemplate(style:Option[XSSFCellStyle], xlsxStream: XlsxStream) extends StringCellTemplate{
    val formatedStyles = mutable.Map[String, XSSFCellStyle]()

    def get(data: util.Map[String, _]) : Any

    override def apply(cell: Cell, data: util.Map[String, _]): Unit ={

      var format:Option[String] = None

      val v = get(data) match {
        case fv: FormattedValue =>
          format = Option(fv.format())
          fv.value()
        case a => a
      }

      try {
        v match {
          case f: Formula =>
            cell.setCellFormula(f.formula(cell.getSheet.getSheetName, cell.getRowIndex, cell.getColumnIndex))

          case d: Date =>
            cell.setCellValue(d)
          case d: java.time.LocalDateTime =>
            cell.setCellValue(d)
          case d: java.time.LocalDate =>
            cell.setCellValue(d)

          case d: java.math.BigInteger =>
            cell.setCellValue(d.doubleValue())
          case d: java.math.BigDecimal =>
            cell.setCellValue(d.doubleValue())

          case d: java.lang.Double =>
            cell.setCellValue(d)
          case d: java.lang.Float =>
            cell.setCellValue(d.toFloat)
          case d: java.lang.Integer =>
            cell.setCellValue(d.toInt)
          case d: java.lang.Long =>
            cell.setCellValue(d.toDouble)
          case d: java.lang.Short =>
            cell.setCellValue(d.toShort)
          case d: java.lang.Byte =>
            cell.setCellValue(d.toByte)

          case bv: java.lang.Boolean =>
            cell.setCellValue(bv)

          case s: String =>
            cell.setCellValue(s)

          case null =>
            // nop
        }
      }catch {
        case NonFatal(exc) =>
          throw new RuntimeException("incorrect value: "+v, exc)
      }

      if(format.isDefined){
        val fs = format.get
        val s = formatedStyles.get(fs)
        if(s.isDefined) cell.setCellStyle(s.get)
        else{
          val ncs = if (style.isDefined){
            xlsxStream.styles.apply(style.get, Some(fs))
          }else{
            val ns = xlsxStream.writeWb.createCellStyle().asInstanceOf[XSSFCellStyle]
            ns.setDataFormat(xlsxStream.writeWb.createDataFormat().getFormat(fs))
            ns
          }

          formatedStyles.put(fs, ncs)
          cell.setCellStyle(ncs)
        }
      }else {
        style.foreach { s =>
          cell.setCellStyle(s)
        }
      }
    }
  }

  class GroovyTemplate(t: Template, style:Option[XSSFCellStyle]) extends StringCellTemplate {
    override def apply(cell: Cell, data: util.Map[String, _]): Unit ={
      val w = t.make(null)
      w.asInstanceOf[Closure[_]].setDelegate(new EmptyBinding(data))
      cell.setCellValue(w.toString)

      style.foreach { s =>
        cell.setCellStyle(s)
      }
    }

    class EmptyBinding(data: util.Map[String, _]) extends Binding(data) {
      override def getProperty(property: String): AnyRef = {
        try {
          super.getProperty(property)
        } catch {
          case _: MissingPropertyException => ""
        }
      }
    }

  }

}

trait StringCellTemplate{

  def apply(cell: Cell, data:util.Map[String, _]): Unit
}
