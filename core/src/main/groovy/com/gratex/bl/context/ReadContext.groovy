// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.context


import com.gratex.bl.interfaces.service.GetOptions
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

@CompileStatic
class ReadContext extends CoreRootEntityContext{

    @Override
    MapExt getOriginal() {
        return entity
    }

    @Override
    Object getOriginalValue() {
        return entity
    }

    @Override
    MapExt getPatch() {
        return null
    }

    @Override
    GetOptions getOptions() {
        return (GetOptions)super.options
    }

}
