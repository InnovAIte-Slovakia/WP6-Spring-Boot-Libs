package com.mongodb.client.model;

import org.bson.conversions.Bson;

public class Field<T> {

    final String field;
    final Bson expression;

    public Field(String asField, Bson switchExpression) {
        this.field = asField;
        this.expression = switchExpression;
    }

    public String getField() {
        return field;
    }

    public Bson getExpression() {
        return expression;
    }
}
