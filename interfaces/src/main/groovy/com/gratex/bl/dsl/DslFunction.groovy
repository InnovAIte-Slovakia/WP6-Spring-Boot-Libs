package com.gratex.bl.dsl


import groovy.transform.CompileStatic

/**
 * Object type. Object contains named properties
 */
@CompileStatic
class DslFunction {
    static final int DEFAULT_PRIORITY = 100

    String name
    String description
    String reference
    int priority = DEFAULT_PRIORITY

    DslFunction name(String name) {
        this.name = name
        return this
    }

    DslFunction description(String description) {
        this.description = description
        return this
    }

    DslFunction reference(String reference) {
        this.reference = reference
        return this
    }

    DslFunction priority(int priority) {
        this.priority = priority
        return this
    }

    Map saveModel() {
        Map result = [:]
        if ( name != null )
            result.name = name
        if ( description != null )
            result.description = description
        if ( reference != null )
            result.reference = reference
        if ( priority != DEFAULT_PRIORITY )
            result.priority = priority

        return result
    }
}