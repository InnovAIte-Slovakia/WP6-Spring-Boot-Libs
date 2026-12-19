package com.gratex.bl.mapper.serializers.write.node

import com.fasterxml.jackson.core.JsonStreamContext
import groovy.transform.CompileStatic

@CompileStatic
abstract class AbstractNode extends JsonStreamContext {
    private final AbstractNode parent
    private String name

    AbstractNode(AbstractNode parent, int contextType) {
        this.parent = parent
        _type = contextType
        _index = -1
    }

    @Override
    AbstractNode getParent() {
        return parent
    }

    void setName(String name) {
        this.name = name
    }

    @Override
    String getCurrentName() {
        return name
    }

    abstract void set(Object value)

    abstract Object get()
}