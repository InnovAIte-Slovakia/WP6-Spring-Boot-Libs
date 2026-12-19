package com.gratex.bl.workflow.model


import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class WorkflowHistoryModel extends EntityModel {

    @Autowired @Lazy
    UserInfoRepository userInfoRepository

    @Autowired
    WorkflowModel workflowModel

    @Override
    def init() {
        from ( workflowModel.model, object([

                history   : array(object([
                        rowId   : int32().itemId(),
                        executed: object([
                                date: dateTime().required(),
                                user: string().ref(reference(userInfoRepository).checkConstraint(false))
                        ]).required(),
                        action  : string().required(),
                        state   : string(),
                        target  : string().required(),
                        data    : object().additionalProperties()
                ])).calculated().skipHistory().framework().projectionExclude() //optimization for lists where only adding to tail is allowed
        ])).calculated().name("Workflow").generateJavaClass(false)
                .description("Workflow data")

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