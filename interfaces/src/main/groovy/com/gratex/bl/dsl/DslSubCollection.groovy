package com.gratex.bl.dsl

import groovy.transform.CompileStatic

@CompileStatic
class DslSubCollection {
    boolean lazyLoad
    boolean view
    String name
    boolean global
    boolean fullPathName

    Map < String, String > columnNames = [:]

    DslSubCollection(String name ){
        this.name = name
    }

    DslSubCollection lazyLoad(boolean value=true) {
        this.lazyLoad = value
        return this
    }

    DslSubCollection global(boolean value=true) {
        this.global = value
        return this
    }

    DslSubCollection view(boolean value=true) {
        this.view = value
        return this
    }

    DslSubCollection fullPathName(boolean value=true) {
        this.fullPathName = value
        return this
    }

    Map saveModel() {
        Map result = [:]
        if ( name != null )
            result.name = name
        if ( global )
            result.global = global
        if ( lazyLoad )
            result.lazyLoad = lazyLoad
        if ( view )
            result.view = view
        if ( fullPathName )
            result.fullPathName = fullPathName

        return result
    }
    DslSubCollection copy() {
        DslSubCollection result = new DslSubCollection( this.name )

        result.global = this.global
        result.lazyLoad = this.lazyLoad
        result.view = this.view
        result.fullPathName = this.fullPathName
        return result
    }

}
