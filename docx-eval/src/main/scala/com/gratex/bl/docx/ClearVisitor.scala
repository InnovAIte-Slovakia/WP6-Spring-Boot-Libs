package com.gratex.bl.docx

import org.docx4j.wml._

class ClearVisitor extends  Traverser{

  override def apply(el: AnyRef) = {
    el match {
      case t : Text =>
        t.setValue("")
      case _ =>
    }
    super.apply(el)
  }

  override def apply(el: SdtElement, pr: SdtPr, t: Tag, expr: String):Unit={
    t.setVal("")
  }
  
}
