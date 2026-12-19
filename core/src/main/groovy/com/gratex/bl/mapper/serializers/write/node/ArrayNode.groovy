package com.gratex.bl.mapper.serializers.write.node

import groovy.transform.CompileStatic

@CompileStatic
class ArrayNode extends AbstractNode {
    private final List<Object> array = new ArrayList<Object>()

    ArrayNode(AbstractNode parent) {
        super(parent, 1)
    }

    @Override void set(Object value) {
        array.add(value)
    }

    @Override List<Object> get() {
        return array
    }
}

