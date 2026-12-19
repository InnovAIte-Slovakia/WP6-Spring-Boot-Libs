package com.mongodb.client.model;

public class ReplaceOptions {

    boolean upsert = false;

    public ReplaceOptions upsert(boolean p) {
        this.upsert = p;
        return this;
    }

    public boolean isUpsert() {
        return upsert;
    }
}
