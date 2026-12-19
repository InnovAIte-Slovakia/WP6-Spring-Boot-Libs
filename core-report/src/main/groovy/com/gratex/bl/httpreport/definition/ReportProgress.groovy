package com.gratex.bl.httpreport.definition

import groovy.transform.CompileStatic


@CompileStatic
interface ReportProgress {

    long progress(String code)

}