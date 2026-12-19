// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.workflow;

import com.gratex.bl.interfaces.EntityContext;
import com.gratex.bl.model.WorkflowModel;
import com.gratex.bl.object.MapExt;

import java.util.List;
import java.util.Map;

/**
 * Manages workflow models, state and action collections, and the lifecycle of workflow instances.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface WorkflowEngine {

    /**
     * @param workflowId bean name of the workflow model
     * @return workflow model for the given id
     */
    WorkflowModel model(String workflowId);

    /**
     * @param workflowIds list of workflow bean names
     * @return map of state definitions keyed by state id, collected from the given workflows
     */
    Map<String, Map> collectStates(List<String> workflowIds);

    /**
     * @param workflowIds list of workflow bean names
     * @return map of action definitions keyed by action id, collected from the given workflows
     */
    Map<String, Map> collectActions(List<String> workflowIds);

    /**
     * Finds and starts the first workflow from the list eligible by applying {@code start.predicates}, without immediately applying the transition.
     *
     * @param workflowIds list of workflow bean names
     * @param ctx         entity context
     * @return the created workflow instance, or {@code null} when no workflow is eligible
     */
    WorkflowInstance init(List<String> workflowIds, EntityContext ctx);

    /**
     * Finds the first workflow eligible by {@code start.predicates} and applies the start transition.
     *
     * @param workflowIds list of workflow bean names
     * @param ctx         entity context
     * @return the created and applied workflow instance, or {@code null} when no workflow is eligible
     */
    WorkflowInstance start(List<String> workflowIds, EntityContext ctx);

    /**
     * Finds the first workflow eligible by {@code start.predicates} and applies the start transition, using the given root entity value.
     *
     * @param workflowIds list of workflow bean names
     * @param ctx         entity context
     * @param value       root entity value
     * @return the created and applied workflow instance, or {@code null} when no workflow is eligible
     */
    WorkflowInstance start(List<String> workflowIds, EntityContext ctx, MapExt value);

    /**
     * Loads an existing workflow instance from the entity in the given context.
     *
     * @param ctx  entity context whose value map contains the workflow state
     * @param value root entity value
     * @return loaded workflow instance
     */
    WorkflowInstance load(EntityContext ctx, MapExt value);

    /**
     * Loads an existing workflow instance from the entity in the given context.
     *
     * @param ctx entity context whose value map contains the workflow state
     * @return loaded workflow instance
     */
    WorkflowInstance load(EntityContext ctx);

    /**
     * Adds workflow meta information (available actions, update info) to the {@code _meta} of the entity in the given context.
     *
     * @param ctx entity context of the entity being read
     * @return loaded workflow instance, or {@code null} when the entity has no workflow
     */
    WorkflowInstance addMeta(EntityContext ctx);
}
