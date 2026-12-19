package com.mongodb.client

import com.mongodb.client.model.Collation
import org.bson.Document

import java.lang

abstract class AbstractAggregateIterable extends AggregateIterable[Document]{

  override def allowDiskUse(allowDiskUse: lang.Boolean): AggregateIterable[Document] = this
  override def collation(collation: Collation): AggregateIterable[Document] = this
  override def comment(comment: String): AggregateIterable[Document] = this

  override def first(): Document = {
    import com.gratex.*

    iterator() | { i =>
      if (i.hasNext) i.next()
      else null
    }
  }

}
