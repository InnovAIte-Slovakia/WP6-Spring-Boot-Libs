// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence.event;

import com.gratex.bl.dsl.DslObject;

/**
 * Provides the model structure of an event payload.
 *
 * <p>Implemented by {@code SqlEventStructure} and {@code MongoEventStructure}, which
 * wrap the event model with database-specific metadata.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface EventStructure {

    /**
     * @return model describing the event structure
     */
    DslObject getStructure();
}
