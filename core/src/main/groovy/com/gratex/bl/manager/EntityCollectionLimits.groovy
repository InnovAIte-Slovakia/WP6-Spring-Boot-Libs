package com.gratex.bl.manager

import groovy.transform.CompileStatic
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired

@CompileStatic
class EntityCollectionLimits implements InitializingBean {
    @Autowired
    CoreEntityRepositoryLimiterConfig coreEntityRepositoryLimiterConfig

    Map<String,Integer> limits

    EntityCollectionLimits(Map<String,Integer> limits) {
        this.limits = limits
    }

    @Override
    void afterPropertiesSet() throws Exception {
        coreEntityRepositoryLimiterConfig.config = limits
    }
}