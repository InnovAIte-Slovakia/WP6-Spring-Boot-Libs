package com.gratex.bl.boot.cache

import com.esotericsoftware.kryo.Kryo
import com.esotericsoftware.kryo.io.{Input, Output}
import com.esotericsoftware.kryo.util.Pool
import com.gratex.bl.`object`.ListExt
import com.gratex.bl.cache.kryoserializers.*
import com.gratex.bl.interfaces.cache.TaggedEntity

import java.time.*
import java.util
import java.util.concurrent.locks.ReentrantReadWriteLock

object ItemCache{

  val pool = new Pool[Kryo](true, true, 8) {
    override def create(): Kryo = {
      val k = new Kryo()
      k.setRegistrationRequired(false)
      UnmodifiableCollectionsSerializer.registerSerializers(k)
      k.register(classOf[ListExt[_]], new ListExtSerializer)
//      k.register(classOf[ZonedDateTime], new JodaDateTimeSerializer)
//      k.register(classOf[LocalTime], new JodaLocalTimeSerializer)
//      k.register(classOf[LocalDate], new JodaLocalDateSerializer)
//      k.register(classOf[LocalDateTime], new JodaLocalDateTimeSerializer)
//      k.register(classOf[OffsetDateTime], new JodaIntervalSerializer)
//      k.register(classOf[Duration], new JodaDurationSerializer)
      k
    }
  }

  def apply(f: Kryo => Any) = {
    val k = pool.obtain()
    try{
      f(k)
    }finally {
      pool.free(k)
    }
  }

}

abstract class ItemCache[T](cache: DataCache, prefix:String, tagFn: T => Object, val indexes: Indexes[T]){
  if(prefix.contains(":")) throw new RuntimeException("prefix["+prefix+"] can't contains ':'")

  val (rl, wl) = {
    val rw = new ReentrantReadWriteLock()
    (rw.readLock(), rw.writeLock())
  }

  def toKey(k:Object) = prefix+":"+k

  def get(k:Object) : Option[T]

  def getWithTag(k:Object): Option[TaggedEntity[T]]

  def apply(k:Object): T

  def apply(k:util.Set[Object]):util.Map[Object, T]

  def tagged(k:Object):TaggedEntity[T] = {
    val e = apply(k)
    new TaggedEntity(e, tagFn(e))
  }

  def doClear():Unit={
    cache.delete(_.startsWith(prefix))
  }

  def clear(code:Object):Unit = {
    clear()
  }

  def clear():Unit={
    wl.lock()
    try {
      indexes.clear()
      doClear()
    }finally { wl.unlock() }
  }

  def deserializeFn(data: Array[Byte]) = new Input(data)| { in =>
    ItemCache { k => k.readClassAndObject(in) }
  }

  def serializeFn(data: Any) = new Output(1024, -1)| { out =>
    ItemCache { k => k.writeClassAndObject(out, data) }
    out.toBytes
  }

}
