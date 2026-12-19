// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.interfaces.TransactionContext;

import java.util.Map;

/**
 * Traverses a raw record, converting each value according to the property model.
 *
 * <p>Implemented by {@code MapTraverse}, which fills non-persistent properties using the
 * property type definitions.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface MapperTraverse {

    /**
     * Maps the raw record values according to the given model item.
     *
     * @param ctx  transaction context
     * @param rec  raw record traversed from the database
     * @param model property model item of the current value
     */
    void apply(TransactionContext ctx, Map rec, DslModelItem model);
}
