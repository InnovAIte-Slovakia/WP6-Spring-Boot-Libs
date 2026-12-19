package com.mongodb.client;

import com.gratex.bl.database.SqlFindIterable;
import com.mongodb.client.model.Collation;
import org.bson.conversions.Bson;

public interface FindIterable<TResult> extends MongoIterable<TResult> , SqlFindIterable<FindIterable<TResult>> {

    FindIterable<TResult> comment(String comment);

    FindIterable<TResult> projection(Bson projection);

    FindIterable<TResult> collation(Collation collation);

    FindIterable<TResult> modifiers(Bson modifiers);

    FindIterable<TResult> sort(Bson sort);

    FindIterable<TResult> limit(int limit);

    FindIterable<TResult> skip(int skip);

    FindIterable<TResult> hint(Bson hint);
}
