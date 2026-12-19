package com.mongodb.client.model;

public class InsertOneModel<T>  extends WriteModel<T> {

    final T document;

    public InsertOneModel(final T document){
        this.document = document;
    }

    public T getDocument() {
        return document;
    }
}
