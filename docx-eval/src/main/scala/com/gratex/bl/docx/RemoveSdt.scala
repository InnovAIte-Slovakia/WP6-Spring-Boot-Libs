package com.gratex.bl.docx

import jakarta.xml.bind.JAXBElement
import org.docx4j.TraversalUtil
import org.docx4j.wml.{ContentAccessor, SdtElement, SdtPr, Tag}

import java.util
import scala.collection.mutable
import scala.jdk.CollectionConverters.*

class RemoveSdt extends TraversalUtil.CallbackImpl{

  val actions = mutable.ListBuffer[() => Unit]()

  override def apply(o: Any): util.List[AnyRef] = {
    o match {
      case el: SdtElement =>
        actions += { () =>
          el.getParent match {
            case cc: ContentAccessor =>
              var index = -1
              var jaxEl:Object = null

              var i = 0
              for(e <- cc.getContent.asScala){
                e match {
                  case j: JAXBElement[_] if j.getValue == el =>
                    index = i
                    jaxEl = j
                  case a =>
                    if(a == el){
                      index = i
                      jaxEl = a
                    }
                }
                i += 1
              }

              if (index >= 0) {
                val nc = new util.ArrayList[Object](el.getSdtContent.getContent.size())
                for(x <- el.getSdtContent.getContent.asScala){
                  def remove(e:Object):Unit = {
                    e match {
                      case z: SdtElement =>
                        for(y <- z.getSdtContent.getContent.asScala){
                          remove(y)
                        }
                      case a => nc.add(a)
                    }
                  }
                  remove(x)
                }
                cc.getContent.addAll(index, nc)
                cc.getContent.remove(jaxEl)
              }
          }
        }
      case _ =>
    }
    null
  }

  def apply():Unit = {
    for(a <- actions.reverse) a.apply()
  }

}
