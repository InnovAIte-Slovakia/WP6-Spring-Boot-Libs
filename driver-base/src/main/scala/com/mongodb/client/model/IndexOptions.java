package com.mongodb.client.model;

import org.bson.BsonDocument;

import java.util.concurrent.TimeUnit;

public class IndexOptions {

    public IndexOptions background(boolean background){
        return this;
    }

    String name;

    public IndexOptions name(String p) {
        name = p;
        return this;
    }

    public String getName() {
        return name;
    }

    boolean unique = false;

    public boolean isUnique() {
        return unique;
    }

    public IndexOptions unique(boolean p) {
        this.unique = p;
        return this;
    }

    Integer version;

    public Integer getTextVersion() {
        return version;
    }

    public IndexOptions textVersion(Integer version){
        this.version = version;
        return this;
    }

    BsonDocument filter;
    
    public BsonDocument filter() {
        return filter;
    }
    
    public IndexOptions partialFilterExpression(BsonDocument p) {
        this.filter = p;
        return this;
    }

    public IndexOptions expireAfter(int v, TimeUnit u) {
        return this;
    }
    
    String collate;

    public IndexOptions unaccent(){
        setCollate("accent_insensitive");
        return this;
    }

    public String getCollate() {
        return collate;
    }

    public void setCollate(String collate) {
        this.collate = collate;
    }
}
