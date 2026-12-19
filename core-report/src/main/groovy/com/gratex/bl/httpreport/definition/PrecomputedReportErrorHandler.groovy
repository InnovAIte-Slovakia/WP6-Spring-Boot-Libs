package com.gratex.bl.httpreport.definition

import groovy.transform.CompileStatic

import java.time.LocalDate

@CompileStatic
interface PrecomputedReportErrorHandler {

    void writeError(LocalDate from, LocalDate to, Throwable ex)

}
