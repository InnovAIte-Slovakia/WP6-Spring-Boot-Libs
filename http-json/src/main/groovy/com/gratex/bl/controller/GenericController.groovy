package com.gratex.bl.controller

import groovy.transform.CompileStatic

@CompileStatic
interface GenericController {

    Map<String,JsonRest> getControllers()

    boolean isPostMethodName(String methodName)
}