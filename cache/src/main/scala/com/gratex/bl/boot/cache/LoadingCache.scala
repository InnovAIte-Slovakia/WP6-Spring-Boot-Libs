package com.gratex.bl.boot.cache

import com.gratex.bl.interfaces.cache.TaggedEntity

import java.util

class LoadingCache[T](cache: DataCache, prefix:String, tagFn: T => Object, loadFn: Object => T, loadMap: util.Set[Object] => util.Map[Object, T],
                              indexes: Indexes[T])
    extends ItemCache[T](cache, prefix, tagFn, indexes){
  assert(cache != null, "cache is null")

  val dataCacheStats = new DataCacheStats

  def put(k:Object, v:T):Unit = {
    rl.lock()
    try {
      cache.apply(v => deserializeFn(v).asInstanceOf[T], serializeFn)(toKey(k)){
        indexes.update(v, k)
        v
      }
    }finally { rl.unlock() }
  }

  override def apply(k: Object) = {
    rl.lock()
    try {
      cache.apply(v => deserializeFn(v).asInstanceOf[T], serializeFn)(toKey(k)){
        val start = System.currentTimeMillis()
        val v = loadFn(k)
        dataCacheStats.addLoadTime(System.currentTimeMillis() - start)
        indexes.update(v, k)
        v
      }
    }finally { rl.unlock() }
  }

  override def get(k:Object) = {
    rl.lock()
    try {
      val v = cache.get(v => deserializeFn(v), serializeFn)(dataCacheStats, toKey(k)){
        val start = System.currentTimeMillis()
        val v = loadFn(k)
        dataCacheStats.addLoadTime(System.currentTimeMillis() - start)
        indexes.update(v, k)
        if(v == null) NullValue(start) else v
      }
      v match {
        case None => None
        case Some(x) =>
          x match {
            case nv:NullValue => None
            case a => Some(a.asInstanceOf[T])
          }
      }
    }finally { rl.unlock() }
  }

  override def clear(code:Object):Unit = {
    wl.lock()
    try {
      indexes.clear(code)
      cache.delete( toKey(code) )
    } finally {
      wl.unlock()
    }
  }

  override def getWithTag(k:Object) = get(k).map(e => new TaggedEntity(e, tagFn(e)))

  override def apply(codes: util.Set[Object]) = {
    val m = new util.HashMap[Object, T](codes.size())

    rl.lock()
    try {
      import scala.jdk.CollectionConverters.*

      var loaded:Option[util.Map[Object, T]] = None
      for(k <- codes.asScala) {
        val ent = cache.get(v => deserializeFn(v), serializeFn)(dataCacheStats, toKey(k)){
          var e:Option[T] = None
          if(loaded.isEmpty) loaded = Some(loadMap(codes))
          for(i <- loaded.get.asScala){
            if (k == i._1) {
              if (e.isDefined) throw Exceptions.duplicate(k, prefix)
              indexes.update(i._2, i._1)
              e = Some(i._2)
            }else{
              indexes.update(i._2, i._1)
              cache.put(serializeFn)(toKey(i._1), i._2)
            }
          }
          e.orNull
        }

        if(ent.isDefined) m.put(k, ent.get.asInstanceOf[T])
      }
    }finally { rl.unlock() }

    m
  }

}
