package com.gratex.bl.httpreport.definition

import groovy.transform.CompileStatic

import java.time.LocalDate

@CompileStatic
interface PrecomputedReport {

    default List<Class <? extends PrecomputedReport>> dependsOn(){
        return null
    }

    List<String> categories()

    /** run reports with interval   <from, to>

     select
     json_value(data,'$.transmissionDateFrom') transmissionDateFrom
     json_value(data,'$.transmissionDate') transmissionDate,
     from [rei.accounting.period]

     * */
    void precompute(LocalDate postingMonth, LocalDate transmissionDateFrom, LocalDate transmissionDateTo)

}
