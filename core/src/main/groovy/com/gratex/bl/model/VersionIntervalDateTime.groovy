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
class VersionIntervalDateTime extends EntityModel {

    @Override
    def init() {
        object([
                from: date().name("Version start date time")
                        .description("Start date time of version validity"),
                to  : date().name("Version end date time")
                        .description("End date time of version validity")
        ]).versionInterval()
                .name("Version period")
                .description("Date time interval of version validity")
    }
}