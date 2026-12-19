// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache;

import java.util.Collection;
import java.util.Collections;

/**
 * Defines a secondary index over the entities in an enum cache.
 *
 * <p>A cache index maps a key extracted from each entity to one or more values, allowing
 * lookups by attributes other than the primary unique id.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 *
 * @param <U> key type extracted from the source entity
 * @param <V> indexed value type
 */
public interface CacheIndex<U, V> {

    /**
     * @return name of this index
     */
    String getName();

    /**
     * @param u source entity key
     * @return single value extracted from the key, or {@code null} when none applies
     */
    default V value(U u) {
        return null;
    }

    /**
     * @param u source entity key
     * @return collection of values extracted from the key, or {@code null} when
     *         {@link #value(Object)} returns {@code null}
     */
    default Collection<V> values(U u) {
        V v = value(u);
        if (v == null) return null;
        return Collections.singletonList(v);
    }

    /**
     * @return {@code true} when this index guarantees uniqueness of its values
     */
    boolean isUnique();
}
