package com.gratex.bl.workflow.component

import com.gratex.bl.dsl.DslAction
import com.gratex.bl.dsl.DslResponseAction
import com.gratex.bl.exception.ResponsePayloadException
import com.gratex.bl.interfaces.workflow.WorkflowComponent
import com.gratex.bl.interfaces.workflow.WorkflowInstance
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.Assert
import com.gratex.bl.util.ValidationUtils
import com.gratex.bl.workflow.CoreWorkflowInstance
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

@CompileStatic
@Component
class FollowUp implements WorkflowComponent {
    @Override
    Map.Entry<String, DslAction> apply (WorkflowInstance instance, DslAction meta) {
        CoreWorkflowInstance coreInstance = (CoreWorkflowInstance)instance

        Map<String,DslResponseAction> filtered = [:]
        for ( entry in meta.actions) {
            Assert.isInstanceOf( DslResponseAction, entry.value)?.message( "Response action is required in followUp: ${entry.key} on path: ${coreInstance.getPathString()} for workflow: ${coreInstance.workflowModel.class.name}")

            DslResponseAction action = (DslResponseAction)entry.value
            if (coreInstance.applyActionPredicates(instance.context, action))
                filtered[entry.key] = action
        }


        //if followUp field present in request payload then skip processing here. followUp data will be processed by subsequent rules
        MapExt request = instance.context.request
        MapExt followUp = request?.map('followUp')

        Map response = [:]

        for ( entry in filtered ) {
            String k = entry.key
            DslResponseAction v = entry.value
            if ( followUp == null || !followUp.containsKey(k)) {
                Map res = coreInstance.applyResponseFunction(instance.context, v.response)
                response[k] = res
            }
        }

        if ( !response.isEmpty() )
        // immediately stop execution and return follow up payload as specific 409 exception
            throw new ResponsePayloadException( [ followUp : response ])

        for( entry in filtered) {
            String k = entry.key
            DslResponseAction v = entry.value
            if (v.model!=null)
                ValidationUtils.validateByModel(followUp.map(k), v.model, instance.context, true)

        }

        for( entry in filtered) {
            DslResponseAction v = entry.value
            coreInstance.applyRules(instance.context, v.rules)
        }

        return null
    }
}
