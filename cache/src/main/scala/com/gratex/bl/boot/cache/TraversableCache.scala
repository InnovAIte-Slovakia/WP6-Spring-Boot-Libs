package com.gratex.bl.boot.cache

import com.gratex.bl.interfaces.cache.TaggedEntity
import com.gratex.bl.utils.Traversable as Traverse

import java.security.MessageDigest
import java.util
import java.util.Base64
import java.util.concurrent.atomic.AtomicInteger
import java.util.function.Consumer
import scala.collection.mutable

class TraversableCache[T](cache: DataCache, prefix:String, tagFn: T => Object, keyFn: T => Object, loadAll: Traverse[T], indexes: Indexes[T])
    extends ItemCache[T](cache, prefix, tagFn, indexes) with Traverse[T]{

  def doLoadKeys() = cache(v => deserializeFn(v).asInstanceOf[Array[Object]], serializeFn)(toKey(""))(load())
  private def doLoad(k:Object) = cache(v => deserializeFn(v).asInstanceOf[T], serializeFn)(toKey(k))(load(k))

  val dataCacheStats = new FullDataCacheStats()

  override def get(k:Object) = {
    dataCacheStats.hit()

    rl.lock()
    try {
      val keys = doLoadKeys()
      if(keys.contains(k)) Some(doLoad(k))
      else None
    }finally { rl.unlock() }
  }

  override def getWithTag(k:Object) = get(k).map(e => new TaggedEntity(e, tagFn(e)))

  @volatile
  var currentTag:String = ""

  def tag():String = {
    rl.lock()
    try {
      var t = currentTag
      if(t.isEmpty){
        val md = MessageDigest.getInstance("SHA-512")
        for(k <- doLoadKeys()) md.update(tagFn(doLoad(k)).toString.getBytes("UTF-8"))
        t = Base64.getEncoder.encodeToString(md.digest())
        currentTag = t
      }
      t
    }finally { rl.unlock() }
  }

  override def apply(k:Object) = {
    rl.lock()
    try { doLoad(k)
    }finally { rl.unlock() }
  }

  override def apply(codes: util.Set[Object]) = {
    val m = new util.HashMap[Object, T](codes.size())

    rl.lock()
    try {
      val keys = doLoadKeys()
      for (k <- keys if codes.contains(k)) m.put(k, doLoad(k))
    }finally { rl.unlock() }

    m
  }

  override def forEach(f: Consumer[_ >: T]):Unit={
    rl.lock()
    try {
      val keys = doLoadKeys()
      for (k <- keys) f.accept(doLoad(k))
    }finally { rl.unlock() }
  }

  def load(id:Object) = {
    val l = mutable.ArrayBuffer[Object]()
    var e:Option[T] = None
    val start = System.currentTimeMillis()
    loadAll.forEach((i: T) => {
      val k = keyFn(i)
      indexes.update(i, k)
      if (k == id) {
        if (e.isDefined) throw Exceptions.duplicate(id, prefix)
        e = Some(i)
      }else cache.put(serializeFn)(toKey(k), i)
      l += k
    })
    dataCacheStats.addLoadTime(System.currentTimeMillis() - start)
    cache.put(serializeFn)(toKey(""), l.toArray)
    if(e.isEmpty) throw Exceptions.missing(id, prefix)
    e.get
  }

  def load():Array[Object] = {
    val l = mutable.ArrayBuffer[Object]()
    val start = System.currentTimeMillis()
    loadAll.forEach((i: T) => {
      val k = keyFn(i)
      indexes.update(i, k)
      cache.put(serializeFn)(toKey(k), i)
      l += k
    })
    dataCacheStats.addLoadTime(System.currentTimeMillis() - start)
    dataCacheStats.size(l.size)
    l.toArray
  }

  override def doClear():Unit={
    dataCacheStats.reset()

    super.doClear()
    currentTag = ""
  }

}