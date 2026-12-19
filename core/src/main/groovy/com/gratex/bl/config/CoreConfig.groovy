package com.gratex.bl.config

import com.gratex.bl.config.el.ElConfig
import com.gratex.bl.context.CoreTransactionContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.scope.ExecutionPostProcessor
import com.gratex.bl.scope.ExecutionScope
import com.gratex.bl.scope.ExecutionScopeFilter
import groovy.transform.CompileStatic
import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Lazy
import org.springframework.context.annotation.Scope

@CompileStatic
@Import(ElConfig)
class CoreConfig {

    @Bean
    ExecutionPostProcessor executionPostProcessor(){
        return new ExecutionPostProcessor()
    }

    @Bean
    ExecutionScopeFilter executionScopeFilter(){
        return new ExecutionScopeFilter()
    }

    @Bean
    FilterRegistrationBean registerExecutionScopeFilter(ExecutionScopeFilter filter) {
        def reg = new FilterRegistrationBean(filter)
        reg.setOrder(- 101)
        return reg
    }

    @Lazy @Bean
    @Scope(ExecutionScope.SCOPE_NAME)
    TransactionContext transactionContext(){
        return new CoreTransactionContext()
    }


}
