package org.bson;

import org.bson.types.Decimal128;

import java.math.BigDecimal;
import java.util.Objects;

public class BsonDecimal128 implements BsonNumber, Comparable<BsonDecimal128> {
    private final BigDecimal value;

    public BsonDecimal128(BigDecimal value) {
        this.value = value;
    }

    public Decimal128 getValue(){
        return new Decimal128(value);
    }

    @Override
    public int compareTo(BsonDecimal128 o) {
        return value.compareTo(o.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BsonDecimal128 that = (BsonDecimal128) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public BsonDecimal128 asBsonDecimal128() {
        return this;
    }

    @Override
    public int intValue() {
        return value.intValue();
    }

    @Override
    public long longValue() {
        return value.longValue();
    }

    @Override
    public double doubleValue() {
        return value.doubleValue();
    }

    @Override
    public Decimal128 decimal128Value() {
        return new Decimal128(value);
    }

    public BigDecimal bigDecimalValue(){
        return value;
    }

    @Override
    public String toString() {
        return "BsonDecimal128(" + value + ')';
    }
}
