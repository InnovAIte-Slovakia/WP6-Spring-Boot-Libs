package com.gratex.bl.mapper.serializers.write.node

import groovy.transform.CompileStatic

@CompileStatic
class RootValueNode extends AbstractNode {
    private final Object rootValue

    RootValueNode(Object rootValue) {
        super(null, 0)
        this.rootValue = rootValue
    }

    @Override void set(Object value) {
        throw new IllegalStateException()
    }

    @Override Object get() {
        return rootValue
    }
}
