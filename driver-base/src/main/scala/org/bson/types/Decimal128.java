package org.bson.types;

import java.math.BigDecimal;
import java.util.Objects;

public class Decimal128 implements Comparable<Decimal128> {

    private final BigDecimal value;

    public Decimal128(BigDecimal value) {
        this.value = value;
    }

    public BigDecimal bigDecimalValue() {
        return value;
    }

    @Override
    public int compareTo(Decimal128 o) {
        return value.compareTo(o.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Decimal128 that = (Decimal128) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
