// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.interfaces.EntityContext;
import com.gratex.bl.interfaces.RuleContext;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.object.MapExt;

import java.util.Map;

/**
 * Traverses entity data applying rule contexts.
 *
 * <p>The default implementation ({@code ObjectTraverse}) navigates the entity model structure
 * and invokes the rule engine for each traversed property and record.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface EntityTraverse {

    /**
     * Applies the rule context starting from the given root model.
     *
     * @param ctx       transaction context
     * @param rec       raw record traversed from the database
     * @param entity    entity map being traversed
     * @param rootModel model at the root of the traversal
     * @return rule context of the last applied rule
     */
    RuleContext apply(TransactionContext ctx, Map rec, MapExt entity, DslObject rootModel);

    /**
     * Applies the rule context using the entity's own model.
     *
     * @param ctx   transaction context
     * @param rec   raw record traversed from the database
     * @param entity entity map being traversed
     * @return rule context of the last applied rule
     */
    RuleContext apply(TransactionContext ctx, Map rec, MapExt entity);

    /**
     * Applies the rule context to the data of an entity context.
     *
     * @param ctx  entity context providing the transaction and scope
     * @param data data map to traverse
     * @return rule context of the last applied rule
     */
    RuleContext apply(EntityContext ctx, Map data);
}
