package com.gratex.bl.boot.cache;

import java.io.Serializable;

public class NullValue implements Serializable {

    public NullValue() {
    }

    private long time;

    public NullValue(long time) {
        this.time = time;
    }

    public long time() {
        return time;
    }


}
