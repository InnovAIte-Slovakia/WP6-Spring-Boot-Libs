package com.gratex.bl.service


import com.gratex.bl.context.CoreRootEntityContext
import com.gratex.bl.interfaces.service.DeleteOptions
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

@CompileStatic
class DeleteContext extends CoreRootEntityContext{

    @Override
    boolean isDelete() {
        return true
    }

    @Override
    MapExt getPatch() {
        return null
    }

    @Override
    DeleteOptions getOptions() {
        return (DeleteOptions)super.options
    }

}
