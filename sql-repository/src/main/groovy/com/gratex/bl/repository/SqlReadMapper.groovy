package com.gratex.bl.repository

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

import java.util.function.Function

@CompileStatic
class SqlReadMapper implements Function<Object, MapExt> {
    DslObject model

    SqlReadMapper(DslObject model) {
        this.model = model
    }

    @Override
    MapExt apply(Object o) {
        if ( o instanceof MapExt )
            return o

        MapExt.create(model,(Map)o)

    }
}
