package com.gratex.bl.model


import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Base class
 */
@Component
@CompileStatic
class UserRole extends EntityModel {

    @Autowired
    EnumEntity enumEntity

    @Override
    def init() {

        from(enumEntity.model, object([
                activities      : array( string())
                     ]))

    }

}
