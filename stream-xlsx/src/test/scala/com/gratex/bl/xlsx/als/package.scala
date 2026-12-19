package com.gratex.bl.xlsx

package object als {

  implicit class AutoClose[T <: AutoCloseable](c:T){
    def |[V](f: T=> V) =  try{ f(c)
    }finally { if(c != null) c.close() }
  }

}
