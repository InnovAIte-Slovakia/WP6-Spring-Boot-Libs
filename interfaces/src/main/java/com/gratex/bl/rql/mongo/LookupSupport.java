// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.rql.mongo;

import com.gratex.bl.dsl.DslObject;

/**
 * Resolves RQL lookups and model paths against a repository.
 */
public interface LookupSupport {

    /**
     * @return the given path when present in the model, otherwise its closest
     * ancestor path that is a reference
     */
    String modelPath(DslObject model, String path);

    /**
     * @return lookup target info for the given lookup definition
     */
    LookupOut lookup(LookupIn lookupIn);
}
