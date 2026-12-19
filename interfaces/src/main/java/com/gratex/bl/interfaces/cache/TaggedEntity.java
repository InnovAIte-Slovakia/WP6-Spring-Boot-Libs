// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache;

import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * Wraps a cached entity with its tag for cache-invalidation bookkeeping.
 *
 * <p>The tag is the string representation of the entity's cache key; it is recomputed
 * whenever the entity changes and is used to detect whether a cache entry is still fresh.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 *
 * @param <T> cached entity type
 */
@Getter
@EqualsAndHashCode
public class TaggedEntity<T> {

    /** The wrapped cached entity. */
    private final T entity;

    /** String form of the entity's cache key, or {@code null} when the key is {@code null}. */
    private final String tag;

    /**
     * @param entity the wrapped cached entity
     * @param tag    cache key object converted to its string form
     */
    public TaggedEntity(T entity, Object tag) {
        this.entity = entity;
        this.tag = tag != null ? tag.toString() : null;
    }
}
