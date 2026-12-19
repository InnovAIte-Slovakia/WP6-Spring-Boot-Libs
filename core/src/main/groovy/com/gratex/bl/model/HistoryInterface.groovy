package com.gratex.bl.model


import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.array
import static com.gratex.bl.dsl.DslFactory.object

@Component
@CompileStatic
class HistoryInterface extends EntityModel {

    @Autowired
    EntityModel historyModel

    @Override
    def init() {

        object([
                _history : array(historyModel.model).skipHistory().calculated().internal()
                        .projectionExclude() //optimization for lists where only adding to tail is allowed
                        .framework()
        ]).generateJavaClass(false)
    }
}
