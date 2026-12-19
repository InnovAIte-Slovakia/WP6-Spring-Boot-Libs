package org.bson;

import org.bson.types.Decimal128;

import java.math.BigDecimal;
import java.util.Objects;

public class BsonInt32 implements BsonNumber, Comparable<BsonInt32> {

    private final int value;

    public BsonInt32(int value) {
        this.value = value;
    }

    public int getValue(){
        return value;
    }

    @Override
    public int compareTo(final BsonInt32 o) {
        return Integer.compare(value, o.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BsonInt32 bsonInt32 = (BsonInt32) o;
        return value == bsonInt32.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public BsonInt32 asBsonInt32() {
        return this;
    }

    @Override
    public int intValue() {
        return value;
    }

    @Override
    public long longValue() {
        return value;
    }

    @Override
    public double doubleValue() {
        return value;
    }

    @Override
    public Decimal128 decimal128Value() {
        return new Decimal128(new BigDecimal(value));
    }

    @Override
    public boolean isInt32() {
        return true;
    }

    @Override
    public BsonInt32 asInt32() {
        return this;
    }

    @Override
    public String toString() {
        return "BsonInt32(" + value + ')';
    }
}
