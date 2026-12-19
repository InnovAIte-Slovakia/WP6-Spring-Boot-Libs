package com.gratex.bl.database;

import groovy.lang.Tuple2;

import java.util.ArrayList;
import java.util.List;

public class AbstractPathInfo implements PathInfo{

    @Override
    public Type getType(List<String> paths, boolean exception) {
        return getType(paths);
    }

    @Override
    public boolean isArray(List<String> paths) {
        return false;
    }

    @Override
    public String localized(List<String> paths) {
        return null;
    }

    @Override
    public boolean isSubCollection(List<String> paths) {
        return false;
    }

    @Override
    public Tuple2<String, String> getSubCollection(List<String> paths) {
        return null;
    }

    @Override
    public boolean isReference(List<String> paths) {
        return false;
    }

    @Override
    public PathInfo getModelPathInfo(List<String> paths) {
        return null;
    }

    @Override
    public Tuple2<String, String> getReference(List<String> paths) {
        return null;
    }

    @Override
    public String getEntityId() {
        return null;
    }

    @Override
    public PathInfo.Type getType(List<String> paths) {
        return null;
    }

    @Override
    public List<String> mapColumn(String columnName) {
        return new ArrayList<String>(){{
            add(columnName);
        }};
    }

    @Override
    public String getSchema() {
        return null;
    }

    @Override
    public boolean isDiacriticRemoved(List<String> paths) {
        return false;
    }

}
