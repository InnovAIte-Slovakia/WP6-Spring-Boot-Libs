package org.bson;

import java.util.Objects;

public class BsonBoolean implements BsonValue, Comparable<BsonBoolean>{

    private final boolean value;

    public BsonBoolean(boolean value) {
        this.value = value;
    }

    public boolean getValue(){
        return value;
    }

    @Override
    public int compareTo(BsonBoolean o) {
        return Boolean.compare(value, o.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BsonBoolean that = (BsonBoolean) o;
        return value == that.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public BsonBoolean asBsonBoolean() {
        return this;
    }

    @Override
    public String toString() {
        return "BsonBoolean(" + value + ')';
    }
}
