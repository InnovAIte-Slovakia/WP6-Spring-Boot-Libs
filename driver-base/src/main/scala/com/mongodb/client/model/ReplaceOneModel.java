package com.mongodb.client.model;

import org.bson.conversions.Bson;

public class ReplaceOneModel<T> extends WriteModel<T> {

    final Bson filter;
    final T replacement;
    final UpdateOptions options;

    public ReplaceOneModel(Bson filter, T replacement, UpdateOptions options) {
        this.filter = filter;
        this.replacement = replacement;
        this.options = options;
    }

    public Bson getFilter() {
        return filter;
    }

    public T getReplacement() {
        return replacement;
    }

    public UpdateOptions getOptions() {
        return options;
    }
}
