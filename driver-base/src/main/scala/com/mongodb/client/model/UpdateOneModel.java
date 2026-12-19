package com.mongodb.client.model;

import org.bson.conversions.Bson;

public class UpdateOneModel<T> extends WriteModel<T> {

    public UpdateOneModel(Bson filter, Bson update){
        this(filter, update, null);
    }

    Bson filter;
    Bson update;
    UpdateOptions options;

    public UpdateOneModel(Bson filter, Bson update, UpdateOptions options) {
        this.filter = filter;
        this.update = update;
        this.options = options;
    }

    public Bson getFilter() {
        return filter;
    }

    public Bson getUpdate() {
        return update;
    }

    public UpdateOptions getOptions() {
        return options;
    }
}
