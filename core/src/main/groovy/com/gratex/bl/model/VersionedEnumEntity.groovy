package com.gratex.bl.model


import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.object

/**
 * Base entity for enums. adds localized label name to identifier
 */
@Component
@CompileStatic
class VersionedEnumEntity extends EntityModel {

    @Autowired
    EnumEntity enumEntity

    @Autowired
    VersionIntervalDate versionIntervalDate

    @Override
    def init() {
        from ( enumEntity.model, object ([
                effective          : versionIntervalDate.model
        ] ))
    }
}