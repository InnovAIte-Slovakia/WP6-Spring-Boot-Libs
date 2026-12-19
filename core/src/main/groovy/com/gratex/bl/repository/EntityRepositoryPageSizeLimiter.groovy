package com.gratex.bl.repository

import com.gratex.bl.application.ApplicationEnvironment
import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
@CompileStatic
class EntityRepositoryPageSizeLimiter {

    private static final int DEFAULT_PAGE_SIZE=100

    private static Logger log = LoggerFactory.getLogger(EntityRepositoryPageSizeLimiter)

    @Value('${repository.event.pagesize.enablelimiter:false}')
    boolean enablelimiter = false

    @Autowired
    ApplicationEnvironment env

    Integer get(String repository, Integer defaultVal=DEFAULT_PAGE_SIZE) {
        Integer ret = defaultVal
        if(enablelimiter) {
            def p = env.properties.get("repository.event.pagesize." + repository)
            if(p) ret = Integer.parseInt(p.toString())
            else ret = defaultVal
        }

        if(log.isDebugEnabled()) log.debug("Page size for {} is limited to {}", repository, ret)

        return ret
    }

}
