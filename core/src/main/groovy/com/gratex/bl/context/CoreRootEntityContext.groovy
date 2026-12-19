package com.gratex.bl.context


import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

@CompileStatic
abstract class CoreRootEntityContext extends CoreEntityContext {
    CoreRootEntityContext() {
        warnings = []
    }


    @Override
    MapExt getParent() {
        return null
    }


}
