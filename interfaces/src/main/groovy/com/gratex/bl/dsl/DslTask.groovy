package com.gratex.bl.dsl


import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.service.EntityService
import groovy.transform.CompileStatic

import java.util.function.Consumer

@CompileStatic
class   DslTask extends DslBase {

    Integer dueDateDays
    String category
    String description
    Boolean assignToCurrentUser
    EntityService taskService
    List<String> roles
    Consumer<EntityContext> initRule

    DslTask taskService(EntityService value) {
        this.taskService = value
        return this
    }

    DslTask category(String category) {
        this.category = category
        return this
    }

    DslTask description(String description) {
        this.description = description
        return this
    }

    DslTask assignToCurrentUser(boolean value = true) {
        this.assignToCurrentUser = value
        return this
    }

    DslTask dueDateDays(Integer value) {
        this.dueDateDays = value
        return this
    }

    DslTask roles(List<String> value) {
        this.roles = value
        return this
    }

    DslTask roles(String ... values) {
        this.roles = Arrays.asList(values)
        return this
    }

    DslTask initRule(Consumer<EntityContext> value) {
        this.initRule = value
        return this
    }

    Map saveModel() {
        Map result = [:]

        if (taskService != null)
            result.taskService = taskService
        if (category != null)
            result.category = category
        if (description != null)
            result.description = description
        if (assignToCurrentUser != null )
            result.assignToCurrentUser = assignToCurrentUser
        if (dueDateDays != null )
            result.dueDateDays = dueDateDays
        if (initRule != null )
            result.initRule = initRule
        if (roles != null )
            result.roles = roles
        return result
    }
    @Override
    DslBase copy(DslCopyFlag... flags) {
        DslTask result = new DslTask()
        result.taskService = taskService
        result.category = category
        result.assignToCurrentUser = assignToCurrentUser
        result.dueDateDays = dueDateDays
        result.roles = roles
        result.initRule = initRule
        result.description = description

        return result
    }

    DslTask clone() {
        return (DslTask)copy()
    }
}