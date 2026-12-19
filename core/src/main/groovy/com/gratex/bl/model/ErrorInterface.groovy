package com.gratex.bl.model


import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.object

@Component
@CompileStatic
class ErrorInterface extends EntityModel {

    @Autowired
    ErrorModel errorModel

    @Override
    def init() {
        object([
                _error   : errorModel.model
        ])
    }
}
