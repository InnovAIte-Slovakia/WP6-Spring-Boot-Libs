package com.gratex.bl.util

import groovy.sql.Sql
import groovy.transform.CompileStatic

//import io.micrometer.core.instrument.LongTaskTimer
//import io.micrometer.core.instrument.Metrics
//import io.micrometer.core.instrument.Timer

@CompileStatic
class SqlCommandList extends SqlCommandListBase {

    SqlCommandList(Sql sql) {
        super(sql)
    }

    @Override
    boolean  isDbRetryException (Exception ex) {
        return SqlQueryUtils.isDbRetryException(ex)
    }
}
