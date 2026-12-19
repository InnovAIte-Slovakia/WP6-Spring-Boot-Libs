// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence.dms;

import java.util.List;
import java.util.Set;

/**
 * Determines which file paths should be indexed by a given collection.
 *
 * <p>Implemented by database-specific index providers that map logical collection names
 * to the list of document paths to extract text from.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface DmsDbFilter {

    /**
     * Returns the set of document paths to index for the given collection, or {@code null}
     * to index all paths.
     *
     * @param collection collection name
     * @return set of path lists to index, or {@code null} for all paths
     */
    Set<List<String>> test(String collection);
}
