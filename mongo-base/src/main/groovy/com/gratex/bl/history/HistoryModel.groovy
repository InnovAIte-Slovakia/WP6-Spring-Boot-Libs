package com.gratex.bl.history

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.model.BaseHistoryStructure
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.collection

@Component
@CompileStatic
class HistoryModel extends EntityModel {

    @Autowired
    BaseHistoryStructure baseHistoryStructure

    @Override
    def init() {
        DslObject eh = baseHistoryStructure.historyStructure().json(false)
        //overwriting global history object to use sub collection
        eh.sub ( collection('history').global(false).lazyLoad())
    }

}
