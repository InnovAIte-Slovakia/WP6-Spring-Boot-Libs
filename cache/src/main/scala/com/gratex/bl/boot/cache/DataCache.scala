package com.gratex.bl.boot.cache

import com.google.common.cache.{Cache, CacheBuilder}
import org.h2.mvstore.`type`.StringDataType
import org.h2.mvstore.{MVMap, MVStore}

import java.io.File
import scala.collection.mutable

object DataCache{
  def apply(dir: File, itemCount: Int = 100) = new DataCache(dir, itemCount)
}

class DataCache(dir:File, itemCount:Int = 100) extends AutoCloseable{

  val db = {
    dir.mkdirs()
    MVStore.open(new File(dir, "data").getAbsolutePath)
  }

  val store: MVMap[String, Array[Byte]] = db.openMap("cache", new MVMap.Builder[String, Array[Byte]]
      .keyType(StringDataType.INSTANCE).valueType(new ByteDataType)
    )

  val cache = CacheBuilder.newBuilder().maximumSize(itemCount).softValues().recordStats().build().asInstanceOf[Cache[String, Any]]

  def delete(k:String):Unit={
    store.remove(k)
    cache.invalidate(k)
  }

  def delete(f: String => Boolean):Unit={
    val it = store.keyIterator(null)
    val remove = mutable.ArrayBuffer[String]()
    while (it.hasNext){
      val k = it.next()
      if(f(k)) remove += k
    }
    for(k <- remove){
      store.remove(k)
      cache.invalidate(k)
    }
  }

  def put[V](f: V => Array[Byte])(k:String, v:V):Unit={
    val sv = f(v)
    store.put(k, sv)
    cache.invalidate(k)
  }

  def get[V](fd: Array[Byte] => Any, fs: Any => Array[Byte])(stats:DataCacheStats, k:String)(load: => Any) = {
    var o = cache.getIfPresent(k)

    if(o.isInstanceOf[NullValue]){
      val nv = o.asInstanceOf[NullValue]
      if(System.currentTimeMillis() - nv.time() > 60 * 60 * 1000){
        o = null
      }
    }

    if(o.isInstanceOf[NullValue]) None
    else{
      if(o != null){
        stats.hit()
        Some(o.asInstanceOf[V])
      }else {
        stats.miss()
        val buff = store.get(k)
        if (buff != null) {
          val tmp = fd(buff)
          cache.put(k, tmp)
          Some(tmp)
        } else {
          val tmp = load
          if (tmp == null) None
          else {
            stats.inc()
            val dt = fs(tmp)
            store.put(k, dt)
            cache.put(k, tmp)
            Some(tmp)
          }
        }
      }
    }
  }

  def apply[V](fd: Array[Byte] => V, fs: V => Array[Byte])(k:String)(load: => V) = {
    cache.get(k, () => {
      val buff = store.get(k)
      if(buff != null) fd(buff)
      else{
        val tmp = load
        val dt = fs(tmp)
        store.put(k, dt)
        tmp
      }
    }).asInstanceOf[V]
  }

  override def close():Unit={
    try {
      db.close()
    }finally {
      // clean stuff
      def delete(f: File): Unit = {
        if (f.isDirectory) for (i <- f.listFiles()) delete(i)
        f.delete()
      }

      delete(dir)
    }
  }
}
