package com.gratex.bl.events;

import com.gratex.bl.interfaces.cron.CronCoordinator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CronCoordinatorAutoConfig {

    @Bean
    @ConditionalOnMissingBean
    public CronCoordinator cronCoordinator(){
        return new SimpleCoordinator();
    }

}
