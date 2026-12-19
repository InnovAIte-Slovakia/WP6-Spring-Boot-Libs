package com.gratex.bl.model

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.object

/**
 * Base entity identified by common named identifier code
 */
@Component
@CompileStatic
class EntityMeta extends EntityModel {

    @Override
    def init() {
        object([
                _meta: object(null).additionalProperties().calculated().framework()
                    .name('Meta data')
                    .description('Entity free metadata')
        ])
    }
}