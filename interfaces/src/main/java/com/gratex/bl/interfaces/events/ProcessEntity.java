// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

import com.gratex.bl.interfaces.EntityContext;

/**
 * Handler invoked through the {@code coreProcessEntityEventHandler} event bean.
 *
 * <p>Implementations perform custom processing for an entity, typically triggered by an event
 * queued on the entity itself.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface ProcessEntity {

    /**
     * Processes the entity in the given context.
     *
     * @param ctx execution context carrying the entity
     */
    void process(EntityContext ctx);
}
