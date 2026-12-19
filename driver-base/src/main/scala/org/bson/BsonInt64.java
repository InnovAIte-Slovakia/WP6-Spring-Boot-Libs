package org.bson;

import org.bson.types.Decimal128;

import java.math.BigDecimal;
import java.util.Objects;

public class BsonInt64 implements BsonNumber, Comparable<BsonInt64> {

    private final long value;

    public BsonInt64(long value) {
        this.value = value;
    }

    public long getValue(){
        return value;
    }

    @Override
    public int compareTo(final BsonInt64 o) {
        return Long.compare(value, o.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BsonInt64 bsonInt64 = (BsonInt64) o;
        return value == bsonInt64.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public BsonInt64 asBsonInt64() {
        return this;
    }

    @Override
    public int intValue() {
        return (int) value;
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
    public String toString() {
        return "BsonInt64(" + value + ')';
    }
}
