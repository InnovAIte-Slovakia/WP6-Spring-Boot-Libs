package com.gratex.bl.workflow.model

import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.object

//import javax.annotation.Resource

@Component
@CompileStatic
class WorkflowInterface extends EntityModel {

    @Autowired
    WorkflowModel workflowModel

    @Override
    def init() {
        object([
                workflow: workflowModel.model
        ])
    }

    /**
     * Helper for setting code table to resolve workflow state
     * @param workflowRepository
     * @return
     */
    DslObject workflowStateRepository(EntityRepository repository) {
        model.override('workflow.state', (DslModelItem i) -> {
            DslProperty prop = (DslProperty) i
            prop.ref(repository)
        } )
    }

    DslObject workflowRepositories(EntityRepository stateRepository, EntityRepository actionRepository) {
        DslObject result = model.override('workflow.state', (DslModelItem i) -> {
            DslProperty prop = (DslProperty) i
            prop.ref(stateRepository)
        } )
        result.override('workflow.action', (DslModelItem i) -> {
            DslProperty prop = (DslProperty) i
            prop.ref(actionRepository)
        } )
    }

    /**
     * Helper for setting code table to resolve workflow state
     * @param workflowRepository
     * @return
     */
/*    Map properties(EntityRepository workflowRepository) {
        Map result = extend(workflowRepository)
        return (Map)result.get('properties')
    }*/
}
