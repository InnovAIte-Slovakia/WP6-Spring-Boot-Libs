// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache;

import com.gratex.bl.utils.Traversable;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Typed enum cache that is also {@link Traversable}, allowing iteration over its entities.
 *
 * <p>Adds lookup-by-index and filtered-find operations to {@link TypedEnumCache}</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 *
 * @param <T> entity type
 */
public interface TraversableTypedEnumCache<T> extends TypedEnumCache<T>, Traversable<T> {

    /**
     * @return SHA-512 base64 tag computed from all entity tags, or {@code null} before initialization
     */
    String tag();

    /**
     * @param filter predicate that returned entities must match
     * @return entities matching the filter, in insertion order
     */
    List<T> find(Predicate<? super T> filter);

    /**
     * Invokes the given block for each entity matching the filter.
     *
     * @param filter predicate that entities must match
     * @param block  consumer invoked once per matching entity
     */
    void find(Predicate<? super T> filter, Consumer<? super T> block);

    /**
     * @param options search-mode flags restricting which versions are visible
     * @param filter  predicate that returned entities must match
     * @return entities matching both the search modes and the filter
     */
    List<T> find(EnumSet<EnumSearchMode> options, Predicate<? super T> filter);

    /**
     * Invokes the given block for each entity matching the filter and search modes.
     *
     * @param options search-mode flags restricting which versions are visible
     * @param filter  predicate that entities must match
     * @param block   consumer invoked once per matching entity
     */
    void find(EnumSet<EnumSearchMode> options, Predicate<? super T> filter, Consumer<? super T> block);

    /**
     * @param index secondary index name
     * @param value value to match
     * @return entities whose indexed value matches the given value
     */
    List<T> lookup(String index, Object value);
}
