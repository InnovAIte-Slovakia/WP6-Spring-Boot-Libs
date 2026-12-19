// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.service;

import com.gratex.bl.interfaces.EntityContext;
import com.gratex.bl.interfaces.persistence.AnyQuery;
import lombok.Getter;
import lombok.Setter;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;

/**
 * Options for get and find operations.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
public class GetOptions extends CoreEntityOptions {

    /** Projection applied in the query when reading only a subset of properties. */
    private AnyQuery query;

    /** Unique schema name used as a key in the schema cache; overrides the default schema name and must be used with a custom model. */
    private String schemaName;

    /** Controller URL that returns the get entity URL, used to calculate the {@code dmsUrl} property. */
    private String entityUrl;

    /** Set to {@code true} as an output flag when the entity was not modified. */
    private boolean notModified;

    /** When {@code true} (default), the output is validated against the schema. */
    private boolean validateOutput = true;

    /** When {@code true} (default), all properties not defined in the model are removed from the output. */
    private boolean removeByModel = true;

    /** When {@code true}, security permissions are ignored for this evaluation of get. */
    private boolean noSecurity = false;

    /** When {@code true} (default), enum values are resolved to their display representation. */
    private boolean resolveEnums = true;

    /** When {@code true} (default), {@code _meta} information is included in the response. */
    private boolean meta = true;

    /** Custom data provider closure, allowing data to be sourced from multiple providers. */
    private Function<EntityContext, Collection<? extends Map>> provider;
}
