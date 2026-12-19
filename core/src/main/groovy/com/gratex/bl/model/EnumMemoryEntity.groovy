package com.gratex.bl.model

import com.gratex.bl.dsl.DslModelItem
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

/**
 * Base entity for enums. adds localized label name to identifier
 */
@Component
@CompileStatic
class EnumMemoryEntity extends EntityModel {

    @Autowired
    EnumEntity enumEntity

    @Override
    def init() {
        enumEntity.model
                .override ( '_revision', (DslModelItem prop) -> prop.required ( false))
    }
}