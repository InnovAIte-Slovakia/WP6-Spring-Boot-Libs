// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.persistence.event;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Describes a single entity event queued for asynchronous or synchronous processing.
 *
 * <p>An event carries the bean and method to invoke, the execution time, retry limits,
 * run-as user and an error history. It is stored on the entity's {@code _events} collection
 * by {@link com.gratex.bl.interfaces.persistence.EntityRepository}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
@EqualsAndHashCode(of = {"eventId"})
public class EntityEvent {

    /** unique id of the event */
    private Object eventId;

    /** name of the queue the event belongs to */
    private String queue;

    /** timestamp when the event was created */
    private LocalDateTime created;

    /** timestamp when the event should be executed */
    private LocalDateTime executionTime;

    /** whether the event is disabled and will not be processed */
    private boolean disabled;

    /** if execution time is equal for multiple events, priority desc is the second sort column */
    private int priority;

    /** current retry count */
    private int retryCount;

    /** maximum number of retries before the event is marked as blocked */
    private int maxRetryCount;

    /** history of errors encountered during event execution */
    private List<EventErrorInfo> errorHistory;

    /** method name in the form {@code beanName.methodName} */
    private String beanName;

    /** method name to invoke, e.g. {@code updatePartnerInfo} */
    private String invoke;

    /** user id to run the event as */
    private String runAs;

    /**
     * Records an error during event execution, appending it to the error history and
     * incrementing the retry count.
     *
     * @param code            error code
     * @param message         error message
     * @param transactionId   id of the transaction where the error occurred
     * @param transactionTime time of the transaction where the error occurred
     */
    public void reportError(String code, String message, Object transactionId, LocalDateTime transactionTime) {
        if (errorHistory == null) {
            errorHistory = new ArrayList<>();
        }
        EventErrorInfo error = EventErrorInfo.create(message, transactionId, code, transactionTime);
        errorHistory.add(error);
        this.retryCount++;
    }

    /**
     * @return {@code true} when the event can still be retried (retry count below the maximum)
     */
    public boolean isExecutable() {
        return retryCount < maxRetryCount;
    }
}
