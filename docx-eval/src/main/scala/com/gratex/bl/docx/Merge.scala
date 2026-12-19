package com.gratex.bl.docx

import java.math.BigInteger
import java.util

import org.docx4j.jaxb.Context
import org.docx4j.{TraversalUtil, XmlUtils}
import org.docx4j.openpackaging.packages.WordprocessingMLPackage
import org.docx4j.openpackaging.parts.WordprocessingML.{NumberingDefinitionsPart, StyleDefinitionsPart}
import org.docx4j.wml.{JcEnumeration, NumberFormat, Numbering, STTabJc, Style}

import scala.collection.mutable
import scala.jdk.CollectionConverters._

class Merge(val eval:DocxEval, val doc:WordprocessingMLPackage) {
  val parts = mutable.ListBuffer[(Int, Object)]()

  var stack:List[Int] = Nil

  var dropBefore = -1
  var dropAfter = -1

  def push[T](ind:Int)(fn: => T) = {
    if(ind != -1) stack = ind :: stack
    val t = fn
    if(ind != -1)stack = stack.tail
    t
  }

  def add(ind:Int, p: Object):Unit={
    val i = if(ind == -1) stack.head else ind
    parts += ((i, p))
  }

  val onDone = mutable.ListBuffer[() => Unit]()

  def addOnDone(fn : () => Unit):Unit={
    onDone += fn
  }

  def merge():Unit={
    if(parts.nonEmpty) {
      var off = 0
      val newContent = new util.ArrayList[AnyRef]()
      val toStyles = doc.getMainDocumentPart.getStyleDefinitionsPart

      for (p <- doc.getMainDocumentPart.getContent.asScala.zipWithIndex) {
        if( (dropBefore == -1 || dropBefore < p._2 ) &&
            (dropAfter == -1 ||  dropAfter > p._2 ) ) newContent.add(p._1)

        for(a <- parts.filter(_._1 == off).map(_._2).zipWithIndex){

          a._1 match {
            case wp : WordprocessingMLPackage =>
              val fromStyles = wp.getMainDocumentPart.getStyleDefinitionsPart
              merge(toStyles, fromStyles, "I"+a._2)

              val con = wp.getMainDocumentPart.getContent
              new TraversalUtil(con, new StyleVisitor("I"+a._2))

              newContent.addAll(con)

            case a =>
              newContent.add(a)
          }

        }
        off += 1
      }
      doc.getMainDocumentPart.getContent.clear()
      doc.getMainDocumentPart.getContent.addAll(newContent)
    }

    for(fn <- onDone) fn()
  }

  def numPart(fn: Numbering.AbstractNum => Unit):Int = {
    val factory = Context.getWmlObjectFactory

    var num = doc.getMainDocumentPart.getNumberingDefinitionsPart
    val con = if(num == null){
      num = new NumberingDefinitionsPart()
      doc.getMainDocumentPart.addTargetPart(num)
      val nm = factory.createNumbering()
      num.setContents(nm)
      nm
    }else {
      num.getContents
    }

    val an = factory.createNumberingAbstractNum()
    fn(an)

    var ind = 1
    for(x <- con.getAbstractNum.asScala){
      val y = x.getAbstractNumId.intValue()
      if(ind <= y) ind = y + 1
    }
    for(x <- con.getNum.asScala){
      val y = x.getNumId.intValue()
      if(ind <= y) ind = y + 1
      val a = x.getAbstractNumId
      if(a != null){
        val z = a.getVal.intValue()
        if(ind <= z) ind = z + 1
      }
    }

    an.setAbstractNumId(BigInteger.valueOf(ind))
    con.getAbstractNum.add(an)

    val numRef = factory.createNumberingNum()
    numRef.setNumId(BigInteger.valueOf(ind))

    val aNumRef = factory.createNumberingNumAbstractNumId()
    aNumRef.setVal(BigInteger.valueOf(ind))
    numRef.setAbstractNumId(aNumRef)

    con.getNum.add(numRef)

    ind
  }

  def ul():Int = {
    numPart{ an =>
      val factory = Context.getWmlObjectFactory
      val lvl = factory.createLvl()
      lvl.setIlvl(BigInteger.ZERO)

      val start = factory.createLvlStart()
      start.setVal(BigInteger.ONE)
      lvl.setStart(start)

      val numFmt = factory.createNumFmt()
      numFmt.setVal(NumberFormat.BULLET)
      lvl.setNumFmt(numFmt)

      val text = factory.createLvlLvlText()
      text.setVal("\u2022")
      lvl.setLvlText(text)

      val jc = factory.createJc()
      jc.setVal(JcEnumeration.LEFT)
      lvl.setLvlJc(jc)

      val pr = factory.createPPr()

      val tabs = factory.createTabs()
      val stTab = factory.createCTTabStop()
      stTab.setVal(STTabJc.NUM)
      stTab.setPos(BigInteger.valueOf(720))
      tabs.getTab.add(stTab)
      pr.setTabs(tabs)

      val ind = factory.createPPrBaseInd()
      ind.setLeft(BigInteger.valueOf(720))
      ind.setHanging(BigInteger.valueOf(360))
      pr.setInd(ind)

      lvl.setPPr(pr)

      an.getLvl.add(lvl)
    }
  }

  def ol():Int = {
    numPart{ an =>
      val factory = Context.getWmlObjectFactory
      val lvl = factory.createLvl()
      lvl.setIlvl(BigInteger.ZERO)

      val start = factory.createLvlStart()
      start.setVal(BigInteger.ONE)
      lvl.setStart(start)

      val numFmt = factory.createNumFmt()
      numFmt.setVal(NumberFormat.DECIMAL)
      lvl.setNumFmt(numFmt)

      val text = factory.createLvlLvlText()
      text.setVal("%1")
      lvl.setLvlText(text)

      val jc = factory.createJc()
      jc.setVal(JcEnumeration.LEFT)
      lvl.setLvlJc(jc)

      val pr = factory.createPPr()

      val tabs = factory.createTabs()
      val stTab = factory.createCTTabStop()
      stTab.setVal(STTabJc.NUM)
      stTab.setPos(BigInteger.valueOf(720))
      tabs.getTab.add(stTab)
      pr.setTabs(tabs)

      val ind = factory.createPPrBaseInd()
      ind.setLeft(BigInteger.valueOf(720))
      ind.setHanging(BigInteger.valueOf(360))
      pr.setInd(ind)

      lvl.setPPr(pr)

      an.getLvl.add(lvl)
    }
  }

  def merge(to: StyleDefinitionsPart, from: StyleDefinitionsPart, pref:String):Unit={
    val toSt = to.getContents
    val fromSt = from.getContents

    for(s <- fromSt.getStyle.asScala){
      val ns = XmlUtils.deepCopy(s)
      ns.setStyleId(pref+s.getStyleId)
      ns.setDefault(false)

      if(s.getName != null) {
        val nm = new Style.Name
        nm.setVal(pref+s.getName.getVal)
        ns.setName(nm)
      }

      if(s.getBasedOn != null) {
        val bo = new Style.BasedOn
        bo.setVal(pref+s.getBasedOn.getVal)
        ns.setBasedOn(bo)
      }

      if(s.getNext != null) {
        val sn = new Style.Next
        sn.setVal(pref+s.getNext.getVal)
        ns.setNext(sn)
      }

      if(s.getAliases != null){
        val a = new Style.Aliases
        a.setVal(pref+s.getAliases.getVal)
        ns.setAliases(a)
      }

      if(s.getLink != null){
        val l = new Style.Link
        l.setVal(pref+s.getLink.getVal)
        ns.setLink(l)
      }

      toSt.getStyle.add(ns)
    }
  }

}
