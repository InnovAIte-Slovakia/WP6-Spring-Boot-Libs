// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces;

import java.util.Map;

/**
 * Context that carries arbitrary named values.
 *
 * <p>It is the base contract of the execution, rule, transaction, workflow and entity-option
 * contexts. Values are kept in the {@link #extensions() extensions} map:
 * {@link #set(String, Object)} stores or removes them and {@link #get(String)} reads them back.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface DynamicContext {

    /**
     * Returns the live map of stored values; callers may read and mutate the returned map directly.
     *
     * @return extensions map
     */
    Map<String, Object> extensions();

    /**
     * Stores a value under the given name.
     *
     * @param name  entry name
     * @param value value to store; implementations remove the entry when the value is
     *              {@code null}
     * @return this context, for chaining
     */
    DynamicContext set(String name, Object value);

    /**
     * Returns the value stored under the given name.
     *
     * @param name entry name
     * @return stored value, or {@code null} when no value is stored
     */
    Object get(String name);
}
