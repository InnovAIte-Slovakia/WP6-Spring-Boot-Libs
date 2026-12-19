package com.gratex.bl.workflow.component

import com.gratex.bl.dsl.DslAction
import com.gratex.bl.interfaces.workflow.WorkflowGatewayComponent
import com.gratex.bl.interfaces.workflow.WorkflowInstance
import com.gratex.bl.workflow.CoreWorkflowInstance
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

@CompileStatic
@Component
class GatewayExclusive implements WorkflowGatewayComponent {
    @Override
    Map.Entry<String,DslAction> apply (WorkflowInstance instance, DslAction meta) {
        CoreWorkflowInstance coreInstance = (CoreWorkflowInstance)instance
        Map<String,DslAction> transitions = meta.actions
        for ( entry in transitions ) {
            DslAction action = entry.value
            if (coreInstance.applyActionPredicates(instance.context, action))
                return entry
        }
        return null
    }
}
