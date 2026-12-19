package com.gratex.bl.workflow.model


import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.workflow.WorkflowEngine
import com.gratex.bl.interfaces.workflow.WorkflowInstance
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.object
import static com.gratex.bl.dsl.DslFactory.string

//import javax.annotation.Resource

@Component
@CompileStatic
class SubWorkflowInterface extends WorkflowInterface {

    @Lazy
    @Autowired
    WorkflowEngine workflowEngine

    @Override
    def init() {
        ((DslObject) super.init()).override('workflow', item -> {
            item.calculated(false)
        }).properties([
                _meta    : object().additionalProperties().calculated().framework()
                        .name('Free metadata').description("System free meta data provided for client"),
                action: string().calculated(false).persistent(false)
                        .name('Sub workflow action')
                        .description('Action to perform on current calculation step')
                       ])
                .inputRule('applyAction', ctx -> {
                    MapExt val = ctx.valueMap
                    MapExt workflow = val.map('workflow')

                    if ( workflow == null)
                        return

                    if (workflow.get('state') == null) {
                        WorkflowInstance wf = workflowEngine.start([workflow.string('workflowId')], ctx)
                        wf.apply()
                    } else {
                        String action = val.string('action')
                        if ( action == null)
                            return

                        val.remove('action') //avoid stack overflow
                        WorkflowInstance wf = workflowEngine.load(ctx)
                        wf.action(action)
                        wf.apply()
                    }

                })
                .readRule('addMeta', ctx -> workflowEngine.addMeta(ctx))
    }

}
