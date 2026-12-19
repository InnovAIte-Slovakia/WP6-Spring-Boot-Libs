package com.gratex.bl.boot.cache

import org.h2.mvstore.WriteBuffer
import org.h2.mvstore.`type`.DataType

import java.nio.ByteBuffer

class ByteDataType extends DataType[Array[Byte]]{

  override def compare(a: Array[Byte], b: Array[Byte]): Int = 0

  override def getMemory(obj: Array[Byte]): Int = {
    obj match {
      case a:Array[Byte] => 4 + a.length
    }
  }

  override def write(buff: WriteBuffer, obj: Array[Byte]): Unit = {
    obj match {
      case a:Array[Byte] =>
        buff.putInt(a.length)
        buff.put(a)
    }
  }

//  override def write(buff: WriteBuffer, obj: Array[Array[Byte]], len: Int): Unit = {
//    for(i <- 0 until len) write(buff, obj(i))
//  }

  override def read(buff: ByteBuffer): Array[Byte] = {
    val len = buff.getInt
    val b = new Array[Byte](len)
    buff.get(b)
    b
  }

//  override def read(buff: ByteBuffer, obj: Array[Array[Byte]], len: Int, key: Boolean): Unit = {
//    for(i <- 0 until len) obj(i) = read(buff)
//  }

  override def binarySearch(key: Array[Byte], storage: Any, size: Int, initialGuess: Int): Int = 0

  override def isMemoryEstimationAllowed: Boolean = true

  override def write(buff: WriteBuffer, storage: Any, len: Int): Unit = {
    val obj = storage match {
      case a : Array[Array[Byte]] => a
    }
    for(i <- 0 until len) write(buff, obj(i))
  }

  override def read(buff: ByteBuffer, storage: Any, len: Int): Unit = {
    val obj = storage match {
      case a : Array[Array[Byte]] => a
    }
    for(i <- 0 until len) obj(i) = read(buff)
  }

  override def createStorage(size: Int): Array[Array[Byte]] = {
    new Array[Array[Byte]](size)
  }
}
