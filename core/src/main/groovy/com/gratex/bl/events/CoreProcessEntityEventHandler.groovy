package com.gratex.bl.events


import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.events.ProcessEntity
import com.gratex.bl.interfaces.events.RepositoryEventHandler
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.Assert
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Component

/**
 *
 */
@Component
@CompileStatic
class CoreProcessEntityEventHandler implements RepositoryEventHandler {
    @Autowired
    ApplicationContext applicationContext

    @Override
    void eval(MapExt event, EntityContext ctx) {
        applyRunAsUser(event, ctx.transactionContext)
        Map params = (Map) event.parameters
        Assert.notNull(params.beanName)?.message( "Runnable bean name is required")
        ProcessEntity bean = (ProcessEntity)applicationContext.getBean(params.beanName.toString())
        bean.process(ctx)
    }

    @Override
    boolean processOnlyFirstEvent() {
        return true
    }
}
