// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.notification;

import com.gratex.bl.interfaces.EntityContext;
import com.gratex.bl.interfaces.workflow.WorkflowInstance;

import java.util.Map;

/**
 * Universal collector of workflow transition events used to produce document notification
 * outbox records.
 *
 * <p>The collector is invoked from the shared workflow engine, so the same implementation is
 * reused by every workflow family (requests, ISO, SLA, project items and sub-workflows). Data
 * added from entity rules only enrich the notification; rules never decide whether the
 * transition succeeded or failed.</p>
 *
 * <p>All methods must be safe to call outside of an active execution/transaction scope, in which
 * case they are a no-op.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface DocumentNotificationCollector {

    /**
     * @return {@code true} when the collector runs inside an active execution scope and is not
     * suppressed for the current document
     */
    boolean isActive();

    /**
     * Records a successfully applied workflow transition. No outbox record is written here; the
     * summary is flushed when the execution scope closes.
     *
     * @param workflow applied workflow instance
     * @param context  entity context of the transition
     */
    void onTransitionApplied(WorkflowInstance workflow, EntityContext context);

    /**
     * Records a rejected workflow transition. The rejection is final, so it is always reported as
     * a failure even when the surrounding transaction later commits.
     *
     * @param workflow workflow instance that was being applied, may be partially initialized
     * @param context  entity context of the transition
     * @param error    rejection cause
     */
    void onTransitionRejected(WorkflowInstance workflow, EntityContext context, Throwable error);

    /**
     * Records a rejected transition when no {@link WorkflowInstance} exists yet, for example when
     * no workflow could be started.
     *
     * @param context    entity context, may be {@code null}
     * @param workflowId target workflow id or a comma separated list of candidate workflow ids
     * @param action     requested action
     * @param error      rejection cause
     */
    void onTransitionRejected(EntityContext context, String workflowId, String action, Throwable error);

    /**
     * Adds a field to the notification payload.
     *
     * @param name  field name
     * @param value field value, copied into a plain snapshot
     */
    void addField(String name, Object value);

    /**
     * Adds a field whose value changed during the transition.
     *
     * @param name  field name
     * @param value new field value
     */
    void addChangedField(String name, Object value);

    /**
     * Adds a static recipient (user code, login or email address).
     *
     * @param recipient recipient identifier
     */
    void addRecipient(String recipient);

    /**
     * Adds a tag to the notification.
     *
     * @param tag tag value
     */
    void addTag(String tag);

    /**
     * Adds a free-text note to the notification.
     *
     * @param note note text
     */
    void addNote(String note);

    /**
     * Stores an arbitrary value in the collector state.
     *
     * @param key   value key
     * @param value value
     */
    void put(String key, Object value);

    /**
     * @param key value key
     * @return stored value or {@code null}
     */
    Object get(String key);

    /**
     * Suppresses notification collection for the rest of the execution scope. Typically used by
     * rules that detect recursion or a notification-only user.
     */
    void suppress();

    /**
     * @return {@code true} when collection was suppressed for the execution scope
     */
    boolean isSuppressed();

    /**
     * @return deep, sanitized plain-map snapshot of the collected state
     */
    Map<String, Object> snapshot();

    /**
     * Flushes pending attempts into the notification outbox. Called automatically when the
     * execution scope closes; exposed for tests and explicit flushing.
     */
    void flush();
}
