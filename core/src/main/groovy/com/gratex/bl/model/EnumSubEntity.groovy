package com.gratex.bl.model


import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Base entity for enums. adds localized label name to identifier
 */
@Component
@CompileStatic
class EnumSubEntity extends EntityModel {

    @Autowired
    EnumEntity enumEntity

    @Autowired
    SubEntity subEntity

    @Override
    def init() {
        from ( enumEntity.model, subEntity.model, object ([
                parent          : string().parentId().framework()
        ]))
    }
}