// Modified by AI Kilo Code, used model google/claude-sonnet-5-5: removed Map metadata (structure -> Dsl only), removed loadModel
package com.gratex.bl.model


import com.gratex.bl.dsl.DslWorkflow
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.util.Assert

/**
 * base class for all entity models containing metadata
 * classes derived from entity model should be spring beans annotated with @Component
 */
@CompileStatic
abstract class WorkflowModel extends MetaInfoModel {

    @Autowired(required=false)
    List<WorkflowModelExtension> extensions

    DslWorkflow dslWorkflow

    @Override
    void afterPropertiesSet() {
        super.afterPropertiesSet()

        Assert.isTrue(structure instanceof DslWorkflow,
                "init() of ${getClass().name} must return DslWorkflow, but returned: ${structure?.getClass()?.name}")
        dslWorkflow = (DslWorkflow) structure

        extensions = extensions?.findAll ( extension -> {
            Iterable<Class<? extends WorkflowModel>> cls = extension.applyTo()
              cls == null || cls.contains(this.getClass())
        })

        if ( extensions != null ) {
            for (extension in extensions)
                if (extension.applyTo() == null)
                    extension.afterInit(dslWorkflow)

            for (extension in extensions)
                if (extension.applyTo()?.contains(getClass()))
                    extension.afterInit(dslWorkflow)

        }
        dslWorkflow.build()
    }
}
