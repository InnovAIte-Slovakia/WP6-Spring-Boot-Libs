package com.gratex.bl.model


import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

/**
 * Base entity for enums. adds localized label name to identifier
 */
@Component
@CompileStatic
class VersionedEnumSubEntity extends EntityModel {

    @Autowired
    EnumSubEntity enumSubEntity

    @Autowired
    VersionIntervalDate versionIntervalDate

    @Override
    def init() {
        enumSubEntity.model.extend([
                effective          : versionIntervalDate.model
        ])
    }
}