// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.workflow;

import com.gratex.bl.dsl.DslAction;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslState;
import com.gratex.bl.dsl.DslWorkflow;
import com.gratex.bl.dsl.DslWorkflowItem;
import com.gratex.bl.interfaces.EntityContext;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.object.MapExt;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Execution context of a running workflow, tracking the current state, transition path and pending events.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface WorkflowInstance {

    /**
     * @return id of the state before the current transition
     */
    String getOriginalState();

    /**
     * @return id of the current state in the workflow
     */
    String getState();

    /**
     * @return definition of the current state
     */
    DslState getStateDef();

    /**
     * @return definition of the whole workflow
     */
    DslWorkflow getWorkflow();

    /**
     * @return model containing properties allowed for the currently executed action
     */
    DslObject getContextModel();

    /**
     * @return entity context associated with this workflow instance
     */
    EntityContext getContext();

    /**
     * @return workflow unique id, which is the workflow model bean name or another id used for serialization
     */
    String getWorkflowId();

    /**
     * @return stack of parent workflows when sub-workflows are used, or {@code null} otherwise
     */
    List getStack();

    /**
     * @return first-level action id called by the client
     */
    String getAction();

    /**
     * @return evaluated transition definition to be applied, set by {@code action} or {@code state}
     */
    DslAction getTransitionDef();

    /**
     * @param state state name
     * @return definition of the state from the current workflow, or {@code null} when not found
     */
    DslState getStateDef(String state);

    /**
     * Finds and applies the default start transition.
     *
     * @return this workflow instance, or {@code null} when the start transition is not applicable
     */
    WorkflowInstance start();

    /**
     * Finds a transition by action name and makes it the current transition.
     *
     * @param action transition/action name
     * @return this workflow instance
     * @throws com.gratex.bl.exception.FrameworkException when the transition is not allowed
     */
    WorkflowInstance action(String action);

    /**
     * Finds a transition by target state and makes it the current transition.
     *
     * @param state target state
     * @return this workflow instance
     * @throws com.gratex.bl.exception.FrameworkException when the transition is not allowed
     */
    WorkflowInstance state(String state);

    /**
     * Executes the current transition by applying its attached rules and updating the state.
     *
     * @return definition of the target state, or {@code null} when no transition was applied
     */
    DslState apply();

    /**
     * Plans an event for immediate execution.
     *
     * @param eventId event identifier inside the workflow events definition
     * @return this workflow instance
     */
    WorkflowInstance addEvent(String eventId);

    /**
     * Plans event execution at the given time.
     *
     * @param eventId event identifier inside the workflow events definition with predicates, rules, etc
     * @param time    execution time
     * @return this workflow instance
     */
    WorkflowInstance addEvent(String eventId, LocalDateTime time);

    /**
     * Plans event execution at the given time.
     *
     * @param eventId           event identifier inside the workflow events definition with predicates, rules, etc
     * @param time              execution time
     * @param runAsCurrentUser  whether the event runs as the current user
     * @param params            additional event parameters
     * @return this workflow instance
     */
    WorkflowInstance addEvent(String eventId, LocalDateTime time, boolean runAsCurrentUser, Map params);

    /**
     * Plans an event for immediate execution.
     *
     * @param eventId           event identifier inside the workflow events definition with predicates, rules, etc
     * @param runAsCurrentUser  whether the event runs as the current user
     * @param params            additional event parameters
     * @return this workflow instance
     */
    WorkflowInstance addEvent(String eventId, boolean runAsCurrentUser, Map params);

    /**
     * Called internally from the event processor to apply a planned event.
     *
     * @param eventId event identifier inside the workflow events definition
     * @return definition of the resulting state, or {@code null} when the event predicates are not satisfied or no transition was applied
     */
    DslState applyEvent(String eventId);

    /**
     * @param tctx transaction context used to load the events
     * @return events pending execution that are due by the current transaction time
     */
    List<? extends MapExt> getPendingEvents(TransactionContext tctx);

    /**
     * @param tctx transaction context used to load the events
     * @return events that have exceeded their retry count
     */
    List<? extends MapExt> getFailedEvents(TransactionContext tctx);

    /**
     * Checks required properties of a workflow item, failing the context when any are missing.
     *
     * @param ctx     entity context to check against
     * @param wfItem  workflow item whose required properties are checked
     */
    void checkRequired(EntityContext ctx, DslWorkflowItem wfItem);

    /**
     * @param wfItem workflow item whose required properties are resolved
     * @return list of required property names, combining static and dynamic requirements
     */
    List<String> findRequired(DslWorkflowItem wfItem);

    /**
     * @return map of available meta info provided by the workflow, or {@code null} when the entity has no workflow
     */
    Map meta();

    /**
     * Object containing business data describing changes and decisions in the workflow, persisted as an appending journal.
     *
     * @return history map (possibly empty), never {@code null}
     */
    Map getHistory();

    /**
     * Persists the current workflow state onto the entity.
     */
    void persistWorkflow();

    /**
     * Sets the next action to process after the current transition completes.
     *
     * @param applyAction action id to process next
     */
    void nextAction(String applyAction);

    /**
     * Sets the target state to transition to during {@link #apply()}.
     *
     * @param state target state name
     */
    void targetState(String state);
}
