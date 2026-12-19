package org.bson;

import java.util.Objects;

public class BsonString implements BsonValue, Comparable<BsonString> {

    private final String value;

    public BsonString(String value) {
        this.value = value;
    }

    public String getValue(){
        return value;
    }

    @Override
    public int compareTo(final BsonString o) {
        return value.compareTo(o.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BsonString that = (BsonString) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public BsonString asString() {
        return this;
    }

    @Override
    public String toString() {
        return "BsonString(" + value  + ')';
    }
}
