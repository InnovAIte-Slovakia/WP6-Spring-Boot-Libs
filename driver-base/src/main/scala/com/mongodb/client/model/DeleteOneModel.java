package com.mongodb.client.model;

import org.bson.conversions.Bson;

public class DeleteOneModel<T> extends WriteModel<T> {

    Bson filter;

    public DeleteOneModel(Bson filter) {
        this.filter = filter;
    }

    public Bson getFilter() {
        return filter;
    }
}
