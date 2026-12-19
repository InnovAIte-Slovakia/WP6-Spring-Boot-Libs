package com.gratex.bl.database

object DriverContext {

  def language : Option[String] = {
    val e = ContextBean.getEnv
    if(e == null){
      None
    }else{
      val l = e.getLanguage
      if(l == null){
        None
      }else{
        Some(l.getLanguage.toLowerCase)
      }
    }
  }

}
