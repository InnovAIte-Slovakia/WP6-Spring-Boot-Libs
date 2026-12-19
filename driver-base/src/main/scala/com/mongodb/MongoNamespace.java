package com.mongodb;

import java.util.Objects;

public class MongoNamespace {

    final String databaseName;
    final String collectionName;

    public MongoNamespace(String databaseName, String collectionName) {
        this.databaseName = databaseName;
        this.collectionName = collectionName;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public String getDatabaseName() {
        return collectionName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MongoNamespace that = (MongoNamespace) o;
        return Objects.equals(databaseName, that.databaseName) &&
                Objects.equals(collectionName, that.collectionName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(databaseName, collectionName);
    }
}
