package com.gratex.bl.meta

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.meta.compiler.MetaPrecompile
import groovy.transform.CompileStatic

@MetaPrecompile
@CompileStatic
class TestEnt extends MapObject {

    BigDecimal niecoNull4

    String name

    BigDecimal niecoNull

    BigDecimal niecoNull3

    Long age

    BigDecimal niecoNull2

    TestEnt(DslObject model) {
        super(model)
    }
}
