// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.http;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cached entry of a single transaction in the {@link TransactionCache}, identifying whether the previous call succeeded or failed.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TransactionCacheEntry {

    /** Unique cache key, typically derived from the client call id and optionally the entity id. */
    private Object cacheId;

    /** {@code true} when the previous call for this cache key ended with an error. */
    private boolean error;

    /** Id of the entity the cache entry refers to. */
    private String entityId;
}
