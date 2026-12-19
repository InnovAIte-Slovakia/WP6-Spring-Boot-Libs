package com.gratex.rqlAntlr.mongo;

import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class Lookup {

    final String name;
    final Document query;
    final Document sort;
    List<String> select;
    final boolean innerJoin;

    public Lookup(String name, Document query, Document sort, boolean innerJoin) {  //, List<String> select
        this.name = name;
        this.query = query;
        this.sort = sort;
        this.select = new ArrayList<>();
        this.innerJoin = innerJoin;
    }

    public String getName() {
        return name;
    }

    public Document getQuery() {
        return query;
    }

    public Document getSort() {
        return sort;
    }

    public List<String> getSelect() {
        return select;
    }

    public boolean isInnerJoin() {
        return innerJoin;
    }

    String cls;
    String id;

    public void set(String cls, String id) {
        this.cls = cls;
        this.id = id;
    }

    public String getCollection() {
        return cls;
    }

    public String getId() {
        return id;
    }
}
