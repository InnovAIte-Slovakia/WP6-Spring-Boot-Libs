package com.gratex.bl.model


import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

// @model: Create / update common attributes
// TODO: To be removed once it is in framework
@Component
@CompileStatic
class Entity extends EntityModel {

    @Autowired
    RevisionModel revisionModel

    @Autowired
    WarningModel warningModel

    @Override
    def init() {

        object([
                _id      : any().internal().framework().skipHistory()
                        .name('Internal generated id')
                        .description("Internal id generated automatically by database."),
                _meta    : object().calculated().additionalProperties().framework().persistent(false)
                        .name('Free metadata').description("System free meta data provided for client"),
                _warnings: array(warningModel.model).calculated().skipHistory().framework().persistent(false)
                        .name('Optional warnings')
                        .description('Optional warnings stored for entity'),
                _revision: revisionModel.model
        ]).baseClass(Entity.name).className('RootEntity')
    }
}
