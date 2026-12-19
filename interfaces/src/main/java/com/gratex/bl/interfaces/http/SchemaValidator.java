// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.http;

import java.util.Map;
import java.util.function.Function;

/**
 * Validates JSON payloads against JSON schemas and caches compiled schemas for reuse.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface SchemaValidator {

    /**
     * Validates JSON data against the named schema, loading the schema from the file system or classpath if it is not yet cached.
     *
     * @param sch schema identification
     * @param any JSON data to validate
     * @return the validated JSON node
     */
    Object validate(String sch, Object any);

    /**
     * Validates JSON data against the named schema, loading the schema from the dynamic provider or fallback if it is not cached.
     *
     * @param sch             schema identification
     * @param any             JSON data to validate
     * @param dynamicSchema   schema provider invoked when the schema is not cached
     * @param input           {@code true} when the data comes from the client, {@code false} for server-provided data
     * @return the validated JSON node
     */
    Object validate(String sch, Object any, Function<String, Map> dynamicSchema, boolean input);

    /**
     * Returns the raw schema document previously stored under the given identification.
     *
     * @param sch schema identification
     * @return schema JSON document, or {@code null} when not cached
     */
    Object get(String sch);

    /**
     * Compiles and stores a schema document under the given identification.
     *
     * @param sch  schema identification
     * @param node schema JSON document
     * @return the compiled schema
     */
    Object add(String sch, Object node);

    /**
     * Converts a schema definition map to the JSON document format used by the validator.
     *
     * @param map schema definition from the schema generator
     * @return JSON document equivalent of the map
     */
    Object fromMap(Object map);

    /**
     * Removes the schema with the given identification from the cache.
     *
     * @param sch schema identification
     */
    void releaseCache(String sch);
}
