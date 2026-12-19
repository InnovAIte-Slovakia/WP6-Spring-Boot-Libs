package com.mongodb.client.model;

import org.bson.conversions.Bson;

public class DeleteManyModel <T> extends WriteModel<T> {

    Bson filter;

    public DeleteManyModel(Bson filter) {
        this.filter = filter;
    }

    public Bson getFilter() {
        return filter;
    }
}
