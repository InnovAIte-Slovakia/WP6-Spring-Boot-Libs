package com.gratex.bl.docx

import org.docx4j.TraversalUtil
import org.docx4j.wml.{SdtContent, Text}
import org.jsoup.Jsoup

class TextVisitor(var repl:String, merge: Merge) extends TraversalUtil.CallbackImpl{
  val isHtml = repl.startsWith("<html>") && repl.endsWith("</html>")

  var htmlP:Option[HtmlText] = None
  var htmlStd:Option[HtmlText] = None

  override def apply(o: AnyRef) = {
    o match {
      case t:Text =>
        if(!isHtml || repl.isEmpty) {
          if (repl.endsWith(" ") || repl.startsWith(" ")) {
            t.setSpace("preserve")
          }
          t.setValue(repl)
          repl = ""
        }else{
          t.getParent match {
            case r: org.docx4j.wml.R =>
              r.getParent match {
                case p: org.docx4j.wml.P =>
                  t.setValue("")
                  htmlP = Some(new HtmlPText(p, Jsoup.parse(repl).body(), merge))
                case std : SdtContent =>
                  t.setValue("")
                  htmlStd = Some(new HtmlInlineText(std, Jsoup.parse(repl).body()))
                case _ =>
                  t.setValue(repl)
              }
            case _ =>
              t.setValue(repl)
          }
          repl = ""
        }
      case _ =>
    }
    null
  }

}
