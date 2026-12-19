package com.gratex.bl.workflow.model


import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.object
import static com.gratex.bl.dsl.DslFactory.string

@Component
@CompileStatic
class WorkflowModel extends EntityModel {

    @Override
    def init() {
        object([

                workflowId: string().required().framework().calculated(),
                state     : string().required().createIndex().calculated().resolve()
                        .name("Workflow state")
                        .description("Current workflow state"),
                action     : string().persistent(false).internal()
                        .name("Workflow action")
                        .description("Workflow action resolving")
                //optimization for lists where only adding to tail is allowed
        ]).calculated().name("Workflow").generateJavaClass(false)
                .description("Workflow data")

    }

}