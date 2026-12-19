package com.gratex.bl.utils.filters;

import java.util.function.Predicate;

public class FilterCnd {

    private final String field;
    private final String value;
    private final Predicate<Object> predicate;

    public FilterCnd(String field, String value, Predicate<Object> predicate) {
        this.field = field;
        this.value = value;
        this.predicate = predicate;
    }

    public String getField() {
        return field;
    }

    public String getValue() {
        return value;
    }

    public boolean valid(String id){
        if(field == null || id == null || value == null){
            return false;
        }
        return field.equals(id);
    }

    public Predicate<Object> getPredicate() {
        return predicate;
    }
}
