package com.gratex.bl.model

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class WarningModel extends EntityModel {

    @Override
    def init() {
        object([
                id     : objectId().generated().itemId().name('Warning id').description('Warning id'),
                message: string().required().name('Warning message').description('Warning message'),
                hints  : object().additionalProperties().name('Warning free hints')
                        .description('Warning free hints'),
        ]).generateJavaClass(false)
    }
}
