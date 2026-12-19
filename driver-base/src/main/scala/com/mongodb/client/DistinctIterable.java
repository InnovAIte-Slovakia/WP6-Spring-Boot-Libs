package com.mongodb.client;

import com.mongodb.client.model.Collation;

public interface DistinctIterable<TResult> extends MongoIterable<TResult> {

    DistinctIterable<TResult> collation(Collation collation);

}
