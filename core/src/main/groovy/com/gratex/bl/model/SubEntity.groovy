package com.gratex.bl.model

import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.array
import static com.gratex.bl.dsl.DslFactory.object

// @model: Create / update common attributes
// TODO: To be removed once it is in framework
@Component
@CompileStatic
class SubEntity extends EntityModel {

    @Autowired
    WarningModel warningModel

    @Autowired
    RevisionModel revisionModel

    @Override
    def init() {

        object([
                _meta    : object().additionalProperties().calculated().framework()
                        .name('Free metadata').description("System free meta data provided for client"),
                _warnings: array(warningModel.model).calculated().framework()
                        .name('Optional warnings')
                        .description('Optional warnings stored for entity'),
                _revision: revisionModel.model.include([
                    'created', 'modified', 'revisionId', 'wsRevisionId', 'caller'
                ]).javaNativeClass ( revisionModel ).calculated().skipHistory()
        ]).baseClass(SubEntity.name).className('SubEntity')

    }
}
