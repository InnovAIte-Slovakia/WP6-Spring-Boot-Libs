package com.gratex.bl.json.mapper.read

import com.fasterxml.jackson.databind.JsonDeserializer
import com.gratex.bl.interfaces.TransactionContext
import groovy.transform.CompileStatic
import org.springframework.context.ApplicationContext

@CompileStatic
abstract class ContextJsonDeserializer<T> extends JsonDeserializer<T> {

    final ApplicationContext context

    ContextJsonDeserializer(ApplicationContext context) {
        this.context = context
    }

    TransactionContext getTransactionContext(){
        context.getBean(TransactionContext.class)
    }

}
