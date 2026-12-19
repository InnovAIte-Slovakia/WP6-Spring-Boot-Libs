package com.gratex.bl.lifecycle;

import ch.qos.logback.classic.LoggerContext;
import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationFailedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * Application Lifecycle Listener to manage shutdown on failed startup.
 * Class created for docker purposes, as we dont want running container with application that failed to start
 */
@Component
public class ApplicationLifecycleListener implements ApplicationListener<ApplicationFailedEvent> {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationLifecycleListener.class);

    @Override
    public void onApplicationEvent(ApplicationFailedEvent event) {
        if(event.getException()!=null) {
            LOGGER.error("Application startup failed, exiting...", event.getException());
            //shutdown components
            event.getApplicationContext().close();
            //force logback to flush logs to files, in some cases the error is not written to log file and it is lost forever
            ILoggerFactory logContext = LoggerFactory.getILoggerFactory();
            if(logContext instanceof LoggerContext) {
                ((LoggerContext)logContext).reset();
            }
            //wait for 15sec so the log file can be processed by filebeat etc and sent to elk
            try {
                Thread.sleep(15000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.exit(-1);
        }
    }
}
