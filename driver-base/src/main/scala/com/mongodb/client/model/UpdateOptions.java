package com.mongodb.client.model;

import org.bson.conversions.Bson;

import java.util.List;

public class UpdateOptions {

    List<? extends Bson> arrayFilters = null;

    public List<? extends Bson> getArrayFilters() {
        return arrayFilters;
    }

    public UpdateOptions arrayFilters(List<? extends Bson> arrayFilters) {
        this.arrayFilters = arrayFilters;
        return this;
    }

    boolean upsert = false;

    public UpdateOptions upsert(boolean p) {
        upsert = p;
        return this;
    }

    public boolean isUpsert() {
        return upsert;
    }
}
