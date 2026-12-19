package com.gratex.bl.boot.cache

import com.gratex.bl.interfaces.cache.CacheIndex

import java.util
import scala.jdk.CollectionConverters.*

class Indexes[T](l : util.List[CacheIndex[T, _]]) {

  @volatile
  var indexes = l.asScala.map{ ci =>
    val nm = ci.getName
    if(nm == null || nm.isEmpty){
      throw new NullPointerException("name is null")
    }
    (nm, Index.apply(ci))
  }.toMap

  def filterUnique():Unit = {
    this.indexes = this.indexes.filterNot(_._2.isInstanceOf[MultiIndex[_, _]])
  }

  def checkUnique():Unit = {
    for(c <- indexes ){
      if(c._2.isInstanceOf[MultiIndex[_, _]]){
        throw new IllegalStateException("index "+c._1+" is non unique")
      }
    }
  }

  def clear():Unit = {
    for(c <- indexes.values ){
      c.clear()
    }
  }

  def clear(code:Object): Unit = {
    for (c <- indexes.values) {
      c.clear(code)
    }
  }

  def update(v:T, r:Object): Unit = {
    for(c <- indexes.values ){
      c.update(v, r)
    }
  }

  def get(name:String, k : Object) :java.util.List[Object] = {
    val ci = indexes(name)
    ci.get(k)
  }


}
