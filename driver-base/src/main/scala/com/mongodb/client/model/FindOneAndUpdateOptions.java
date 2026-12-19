package com.mongodb.client.model;

public class FindOneAndUpdateOptions {

    boolean upsert = false;

    public FindOneAndUpdateOptions upsert(boolean p) {
        this.upsert = p;
        return this;
    }

    private ReturnDocument returnDocument = ReturnDocument.BEFORE;

    public FindOneAndUpdateOptions returnDocument(ReturnDocument p) {
        this.returnDocument = p;
        return this;
    }

    public boolean isUpsert() {
        return upsert;
    }

    public ReturnDocument getReturnDocument() {
        return returnDocument;
    }
}
