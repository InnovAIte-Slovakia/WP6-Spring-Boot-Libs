package com.gratex.bl.service


import com.gratex.bl.context.CoreRootEntityContext
import com.gratex.bl.interfaces.service.CreateOptions
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

@CompileStatic
class CreateContext extends CoreRootEntityContext{
    /**
     * input from web service in form of patch
     */
    MapExt request

    Map patch

    @Override
    boolean isNew() {
        return true
    }

    @Override
    CreateOptions getOptions() {
        return (CreateOptions)super.options
    }

}
