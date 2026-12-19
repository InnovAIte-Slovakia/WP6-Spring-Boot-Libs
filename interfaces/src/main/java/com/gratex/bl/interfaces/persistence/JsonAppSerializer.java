// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Provides the Jackson {@link ObjectMapper} used to (de)serialize application data.
 *
 * <p>Implemented by {@code JacksonReadModule}, which configures the mapper with the type
 * resolvers and modules registered for the application's entity model.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface JsonAppSerializer {

    /**
     * @return the configured Jackson object mapper
     */
    ObjectMapper getMapper();
}
