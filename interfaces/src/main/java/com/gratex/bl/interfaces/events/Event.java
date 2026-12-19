// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

import lombok.Getter;
import lombok.Setter;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Data holder for an event queued on an entity document.
 *
 * <p>Instances are created by business code and added to an entity via
 * {@link com.gratex.bl.interfaces.EntityContext#addEvent(Event)}. The framework serializes them
 * into the entity's {@code _events} array and later dispatches them to the handler bean named by
 * {@link #beanName}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
public class Event {

    /** whether the event is processed immediately */
    private boolean immediate;
    /** unique identifier of the event */
    private Object eventId;
    /** execution priority */
    private int priority;
    /** earliest time at which the event may be processed */
    private LocalDateTime executionTime;
    /** delay before the next retry when the event fails */
    private Duration nextRetryDelay;
    /** maximum number of retry attempts before the event is marked as failed */
    private int maxRetryCount;
    /** name of the handler bean that processes this event */
    private String beanName;
    /** user entity id the event is executed as, overriding the context user */
    private String runAs;
    /** whether the event runs as the current transaction user */
    private boolean runAsCurrentUser;
    /** arbitrary parameters passed to the handler's {@code eval} method */
    private Map parameters;
}
