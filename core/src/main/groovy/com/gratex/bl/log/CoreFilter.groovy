package com.gratex.bl.log

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.filter.Filter
import ch.qos.logback.core.spi.FilterReply
import groovy.transform.CompileStatic

@CompileStatic
class CoreFilter extends Filter<ILoggingEvent> {

    @Override
    FilterReply decide(ILoggingEvent event) {
        def l = MdcLog.level()
        if(event.level.is(Level.DEBUG) || event.level.is(Level.TRACE)){
            return FilterReply.NEUTRAL
        }
        if(l != null){
            if(event.level.isGreaterOrEqual(l)){
                return FilterReply.ACCEPT
            }
            return FilterReply.DENY
        }
        return FilterReply.NEUTRAL
    }
}
