package org.bson;

public interface BsonValue{

    default BsonDocument asDocument() {
        throw new UnsupportedOperationException();
    }

    default BsonString asString() {
        throw new UnsupportedOperationException();
    }

    default BsonArray asBsonArray() {
        throw new UnsupportedOperationException();
    }

    default BsonBoolean asBsonBoolean() {
        throw new UnsupportedOperationException();
    }

    default BsonDateTime asBsonDateTime() {
        throw new UnsupportedOperationException();
    }


    default BsonDecimal128 asBsonDecimal128() {
        throw new UnsupportedOperationException();
    }

    default BsonInt32 asBsonInt32() {
        throw new UnsupportedOperationException();
    }

    default BsonInt64 asBsonInt64() {
        throw new UnsupportedOperationException();
    }

    default boolean isInt32(){
    return false;
    }

    default BsonInt32 asInt32(){
    throw new UnsupportedOperationException();
    }
}
