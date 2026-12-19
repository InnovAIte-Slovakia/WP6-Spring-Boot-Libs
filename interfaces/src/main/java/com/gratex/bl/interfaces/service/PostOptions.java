// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.service;

import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.interfaces.EntityContext;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Options for a custom post method invocation.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
public class PostOptions extends CoreEntityOptions {

    /** Model used to validate the request payload. */
    private DslObject request;

    /** Model used to validate the response. */
    private DslObject response;

    /** Post method closure, executed with the entity context as parameter, returning the calculated result. */
    private Function<EntityContext, Object> closure;

    /**
     * Optional permissions evaluated for the post method; use only when controller permissions are too lax.
     * The permission type is {@code execute} and contains only tokens unrelated to input data.
     */
    private Map<String, List<String>> permissions;

    /** Human-readable description of the post method. */
    private String description;

    /** References declared by the post method. */
    private List<String> references;

    /** Allowed clients for the post method. */
    private List<String> clients;
}
