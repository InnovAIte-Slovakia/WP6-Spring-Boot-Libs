package com.gratex.bl.docx

import org.docx4j.TraversalUtil
import org.docx4j.wml.{SdtElement, SdtPr, Tag}

abstract class Traverser extends TraversalUtil.CallbackImpl {

  def apply(el:SdtElement, pr: SdtPr, t: Tag, expr:String):Unit

  override def apply(o: AnyRef) = {
    o match {
      case el: SdtElement =>
        val pr = el.getSdtPr
        val t = pr.getTag
        if (t != null) apply(el, pr, t, t.getVal)
      case _ =>
    }
    null
  }

}
