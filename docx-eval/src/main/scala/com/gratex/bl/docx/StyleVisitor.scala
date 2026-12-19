package com.gratex.bl.docx

import org.docx4j.TraversalUtil
import org.docx4j.wml.P

class StyleVisitor(pref:String) extends TraversalUtil.CallbackImpl{

  override def apply(o: Any) = {
    o match{
      case p: P if p.getPPr != null =>
        val s = p.getPPr.getPStyle
        if(s != null && s.getVal != null) s.setVal(pref+s.getVal)         
      case _ =>
    }
    null
  }

}
