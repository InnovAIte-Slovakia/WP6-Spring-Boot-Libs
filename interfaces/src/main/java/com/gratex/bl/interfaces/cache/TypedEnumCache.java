// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Cache for entities of a specific type, supporting look-up by unique code, by search-mode
 * flags, and by secondary index.
 *
 * <p>Provides both find methods (which return {@code null} when an entity is not found, with
 * search-mode variants additionally applying visibility filtering) and get methods (which
 * throw when a single entity does not exist).</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 *
 * @param <T> entity type
 */
public interface TypedEnumCache<T> {

    /**
     * @param code unique entity code
     * @return entity matching the code, or {@code null} when not found
     */
    T find(Object code);

    /**
     * @param options search-mode flags restricting which versions are visible
     * @param code    unique entity code
     * @return entity matching the code and search modes, or {@code null} when not visible
     */
    T find(EnumSet<EnumSearchMode> options, Object code);

    /**
     * @param code unique entity code
     * @return tagged entity wrapping the match, or {@code null} when not found
     */
    TaggedEntity<T> findWithTag(Object code);

    /**
     * @param code unique entity code
     * @return entity with the given code, or {@code null} when not visible
     */
    T get(Object code);

    /**
     * @param code unique entity code
     * @return tagged entity wrapping the match, or {@code null} when not visible
     */
    TaggedEntity<T> getWithTag(Object code);

    /**
     * @param options search-mode flags restricting which versions are visible
     * @param code    unique entity code
     * @return entity with the given code and search modes, or {@code null} when not visible
     */
    T get(EnumSet<EnumSearchMode> options, Object code);

    /**
     * @param options search-mode flags restricting which versions are visible
     * @param code    unique entity code
     * @return tagged entity wrapping the match, or {@code null} when not visible
     */
    TaggedEntity<T> getWithTag(EnumSet<EnumSearchMode> options, Object code);

    /**
     * @param options search-mode flags restricting which versions are visible
     * @param codes   set of unique entity codes
     * @return map from code to entity for every code that exists and is visible
     */
    Map<Object, T> get(EnumSet<EnumSearchMode> options, Set<Object> codes);

    /**
     * @param codes set of unique entity codes
     * @return map from code to entity for every code that exists
     */
    Map<Object, T> get(Set<Object> codes);

    /**
     * Releases all entities of this cache type from memory and notifies listeners.
     */
    void release();

    /**
     * Releases the entity with the given code from memory and notifies listeners.
     *
     * @param code unique code of the entity to release
     */
    void release(Object code);

    /**
     * @param index secondary index name
     * @param value value to match
     * @return single matching entity, or {@code null} when no match exists
     */
    T lookupFirst(String index, Object value);
}
