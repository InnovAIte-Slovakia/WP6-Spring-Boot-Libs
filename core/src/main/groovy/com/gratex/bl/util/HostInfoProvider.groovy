package com.gratex.bl.util

import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
@CompileStatic
class HostInfoProvider implements InitializingBean {

    private final static Logger logger = LoggerFactory.getLogger(HostInfoProvider.class)

    String ip

    @Value('${application.events.hostname:localhost}')
    String hostname

    @Override
    void afterPropertiesSet() {
        if ( !hostname.contains( 'localhost'))
            return
        try{
            InetAddress ia=InetAddress.getLocalHost()
            ip=ia.getLocalHost().toString()
            hostname= hostname.replace( 'localhost' , ia.getHostName())
        }catch(UnknownHostException e){
            logger.debug(e.getMessage(), logger)
            ip="unknown"
            hostname="unknown"
        }
    }
}