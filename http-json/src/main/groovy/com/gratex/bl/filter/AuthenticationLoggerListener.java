package com.gratex.bl.filter;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.event.AbstractAuthenticationEvent;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.InteractiveAuthenticationSuccessEvent;
import org.springframework.util.ClassUtils;

public class AuthenticationLoggerListener implements ApplicationListener<AbstractAuthenticationEvent> {
    // ~ Static fields/initializers
    // =====================================================================================

    private static final Log logger = LogFactory.getLog(AuthenticationLoggerListener.class);

    /**
     * If set to true, {@link InteractiveAuthenticationSuccessEvent} will be logged
     * (defaults to true)
     */
    private boolean logInteractiveAuthenticationSuccessEvents = true;

    // ~ Methods
    // ========================================================================================================

    protected StringBuilder commonInfo (AbstractAuthenticationEvent event) {
        final StringBuilder builder = new StringBuilder();
        builder.append("Authentication event ");
        builder.append(ClassUtils.getShortName(event.getClass()));
        builder.append(": ");
        builder.append(event.getAuthentication().getName());
        builder.append("; details: ");
        builder.append(event.getAuthentication().getDetails());
        return builder;
    }

    public void onApplicationEvent(AbstractAuthenticationEvent event) {
        if (!logInteractiveAuthenticationSuccessEvents
                && event instanceof InteractiveAuthenticationSuccessEvent) {
            return;
        }

        if ( event instanceof AuthenticationSuccessEvent ) {
            if (  logger.isInfoEnabled() )
                logger.info( commonInfo(event).toString());
        } else if (logger.isWarnEnabled()) {
            final StringBuilder builder = commonInfo(event);

            if (event instanceof AbstractAuthenticationFailureEvent) {
                builder.append("; exception: ");
                builder.append(((AbstractAuthenticationFailureEvent) event)
                        .getException().getMessage());
            }

            logger.warn(builder.toString());
        }
    }

    public boolean isLogInteractiveAuthenticationSuccessEvents() {
        return logInteractiveAuthenticationSuccessEvents;
    }

    public void setLogInteractiveAuthenticationSuccessEvents(
            boolean logInteractiveAuthenticationSuccessEvents) {
        this.logInteractiveAuthenticationSuccessEvents = logInteractiveAuthenticationSuccessEvents;
    }
}

