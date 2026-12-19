// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

import com.gratex.bl.interfaces.EntityContext;

import java.util.Map;

/**
 * Contract for batch processors that execute asynchronously on a batch instance.
 *
 * <p>The framework calls {@link #runAsync} after a batch instance is created, allowing the
 * processor to schedule asynchronous work tied to the instance.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface BatchExecutionEvent {

    /**
     * Runs asynchronous work for the batch instance.
     *
     * @param ctx     entity context of the batch instance
     * @param context batch-specific context map
     */
    void runAsync(EntityContext ctx, Map context);
}
