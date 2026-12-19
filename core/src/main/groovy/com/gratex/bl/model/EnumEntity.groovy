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
class EnumEntity extends EntityModel {

    @Autowired
    CoreEntity coreEntity

    @Override
    def init() {
        from ( coreEntity.model, object([
                name          : string().required().localized().resolve()
                        .name("Name")
                        .description("Display name of code table row")

        ]))
    }
}