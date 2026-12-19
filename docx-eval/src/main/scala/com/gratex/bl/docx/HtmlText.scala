package com.gratex.bl.docx

import java.math.BigInteger
import org.jsoup.nodes.{Element, Node, TextNode}

import scala.jdk.CollectionConverters._
import org.docx4j.jaxb.Context
import org.docx4j.wml.{BooleanDefaultTrue, SdtContent, UnderlineEnumeration}

trait HtmlText{
  def apply():Unit
}

class HtmlInlineText(r: SdtContent, n: Element) extends HtmlText{

  def add(o:Object) :Unit = {
    r.getContent.add(o)
  }

  val factory = Context.getWmlObjectFactory

  override def apply(): Unit = {
    apply(n)
  }

  var stack:List[String] = Nil
  var font:String = ""
  var size:Int = -1

  def apply(el: Node):Unit={
    el match {
      case e:Element =>
        val tnm = e.tagName()
        if("br" == tnm){
          val r = factory.createR()
          r.getContent.add(factory.createBr())
          add(r)
        }else if("font" == tnm) {
          val f = font
          val s = size

          val nf = e.attr("face")
          if(nf != null && nf.nonEmpty) font = nf

          val ns = e.attr("size")
          if(ns != null && ns.nonEmpty) size = 2 * ns.toInt

          for (c <- e.childNodes().asScala) apply(c)

          font = f
          size = s
        }else{
          stack = tnm :: stack
          for (c <- e.childNodes().asScala) apply(c)
          stack = stack.tail
        }
      case t: TextNode =>
        val tx = factory.createText()

        tx.setSpace("preserve")
        tx.setValue(t.getWholeText)

        val r = factory.createR()
        r.getContent.add(tx)

        val bold = stack.contains("b")
        val italic = stack.contains("i")
        val under = stack.contains("u")

        if(bold || italic || under || font.nonEmpty || size > 0){
          val rpr = factory.createRPr
          if(font.nonEmpty){
            val f = factory.createRFonts()
            f.setAscii(font)
            rpr.setRFonts(f)
          }
          if(size > 0){
            val s = factory.createHpsMeasure
            s.setVal(new BigInteger(size.toString))
            rpr.setSz(s)
          }
          if(bold) rpr.setB(new BooleanDefaultTrue)
          if(italic) rpr.setI(new BooleanDefaultTrue)
          if(under){
            val u = factory.createU()
            u.setVal(UnderlineEnumeration.SINGLE)
            rpr.setU(u)
          }
          r.setRPr(rpr)
        }

        add(r)
      case _ =>
    }
  }

}

class HtmlPText(pp:org.docx4j.wml.P, n: Element, merge: Merge) extends HtmlText{
  var act:Option[org.docx4j.wml.P] = Some(pp)

  def add(o:Object) :Unit = {
    if(act.isEmpty){
      val p = factory.createP()
      merge.add(Visitor.bodyInd(pp.getParent, pp) ,p)
      act = Some(p)
    }
    act.get.getContent.add(o)
  }

  val factory = Context.getWmlObjectFactory

  override def apply():Unit={
    apply(n)
  }

  var stack:List[String] = Nil
  var font:String = ""
  var size:Int = -1

  var abstractNum = -1

  def apply(el: Node):Unit={
    el match {
      case e:Element =>
        val tnm = e.tagName()
        if("br" == tnm){
          val r = factory.createR()
          r.getContent.add(factory.createBr())
          add(r)
        }else if("font" == tnm) {
          val f = font
          val s = size

          val nf = e.attr("face")
          if(nf != null && nf.nonEmpty) font = nf

          val ns = e.attr("size")
          if(ns != null && ns.nonEmpty) size = 2 * ns.toInt

          for (c <- e.childNodes().asScala) apply(c)

          font = f
          size = s
        }else if("ul" == tnm) {
          val prev = abstractNum
          abstractNum = merge.ul()
          for (c <- e.childNodes().asScala) apply(c)
          abstractNum = prev
        }else if("ol" == tnm) {
          val prev = abstractNum
          abstractNum = merge.ol()
          for (c <- e.childNodes().asScala) apply(c)
          abstractNum = prev
        }else if("li" == tnm) {
          val ppr = factory.createPPr()

          val style = factory.createPPrBasePStyle()
          style.setVal("Normal")
          ppr.setPStyle(style)

          val numPr = factory.createPPrBaseNumPr()

          val ilvl = factory.createPPrBaseNumPrIlvl()
          ilvl.setVal(BigInteger.ZERO)
          numPr.setIlvl(ilvl)

          val numId = factory.createPPrBaseNumPrNumId()
          numId.setVal(BigInteger.valueOf(abstractNum))
          numPr.setNumId(numId)

          ppr.setNumPr(numPr)

          act = None
          add(ppr)
          for (c <- e.childNodes().asScala) apply(c)
          act = None
        }else{
          stack = tnm :: stack
          for (c <- e.childNodes().asScala) apply(c)
          stack = stack.tail
        }
      case t: TextNode =>
        val tx = factory.createText()

        tx.setSpace("preserve")
        tx.setValue(t.getWholeText)

        val r = factory.createR()
        r.getContent.add(tx)

        val bold = stack.contains("b")
        val italic = stack.contains("i")
        val under = stack.contains("u")

        if(bold || italic || under || font.nonEmpty || size > 0){
          val rpr = factory.createRPr
          if(font.nonEmpty){
            val f = factory.createRFonts()
            f.setAscii(font)
            rpr.setRFonts(f)
          }
          if(size > 0){
            val s = factory.createHpsMeasure
            s.setVal(new BigInteger(size.toString))
            rpr.setSz(s)
          }
          if(bold) rpr.setB(new BooleanDefaultTrue)
          if(italic) rpr.setI(new BooleanDefaultTrue)
          if(under){
            val u = factory.createU()
            u.setVal(UnderlineEnumeration.SINGLE)
            rpr.setU(u)
          }
          r.setRPr(rpr)
        }

        add(r)
      case _ =>
    }
  }

}
