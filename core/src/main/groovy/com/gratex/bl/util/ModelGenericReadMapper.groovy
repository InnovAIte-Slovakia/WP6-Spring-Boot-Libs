package com.gratex.bl.util

import com.gratex.bl.dsl.DslModelItem
import groovy.transform.CompileStatic

@CompileStatic
class ModelGenericReadMapper extends MapTraverse {

    ModelGenericReadMapper() {

        closure(ruleCtx -> {
            Object value = ruleCtx.value
            DslModelItem prop = ruleCtx.meta
            if (prop == null)
                return null

            return ModelUtils.convertByProperty( prop, value, ruleCtx.transactionContext)
        })
    }

}
