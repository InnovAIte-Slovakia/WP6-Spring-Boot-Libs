package com.gratex.bl.dsl

import groovy.transform.CompileStatic

@CompileStatic
enum DslRuleType {
    saveRule, saveValidation,
    inputRule, inputValidation,
    initRule, readRule, deleteRule

}