package com.gratex.bl.workflow.model


import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.object

//import javax.annotation.Resource

@Component
@CompileStatic
class WorkflowHistoryInterface extends EntityModel {

    @Autowired
    WorkflowInterface workflowInterface

    @Autowired
    WorkflowHistoryModel workflowHistoryModel

    @Override
    def init() {
        object([
                workflow: workflowHistoryModel.model
        ])
    }

    /**
     * Helper for setting code table to resolve workflow state
     * @param workflowRepository
     * @return
     */
    DslObject workflowStateRepository(EntityRepository repository) {
        workflowInterface.workflowStateRepository(repository)
    }

    DslObject workflowRepositories(EntityRepository stateRepository, EntityRepository actionRepository) {
        workflowInterface.workflowRepositories(stateRepository, actionRepository)
    }

}
