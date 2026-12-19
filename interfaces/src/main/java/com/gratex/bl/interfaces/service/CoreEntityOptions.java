// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.service;

import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.interfaces.EntityOptions;
import com.gratex.bl.object.MapExt;
import lombok.Getter;
import lombok.Setter;
import org.bson.conversions.Bson;

/**
 * Base map-backed implementation of {@link EntityOptions}.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
public class CoreEntityOptions extends CoreDynamicContext implements EntityOptions {

    /** Arbitrary metadata provided by the calling controller for service configuration. */
    private Object typeInfo;

    /** Model used to generate the schema and validate the entity. */
    private DslObject model;

    /** Additional server-side filter appended to the query. */
    private Bson serverFilter;

    /** Parent entity id provided by the controller. */
    private String parentId;

    /** Parent property name provided by the controller. */
    private String parentProperty;

    /** Root entity id provided by the controller. */
    private String rootEntityId;

    /** Root entity provided by the controller. */
    private MapExt rootEntity;

    /** When {@code true}, only valid for calls coming directly from a controller. Should be set for internal controller usage to provide specific behaviour and error handling. */
    private boolean primaryController;

    /**
     * Returns {@code false} since this class does not describe a projection.
     *
     * @return {@code false}
     */
    @Override
    public boolean isProjection() {
        return false;
    }
}
