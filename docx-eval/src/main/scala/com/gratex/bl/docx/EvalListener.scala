package com.gratex.bl.docx

import groovy.lang.Binding

trait EvalListener {

  def apply(s: String, b: Binding):Unit

  def error(s: String, b: Binding, exc:Throwable):Unit

}
