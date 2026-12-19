package com.gratex.bl.dsl

import com.gratex.bl.interfaces.EntityContext
import groovy.transform.CompileStatic

import java.util.function.Function

@CompileStatic
class DslResponseAction extends DslAction {

    Function<EntityContext,Map> response

    DslAction response(Function<EntityContext, Map> function) {
        response = function
        return this
    }

    @Override
    Map saveModel() {

        Map map = super.saveModel()
        map.put('response', response)

        return map
    }

    @Override
    DslResponseAction copy(DslCopyFlag[] flags) {
        DslResponseAction result = new DslResponseAction()
        flags = defaultCopyFlags(flags)
        mergeTo(result,flags)
        result.response = this.response

        return result
    }
}
