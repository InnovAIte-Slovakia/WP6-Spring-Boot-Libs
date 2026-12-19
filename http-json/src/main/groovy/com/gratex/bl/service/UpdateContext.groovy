package com.gratex.bl.service


import com.gratex.bl.context.CoreRootEntityContext
import com.gratex.bl.interfaces.service.UpdateOptions
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

@CompileStatic
class UpdateContext extends CoreRootEntityContext {

    /**
     * input from web service in form of patch
     */
    Map patch

    MapExt request

    @Override
    boolean isNew() {
        return false
    }

    @Override
    UpdateOptions getOptions() {
        return (UpdateOptions)super.options
    }
}
