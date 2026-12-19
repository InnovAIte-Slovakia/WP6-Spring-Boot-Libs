package com.gratex.bl.docx

import org.docx4j.TraversalUtil
import org.docx4j.wml.{SdtContent, Text}
import java.util

class CheckBoxVisitor(val checked:Boolean, checkedChar:String, uncheckedChar:String) extends TraversalUtil.CallbackImpl{

  override def apply(o: Any): util.List[AnyRef] = {
    o match{
      case t : Text =>
        if(checked){
          //t.setValue("☒")
          t.setValue(checkedChar)
        }else{
          //t.setValue("☐")
          t.setValue(uncheckedChar)
        }
      case _ =>
    }

    null
  }

  def checkedValue():String = {
    if(checked) "1" else "0"
  }

}
