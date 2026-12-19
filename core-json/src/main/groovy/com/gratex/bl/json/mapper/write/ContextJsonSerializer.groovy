package com.gratex.bl.json.mapper.write

import com.fasterxml.jackson.databind.JsonSerializer
import com.gratex.bl.interfaces.TransactionContext
import groovy.transform.CompileStatic
import org.springframework.context.ApplicationContext

@CompileStatic
abstract class ContextJsonSerializer<T> extends JsonSerializer<T>{

    final ApplicationContext context

    ContextJsonSerializer(ApplicationContext context) {
        this.context = context
    }

    TransactionContext getTransactionContext(){
        if ( this.context == null )
            return (TransactionContext) null

        return context.getBean(TransactionContext.class)
    }

}
