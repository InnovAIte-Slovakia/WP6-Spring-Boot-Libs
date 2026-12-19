package com.gratex.bl.model


import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Base entity identified by common named identifier code
 */
@CompileStatic
@Component
class CoreEntity extends EntityModel {

    @Autowired
    Entity entity

    @Override
    def init() {

        from(entity.model, object([
                code: string().required().entityId().calculated().createIndex(true)
                            .name("Entity Id")
                            .description("Unique entity identifier (primary key)")

        ]))
    }
}