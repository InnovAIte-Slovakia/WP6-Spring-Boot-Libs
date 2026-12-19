package com.gratex.bl.mapper.serializers.write.node

import groovy.transform.CompileStatic
import org.bson.Document

@CompileStatic
class ObjectNode extends AbstractNode {
    private final Document object

    ObjectNode(AbstractNode parent) {
        super(parent, 2)
        object = new Document()
    }

    @Override void set(Object value) {
        object.put(getCurrentName(), value)
    }

    @Override Document get() {
        return object
    }
}