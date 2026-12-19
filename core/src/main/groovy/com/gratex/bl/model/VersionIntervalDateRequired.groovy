package com.gratex.bl.model

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.date
import static com.gratex.bl.dsl.DslFactory.object

/**
 * Base entity for enums. adds localized label name to identifier
 */
@Component
@CompileStatic
class VersionIntervalDateRequired extends EntityModel {

    @Override
    def init() {
        object([
                from: date().name("Version start date")
                        .description("Start date of version validity").required(),
                to  : date().name("Version end date")
                        .description("End date of version validity").required()
        ]).versionInterval().generateJavaClass(false)
                .name("Version period")
                .description("Date interval of version validity").required()
    }
}