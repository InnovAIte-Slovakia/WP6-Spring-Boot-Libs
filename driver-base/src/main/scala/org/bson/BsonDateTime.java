package org.bson;

import java.util.Objects;

public class BsonDateTime implements BsonValue, Comparable<BsonDateTime>{

    private final long value;


    public BsonDateTime(final long value) {
        this.value = value;
    }

    @Override
    public int compareTo(final BsonDateTime o) {
        return Long.compare(value, o.value);
    }

    public long getValue(){
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BsonDateTime that = (BsonDateTime) o;
        return value == that.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public BsonDateTime asBsonDateTime() {
        return this;
    }

    @Override
    public String toString() {
        return "BsonDateTime(" + value + ')';
    }
}
