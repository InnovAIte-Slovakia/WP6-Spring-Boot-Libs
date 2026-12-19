package com.mongodb.client

import org.bson.types.Binary


object Debug {

  def debugParams(s:String, o:Seq[_]):String = {
    var r = s
    for(x <- o) r = debugParam(r, x.asInstanceOf[Object])
    r
  }

  def replace(s:String, r:String) = {
    val rs = r.replace("?", "~")
    val i = s.indexOf("?")
    if(i == -1) s else s.substring(0, i) + rs + s.substring(i+1)
  }

  def debugParam(s:String, o:Object):String = {
    val p = o match {
      case x : DebugValue => x.value
      case a => a
    }

    p match {
      case b:Binary =>
        replace(s, "0x"+Hex.bytesToHex(b.getData) )
      case rs:String =>
        replace(s, "'"+rs.replace("'", "''")+"'" )
      case b:java.lang.Boolean =>
        replace(s, if(b) "true" else "false" )
      case t:java.time.temporal.Temporal =>
        replace(s, "'"+t+"'" )
      case t:java.time.temporal.Temporal =>
        replace(s, "'"+t+"'" )
      case a =>
        replace(s, if(a == null) "null" else a.toString)
    }
  }

}
