package com.gratex.bl.context


import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

@CompileStatic
class CoreEventContext extends CoreRootEntityContext{

    MapExt event

    boolean atLeastOneProcessed

    @Override
    MapExt getPatch() {
        return null
    }

}
