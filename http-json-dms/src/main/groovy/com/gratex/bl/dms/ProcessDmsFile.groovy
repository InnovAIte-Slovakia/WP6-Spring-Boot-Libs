package com.gratex.bl.dms

import com.gratex.bl.model.CoreEntity
import com.gratex.bl.model.DmsFile
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EventInterface
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.object

@Component
@CompileStatic
class ProcessDmsFile extends EntityModel {

    @Autowired
    CoreEntity coreEntity

    @Autowired
    EventInterface eventInterface

    @Autowired
    DmsFile dmsFile

    @Override
    def init() {
        from(coreEntity.model, eventInterface.model,
                object([
                        file: dmsFile.model
                ]))
    }
}