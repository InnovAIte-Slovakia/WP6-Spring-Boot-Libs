package com.gratex.bl.events.model


import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
@CompileStatic
class EventModel extends EntityModel {

    @Autowired
    SqlEventStructure sqlEventStructure

    @Override
    def init() {
        sqlEventStructure.structure
    }

}
