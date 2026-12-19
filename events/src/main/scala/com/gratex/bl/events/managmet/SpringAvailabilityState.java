package com.gratex.bl.events.managmet;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.availability.ApplicationAvailability;
import org.springframework.stereotype.Component;

@Component
public class SpringAvailabilityState implements InitializingBean {

    static volatile ApplicationAvailability state = null;

    @Autowired
    ApplicationAvailability availabilityState;

    @Override
    public void afterPropertiesSet() throws Exception {
        state = availabilityState;
    }
}
