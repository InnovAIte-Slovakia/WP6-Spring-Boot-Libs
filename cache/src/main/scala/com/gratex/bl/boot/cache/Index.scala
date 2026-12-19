package com.gratex.bl.boot.cache

import com.gratex.bl.interfaces.cache.CacheIndex

import java.util
import java.util.concurrent.ConcurrentHashMap
import java.util.{Collections, Objects}

object Index{

  def apply[U, V ](ci : CacheIndex[U, V]) : Index[U] = {
    if(ci.isUnique) new UniqueIndex(ci)
    else new MultiIndex(ci)
  }

}

trait Index[U] {
  def clear():Unit
  def clear(code:Object):Unit

  def update(v:U, r:Object): Unit
  def get(v : Object) :java.util.List[Object]
}

class MultiIndex [U, V](ci : CacheIndex[U, V]) extends Index[U]{
  val map = new util.HashMap[Object, java.util.List[Object]]()


  override def clear(code: Object): Unit = {
    map.synchronized {
      val i = map.entrySet().iterator()
      while (i.hasNext) {
        val e = i.next()
        val v = e.getValue
        if( v.remove(code) ){
          if(v.isEmpty) i.remove()
        }
      }
    }
  }

  override def clear():Unit = {
    map.synchronized {
      map.clear()
    }
  }

  override def update(v:U, r:Object): Unit = {
    val y = ci.values(v).asInstanceOf[java.util.Collection[Object]]
    if(y != null){
      map.synchronized {
        import scala.jdk.CollectionConverters.*
        for(x <- y.asScala) {
          var z = map.get(x)
          if (z == null) {
            z = new util.ArrayList[Object](1)
            map.put(x, z)
          }
          z.add(r)
        }
      }
    }
  }

  override def get(v : Object) :java.util.List[Object] = {
    val z = map.synchronized { map.get(v) }
    if(z == null) Collections.emptyList() else z
  }
}

class UniqueIndex [U, V](ci : CacheIndex[U, V]) extends Index[U]{
  val map = new util.HashMap[Object, Object]()

  override def clear(code: Object): Unit = {
    map.synchronized {
      val i = map.entrySet().iterator()
      while (i.hasNext) {
        val e = i.next()
        if (Objects.equals(code, e.getValue)) {
          i.remove()
        }
      }
    }
  }

  override def clear():Unit = {
    map.synchronized { map.clear() }
  }

  override def update(v:U, r:Object): Unit = {
    val x = ci.value(v).asInstanceOf[Object]
    if(x != null){
      map.synchronized {
        map.put(x, r)
      }
    }
  }

  override def get(v : Object) :java.util.List[Object] = {
    val z = map.synchronized { map.get(v) }
    if(z == null) Collections.emptyList() else Collections.singletonList(z)
  }

}
