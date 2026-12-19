package org.bson;

import org.bson.types.Decimal128;

public interface BsonNumber extends BsonValue {

    int intValue();
    long longValue();
    double doubleValue();
    Decimal128 decimal128Value();

}
