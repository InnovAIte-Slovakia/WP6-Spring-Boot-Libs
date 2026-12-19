package com.gratex.bl.docx

import groovy.lang.{Binding, GroovyShell, Script}
import org.slf4j.LoggerFactory

import scala.collection.concurrent
import scala.util.control.NonFatal

object ScriptEval{
  val log = LoggerFactory.getLogger(classOf[DocxEval])

  val lock = new Object

  val shell = new GroovyShell
  val scripts = concurrent.TrieMap[String, Script]()

  @volatile
  var evalListeners: List[EvalListener] = Nil

  def apply(s: String, b: Binding, formater: DocxValueFormater):AnyRef = {
    val l = evalListeners
    for(i <- l) i.apply(s, b)

    try {
      val t = apply(s).getClass.getDeclaredConstructor().newInstance()
      t.setBinding(b)
      val r = t.run()
      log.debug("eval: " + s + " to: " + r)
      formater.toString(r)
    }catch {
      case NonFatal(exc) =>
        for(i <- l) i.error(s, b, exc)
        throw new RuntimeException(exc.getMessage+" in "+s, exc)
    }
  }

  def apply(s:String):Script = {
    var sc = scripts.get(s)
    if(sc.isEmpty) lock.synchronized{
      sc = scripts.get(s)
      if(sc.isEmpty){
        val cs = shell.parse(s)
        scripts(s) = cs
        cs
      }else sc.get
    }else sc.get
  }

}

