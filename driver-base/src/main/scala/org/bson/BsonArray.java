package org.bson;

import java.util.ArrayList;
import java.util.Collection;

public class BsonArray extends ArrayList<BsonValue> implements BsonValue{

    public BsonArray(int initialCapacity) {
        super(initialCapacity);
    }

    public BsonArray() {
    }

    public BsonArray(Collection<? extends BsonValue> c) {
        super(c);
    }

    @Override
    public BsonArray asBsonArray() {
        return this;
    }
}
