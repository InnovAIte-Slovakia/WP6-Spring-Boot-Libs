package com.mongodb.client;

import com.mongodb.client.model.Collation;

public interface AggregateIterable<TResult> extends MongoIterable<TResult> {

    AggregateIterable<TResult> allowDiskUse(Boolean allowDiskUse);

    AggregateIterable<TResult> collation(Collation collation);

    AggregateIterable<TResult> comment(String comment);
}
