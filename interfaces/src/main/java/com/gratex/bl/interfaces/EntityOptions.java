// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces;

import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.object.MapExt;
import org.bson.conversions.Bson;

/**
 * Options passed from the controller or service into the entity service for a single call.
 *
 * <p>They describe the model to use, the calling controller, the server-side filter and the parent
 * or root entity of the call. Arbitrary values can be attached through {@link DynamicContext}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface EntityOptions extends DynamicContext {

    /**
     * @return model used to generate the schema; overrides the default model of the entity and must
     * be used together with a custom schema name, or {@code null} to keep the default
     */
    DslObject getModel();

    /**
     * @return arbitrary metadata provided by the calling controller, or {@code null}
     */
    Object getTypeInfo();

    /**
     * @return additional server-side filter appended to the query, or {@code null}
     */
    Bson getServerFilter();

    /**
     * @return parent entity id provided by the controller, or {@code null}
     */
    String getParentId();

    /**
     * @return parent property name provided by the controller, or {@code null}
     */
    String getParentProperty();

    /**
     * @return root entity id provided by the controller, or {@code null}
     */
    String getRootEntityId();

    /**
     * @return root entity provided by the controller, or {@code null}
     */
    MapExt getRootEntity();

    /**
     * @return {@code true} only when the call comes directly from a controller; should be set for
     * internal controller usage to get controller-specific behaviour and error handling
     */
    boolean isPrimaryController();

    /**
     * @return {@code true} when the options describe a projection (partial model) rather than the
     * full entity
     */
    boolean isProjection();
}
