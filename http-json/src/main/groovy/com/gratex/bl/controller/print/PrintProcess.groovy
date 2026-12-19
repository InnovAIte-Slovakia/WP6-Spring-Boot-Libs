package com.gratex.bl.controller.print

import groovy.transform.CompileStatic

@CompileStatic
interface PrintProcess {

    Set<PrintDto> process(Set<PrintDto> endpoints, boolean includeModels)
}