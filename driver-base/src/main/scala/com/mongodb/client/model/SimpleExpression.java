package com.mongodb.client.model;

import org.bson.BsonDocument;
import org.bson.BsonValue;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.conversions.Bson;

import java.util.Objects;

public class SimpleExpression<TExpression> implements Bson {

    private final String name;
    private final TExpression expression;

    SimpleExpression(final String name, final TExpression expression) {
        this.name = name;
        this.expression = expression;
    }

    @Override
    public <TDocument> BsonDocument toBsonDocument(final Class<TDocument> documentClass, final CodecRegistry codecRegistry) {
        BsonDocument doc = new BsonDocument();
        doc.put(name, (BsonValue)expression);
        return doc;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SimpleExpression<?> that = (SimpleExpression<?>) o;

        if (!Objects.equals(name, that.name)) {
            return false;
        }
        return Objects.equals(expression, that.expression);
    }

    @Override
    public int hashCode() {
        int result = name != null ? name.hashCode() : 0;
        result = 31 * result + (expression != null ? expression.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "Expression{"
                + "name='" + name + '\''
                + ", expression=" + expression
                + '}';
    }

}
