// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces;

import com.gratex.bl.interfaces.events.Event;
import com.gratex.bl.interfaces.persistence.EntityRepository;
import com.gratex.bl.interfaces.service.EntityService;
import com.gratex.bl.interfaces.workflow.WorkflowInstance;
import com.gratex.bl.object.ListExt;
import com.gratex.bl.object.MapExt;
import org.bson.types.ObjectId;

import java.util.Collection;
import java.util.Map;

/**
 * Execution scope of a single entity operation.
 *
 * <p>One context is created per entity processed by create, update, delete, read or find and carries
 * the entity, its original state, the repository, the service and the options of the call. The rule
 * context extends it with the property-level navigation stack.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface EntityContext extends DynamicContext, ExecutionContext {

    /**
     * @return entity being created, updated or deleted
     */
    <T extends MapExt> T getEntity();

    /**
     * @return {@link #getEntity()} as a map
     */
    default MapExt getEntityMap() {
        return getEntity();
    }

    /**
     * @return value of the current scope; the entity itself in the entity context
     */
    Object getValue();

    /**
     * @return {@link #getValue()} cast to {@link MapExt}
     */
    MapExt getValueMap();

    /**
     * @return value of the 1st-level parent scope, or {@code null} at the root
     */
    Object getParent();

    /**
     * @return original (pre-change) value of the current scope
     */
    Object getOriginalValue();

    /**
     * @return {@link #getOriginalValue()} cast to {@link MapExt}
     */
    MapExt getOriginalValueMap();

    /**
     * @return object containing the current value (1st-level parent), or {@code null} at the root
     */
    MapExt getParentMap();

    /**
     * @return entity as stored before the current operation, or {@code null} when it makes no sense
     * (e.g. in create)
     */
    MapExt getOriginal();

    /**
     * @return request body being applied; the rule context returns the root patch, a patch local to
     * the current scope is not resolved yet
     */
    Map getPatch();

    /**
     * @return request of the call, or {@code null} when the context does not track one
     */
    MapExt getRequest();

    /**
     * @return options of the call
     */
    EntityOptions getOptions();

    /**
     * @return repository of the entity
     */
    EntityRepository getRepository();

    /**
     * @return service executing the operation
     */
    EntityService getService();

    /**
     * @return {@code true} when the repository reports the entity as not persisted yet (create)
     */
    boolean isNew();

    /**
     * @return {@code true} when the entity is not new, defined as {@code !isNew()}
     */
    boolean isUpdate();

    /**
     * @return {@code true} when the context runs in a delete operation
     */
    boolean isDelete();

    /**
     * @return {@code true} when the context runs for a GET (read) operation
     */
    boolean isRead();

    /**
     * @return {@code true} when the context runs for a find-by-RQL operation
     */
    boolean isFind();

    /**
     * Returns the dot-separated path of the current scope from the root, used mainly for validation
     * error messages. The rule context builds it from the evaluation stack; plain entity contexts
     * return {@code null}.
     *
     * @return path of the current scope, or {@code null} when the context has no path
     */
    String getPath();

    /**
     * @param propertyNames property names to test
     * @return {@code true} when any named property differs between the current value and the
     * original value
     */
    boolean isChanged(Collection<String> propertyNames);

    /**
     * @param propertyNames property names to test
     * @return {@code true} when any named property differs between the current value and the
     * original value
     */
    boolean isChanged(String... propertyNames);

    /**
     * Fails when any named property changed between the current value and the original value.
     *
     * @param propertyNames properties that must not change
     * @throws com.gratex.bl.exception.FrameworkException when a property changed
     */
    void assertChanged(String... propertyNames);

    /**
     * @param propertyNames property names to test
     * @return {@code true} when any named property is {@code null} in the current value
     */
    boolean isEmpty(Collection<String> propertyNames);

    /**
     * Fails when any named property is {@code null} in the current value. Non-persistent properties
     * are first filled by evaluating the read rules of the entity.
     *
     * @param propertyNames required property names
     * @throws com.gratex.bl.exception.FrameworkException when a property is {@code null}
     */
    void assertRequired(String... propertyNames);

    /**
     * Fails when any named property is {@code null} in the current value. Non-persistent properties
     * are first filled by evaluating the read rules of the entity.
     *
     * @param propertyNames required property names
     * @throws com.gratex.bl.exception.FrameworkException when a property is {@code null}
     */
    void assertRequired(Collection<String> propertyNames);

    /**
     * Adds an event to the entity event queue.
     *
     * @param event event according to the model EntityEvents.groovy
     * @return newly added event
     */
    MapExt addEvent(Event event);

    /**
     * @param tctx transaction context used to load the events
     * @return events currently stored on the entity
     */
    ListExt<MapExt> events(TransactionContext tctx);

    /**
     * @param eventId unique event id
     * @param tctx    transaction context used to load the event
     * @return event with the given id, or {@code null} when it does not exist
     */
    MapExt getEvent(ObjectId eventId, TransactionContext tctx);

    /**
     * @param eventId unique event id
     * @param tctx    transaction context used to remove the event
     * @return {@code true} when the event was removed
     */
    boolean removeEvent(ObjectId eventId, TransactionContext tctx);

    /**
     * Processes the events that are allowed to run, before the standard batch event processor.
     */
    void processEvents();

    /**
     * Clears all retry counts and processes the events that are allowed to run, before the standard
     * batch event processor.
     */
    void clearAndProcessEvents();

    /**
     * @return root entity of the execution
     */
    MapExt getRootEntity();

    /**
     * @return id of the entity
     */
    Object getEntityId();

    /**
     * @return property name of the sub-entity in scope, or {@code null} outside sub-entity mode
     */
    String getSubEntityProperty();

    /**
     * @return {@code true} when the scope processes a sub-entity instead of the root entity
     */
    boolean isSubEntityMode();

    /**
     * @return {@code true} when there is no request, the request is empty, or it contains only the
     * {@code _revision} key
     */
    boolean isEmptyRequest();

    /**
     * Marks the pending save as dismissed, so a rule can prevent persisting the entity.
     */
    void dismissSave();

    /**
     * @return {@code true} when a rule dismissed the pending save
     */
    boolean isDismissSave();

    /**
     * @return running workflow instance, or {@code null} when the execution has none
     */
    WorkflowInstance getWorkflow();
}
