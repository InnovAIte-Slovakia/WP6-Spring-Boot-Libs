// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

import com.gratex.bl.interfaces.EntityContext;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.object.MapExt;

import java.util.List;
import java.util.Map;

/**
 * Contract for beans that evaluate entity events stored on a document.
 *
 * <p>Each handler is identified by its Spring bean name, which the {@link Event} {@code beanName}
 * field points at. The framework loads pending events from the entity, lets the handler
 * {@link #pull(List) filter} them into processable chunks and evaluates each chunk via
 * {@link #eval}. Events that the handler does not remove itself are retried with a configurable
 * delay.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface RepositoryEventHandler {

    /**
     * Evaluates a pulled event on its parent entity.
     *
     * <p>All events processed are removed from the entity by the caller; unprocessed events are
     * logged on the entity. If this method itself throws, all evaluated events are reported with
     * the same exception.</p>
     *
     * @param event pulled event to process (returned from a previous {@code pull} call)
     * @param ctx   entity execution context for the event
     */
    void eval(MapExt event, EntityContext ctx);

    /**
     * @return {@code true} when the handler runs asynchronously
     */
    default boolean isAsync() {
        return false;
    }

    /**
     * @return {@code true} when the handler removes processed events itself
     */
    default boolean isRemoveByHandler() {
        return false;
    }

    /**
     * Filters events into a subset that can be executed in one chunk (single business transaction).
     *
     * @param events source events to filter
     * @return events from the source that can be executed in one chunk
     */
    default List<? extends MapExt> pull(List<? extends MapExt> events) {
        return events;
    }

    /**
     * @return {@code true} when each event is processed in its own DB transaction;
     *         when {@code true}, processing of queued events is much slower
     */
    default boolean processOnlyFirstEvent() {
        return false;
    }

    /**
     * @return {@code true} when the first event of this type blocks other events of the same
     *         type when it is blocked (e.g. by errors)
     */
    default boolean isOrdered() {
        return true;
    }

    /**
     * @return {@code true} when events of this type may generate other events that must be
     *         executed eagerly
     */
    default boolean isEager() {
        return true;
    }

    /**
     * Applies the {@code runAs} user override from the event to the transaction context, if set.
     *
     * @param event event that may carry a {@code runAs} user code
     * @param ctx   transaction context to apply the user to
     */
    default void applyRunAsUser(Map event, TransactionContext ctx) {
        String runAs = (String) event.get("runAs");
        if (runAs != null) {
            ctx.setCurrentUser(runAs);
        }
    }
}
