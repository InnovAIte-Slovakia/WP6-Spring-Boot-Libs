// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache;

import com.gratex.bl.utils.Pair;

import java.util.Map;
import java.util.Set;

/**
 * Enum-cache provider that loads entities on demand rather than all at once.
 *
 * <p>Primarily used for fast entity lookup and resolving display names. The application
 * can configure a limit on the number of entities held in the cache to control the
 * memory footprint of the running application.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 *
 * @param <T> entity type
 */
public interface EnumCachePartialProvider<T> extends EnumCacheProvider<T> {

    /**
     * Loads a single entity by its unique code.
     *
     * @param entityId unique entity code
     * @return entity loaded by the given code
     */
    T load(Object entityId);

    /**
     * Looks up an entity by the given secondary index and value.
     *
     * @param indexName name of the index to consult
     * @param value     value to match
     * @return key-value pair for the matched entity
     */
    default Pair<String, T> load(String indexName, Object value) {
        throw new UnsupportedOperationException();
    }

    /**
     * @param codes set of unique entity codes
     * @return map from code to loaded entity for every code that exists
     */
    Map<Object, T> load(Set<Object> codes);

}
