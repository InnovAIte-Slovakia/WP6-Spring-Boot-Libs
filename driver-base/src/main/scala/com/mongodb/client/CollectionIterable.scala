package com.mongodb.client

import com.gratex.*

class CollectionIterable[T >: Null](col:java.util.Collection[T]) extends MongoIterable[T]{

  override def iterator(): MongoCursor[T] ={
    val it = col.iterator()
    new MongoCursor[T]{
      override def hasNext: Boolean = it.hasNext
      override def next(): T = it.next()

      override def close(): Unit = {}
    }
  }

  override def first(): T =  iterator()|{ it =>
    if(it.hasNext) it.next()
    else null
  }
}
