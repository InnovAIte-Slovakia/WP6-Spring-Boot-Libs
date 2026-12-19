// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.persistence.EntityRepository;

import java.time.LocalDateTime;
import java.util.Collection;

/**
 * Repository-scoped event service combining pull, eval and internal processing.
 *
 * <p>Extends {@link EvalEventSource} with methods that walk entity events in a single
 * transaction scope, report async-handler status and remove individual events. Concrete
 * implementations back MongoDB and SQL repositories.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface RepositoryEventService extends EvalEventSource {

    /**
     * Processes the events of the given entity ids in a single transaction scope.
     *
     * @param repository  event repository to process
     * @param ctx         transaction context
     * @param entityIds   entity ids whose events are processed
     * @param threshold   only events created before this time are evaluated
     * @param realTime    whether the evaluation is triggered in real-time (HTTP) context
     * @param beanNames   optional handler bean names to restrict evaluation to
     * @return the last exception encountered, or {@code null} on success
     */
    Exception processInternal(EntityRepository repository, TransactionContext ctx, Collection<Object> entityIds, LocalDateTime threshold, boolean realTime, String... beanNames);

    /**
     * Evaluates events and waits for the result.
     *
     * <p>Can be used only for testing purposes as it is not synced with the akka event
     * processor. Stale updates may happen.</p>
     *
     * @param repository  event repository to process
     * @param tctx        transaction context
     * @param eventRef    reference identifying the event and its entities
     * @param threshold   only events created before this time are evaluated
     * @param realTime    whether the evaluation is triggered in real-time (HTTP) context
     * @param beanNames   optional handler bean names to restrict evaluation to
     */
    void evalSync(EntityRepository repository, TransactionContext tctx, EventRef eventRef, LocalDateTime threshold, boolean realTime, String... beanNames);

    /**
     * @param beanName handler bean name
     * @return {@code true} when the handler runs asynchronously
     */
    boolean isAsyncEventHandler(String beanName);

    /**
     * Removes an event by its id.
     *
     * @param eventId event identifier
     */
    void removeEvent(Object eventId);
}
