package com.gratex.bl.docx

import java.{lang as jl, util as ju}
import groovy.lang.{Binding, Closure}
import org.docx4j.openpackaging.packages.WordprocessingMLPackage
import org.docx4j.w14.{CTOnOff, CTSdtCheckbox}
import org.docx4j.{TraversalUtil, XmlUtils}
import org.docx4j.w15.CTSdtRepeatedSection
import org.docx4j.wml.*
import org.jvnet.jaxb2_commons.ppp.Child
import org.slf4j.LoggerFactory

import java.util.function.Predicate
import scala.collection.mutable.ArrayBuffer
import scala.jdk.CollectionConverters.*

object Visitor{
  val log = LoggerFactory.getLogger(classOf[DocxEval])

  def bodyInd(par:AnyRef, ch:AnyRef):Int = par match {
    case b:Body => b.getContent.indexOf(ch)
    case b:Child => bodyInd(b.getParent, b)
    case _ => -1
  }
}

class Visitor(merge: Merge, binding:ju.Map[String,AnyRef], data:ju.Map[String,AnyRef]) extends Traverser{

  def isRepeater(sdtPr: SdtPr): Boolean = {
    var ret = false
    for (prop <- sdtPr.getRPrOrAliasOrLock.asScala if XmlUtils.unwrap(prop).isInstanceOf[CTSdtRepeatedSection]) ret = true
    ret
  }

  override def apply(el: SdtElement, pr: SdtPr, t: Tag, expr: String):Unit={
    t.setVal("")

    if (expr != null && !expr.trim.isEmpty) {
      val sdtContent = el.getSdtContent

      val vars = new ju.HashMap[String, AnyRef](binding)
      vars.putAll(data)

      val b = new Binding(vars)
      if(!data.containsKey("self")) b.setVariable("self", data)

      if (isRepeater(pr)) {
        val template = XmlUtils.deepCopy(sdtContent)
        sdtContent.getContent.clear()
        var called = false

        val fn: Closure[AnyRef] = new Closure[AnyRef](this) {
          def doCall(args: AnyRef): AnyRef = {
            val newContent = XmlUtils.deepCopy(template)
            called = true

            val m = if (args.isInstanceOf[ju.Map[_, _]]) new ju.HashMap[String, AnyRef](args.asInstanceOf[ju.Map[String, AnyRef]])
              else new ju.HashMap[String, AnyRef]()

            m.put("self", args)
            m.put("parent", data)

            merge.push(Visitor.bodyInd(el, null)) {
              new TraversalUtil(newContent, new Visitor(merge, binding, m))
              sdtContent.getContent.addAll(newContent.getContent)
            }
            null
          }
        }

        b.setVariable("run", fn)

        val forEach = new Closure[AnyRef](this) {
          def doCall(args: AnyRef): AnyRef = {
            if (args != null) {
              for (i <- args.asInstanceOf[jl.Iterable[AnyRef]].asScala) fn.call(i)
            }
            null
          }
        }

        b.setVariable("foreach", forEach)
        b.setVariable("forEach", forEach)

        val forEachIn = new Closure[AnyRef](this) {
          def doCall(args: AnyRef): AnyRef = {
            called = true
            if (args != null) {
              for (i <- args.asInstanceOf[jl.Iterable[AnyRef]].asScala) fn.call(i)
            }
            null
          }
        }

        b.setVariable("foreachIn", forEachIn)
        b.setVariable("forEachIn", forEachIn)

        b.setVariable("dropBefore", new Closure[AnyRef](this) {
          def doCall(args: Array[AnyRef]): AnyRef = {
            val off = if(args != null && args.length > 0) args(0).toString.toInt else 0
            merge.dropBefore = Visitor.bodyInd(sdtContent, null) - off
            null
          }
        })
        b.setVariable("dropAfter", new Closure[AnyRef](this) {
          def doCall(args: Array[AnyRef]): AnyRef = {
            val off = if(args != null && args.length > 0) args(0).toString.toInt else 0
            merge.dropAfter = Visitor.bodyInd(sdtContent, null) + off
            null
          }
        })

        b.setVariable("condition", new Closure[AnyRef](this) {
          def doCall(args: AnyRef): AnyRef = {
            args match {
              case bool: jl.Boolean if bool.booleanValue() => fn.call(data)
              case _ =>
            }
            null
          }
        })

        ScriptEval(expr, b, merge.eval.docxValueFormater)

        if(!called){
          val processed = sdtContent match {
            case cb : org.docx4j.wml.SdtContentBlock =>
              cb.getParent match {
                case block : org.docx4j.wml.SdtBlock =>
                  block.getParent match {
                    case b : Body =>
                      if(cb.getContent.isEmpty) merge.addOnDone( () => { b.getContent.remove (block) } )
                      true
                    case tc : org.docx4j.wml.Tc =>
                      tc.getParent match {
                        case tr: org.docx4j.wml.Tr =>
                        tr.getParent match {
                          case tbl: org.docx4j.wml.Tbl =>
                            if (tr.getContent.size () == 1){
                              merge.addOnDone( () => { tbl.getContent.remove (tr) } )
                              true
                            }else false
                          case _ => false
                        }
                      case _ => false
                    }
                    case _ => false
                }
                case _ => false
              }
            case _ => false
          }

          if(!processed) {
            new TraversalUtil(template, new ClearVisitor)
            sdtContent.getContent.addAll(template.getContent)
          }
        }

      }else {

        b.setVariable("pre", new Closure[AnyRef](this) {
          def doCall(args: AnyRef): AnyRef = {
            if (args != null) {
              Pre.pre(String.valueOf(args))
            } else null
          }
        })

        //        val isLoad = new Object
        val load = new Closure[AnyRef](new Object) {
          def doCall(args: Array[AnyRef]): Any = {
            sdtContent.getContent.clear()
            var data: ju.Map[String, AnyRef] = null
            val nm = args(0).toString
            if (args.length > 1) data = args(1).asInstanceOf[ju.Map[String, AnyRef]]

            merge.eval.resource(nm, { in =>
              val doc = WordprocessingMLPackage.load(in)
              if (data != null) {
                val subMerge = new Merge(merge.eval, doc)
                new TraversalUtil(doc.getMainDocumentPart.getContent, new Visitor(subMerge, binding, data))
                subMerge.merge()
              }

              val ind = Visitor.bodyInd(sdtContent, null)
              //println(ind+" "+nm)

              merge.add(ind, doc)
            })

            ""
          }
        }

        // load('src/test/resources/doc/other.docx')
        b.setVariable("load", load)

        val checkbox = new Closure[AnyRef](new Object) {
          def doCall(args: Array[AnyRef]): Any = {
            val selected = args(1).toString.toBoolean

            args(0) match {
              case "check" => new CheckBoxVisitor(selected, "☒", "☐")
              case "radio" => new CheckBoxVisitor(selected, "◉", "○")
            }
          }
        }

        b.setVariable("checkbox", checkbox)

        val scriptResult = ScriptEval(expr, b, merge.eval.docxValueFormater)

        val checkBox = pr.getByClass(classOf[CTSdtCheckbox])
        if (checkBox != null) {
          val ch = scriptResult match {
            case q:CheckBoxVisitor => q
          }

          checkBox.asInstanceOf[CTSdtCheckbox].getChecked.setVal( ch.checkedValue() )
          new TraversalUtil(el, ch)

        } else {
          val res = String.valueOf(scriptResult)

          var first = true
          val htmlStd = ArrayBuffer[HtmlText]()
          for (i <- sdtContent.getContent.asScala) {
            if (first) {
              val tv = new TextVisitor(res, merge)
              new TraversalUtil(i, tv)
              first = tv.repl.nonEmpty
              tv.htmlP.foreach(_.apply())
              htmlStd.addAll(tv.htmlStd)
            } else new TraversalUtil(i, new TextVisitor("", merge))
          }

          for (h <- htmlStd) h.apply()
          if (first) Visitor.log.warn("text: " + expr + "/" + res + " was not replaced")

        }
      }

    }
  }

}
