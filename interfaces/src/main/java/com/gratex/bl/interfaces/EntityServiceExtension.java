// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces;

import com.gratex.bl.dsl.DslObject;
import com.gratex.rqlAntlr.model.ITraverse;

import java.util.Map;

/**
 * Hooks that let an application adapt the generic CRUD pipeline of an entity service.
 *
 * <p>The service calls the hooks around its generic flow: {@code transform*} convert between the
 * input model and the DB model, {@code before*} run business logic before the workflow and closure
 * logic, {@code contextModel*} narrow the input validation model and {@code beforePersist*} run after
 * the workflow logic and before the entity is persisted.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface EntityServiceExtension {

    /**
     * Transforms the entity loaded from the DB into the result returned by get or find.
     *
     * @param ctx entity context
     * @return transformed entity, or {@code null} to keep the loaded entity
     */
    Map transformGet(EntityContext ctx);

    /**
     * Transforms the RQL query of a find call.
     *
     * @param rql RQL traverse of the query
     * @return transformed traverse
     */
    ITraverse transformRql(ITraverse rql);

    /**
     * Transforms the entity from the input model to the DB model on create.
     *
     * @param entity entity from the request
     * @return entity to persist
     */
    Map transformCreate(Map entity);

    /**
     * Transforms the update patch from the input model to the DB model.
     *
     * @param patch update patch from the request
     * @return transformed patch
     */
    Map transformUpdate(Map patch);

    /**
     * Applies business logic before the workflow and closure logic of create.
     *
     * @param ctx entity context
     */
    void beforeCreate(EntityContext ctx);

    /**
     * Applies business logic before the workflow and closure logic of update.
     *
     * @param ctx entity context
     */
    void beforeUpdate(EntityContext ctx);

    /**
     * Applies business logic before the workflow and closure logic of delete.
     *
     * @param ctx entity context
     */
    void beforeDelete(EntityContext ctx);

    /**
     * Provides a custom model for the create input validation when the default schema model is too
     * lax.
     *
     * @param ctx entity context
     * @return validation model, or {@code null} to use the default model
     */
    DslObject contextModelCreate(EntityContext ctx);

    /**
     * Provides a custom model for the update input validation when the default schema model is too
     * lax.
     *
     * @param ctx entity context
     * @return validation model, or {@code null} to use the default model
     */
    DslObject contextModelUpdate(EntityContext ctx);

    /**
     * Applies business logic after the workflow and closure logic and before the entity is
     * persisted on create.
     *
     * @param ctx entity context
     */
    void beforePersistCreate(EntityContext ctx);

    /**
     * Applies business logic after the workflow and closure logic and before the entity is
     * persisted on update.
     *
     * @param ctx entity context
     */
    void beforePersistUpdate(EntityContext ctx);

    /**
     * Applies business logic after the workflow and closure logic and before the entity is
     * deleted.
     *
     * @param ctx entity context
     */
    void beforePersistDelete(EntityContext ctx);
}
