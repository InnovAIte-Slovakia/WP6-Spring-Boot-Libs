// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.service;

import com.gratex.bl.interfaces.DynamicContext;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Map-backed {@link DynamicContext} implementation used as the base of the core execution, rule,
 * transaction, workflow and entity-option contexts.
 *
 * <p>Arbitrary data is kept in the {@link #extensions()} map, which is initialized eagerly and is
 * never {@code null}; {@link #setExtensions(Map)} with {@code null} restores a fresh empty map, and
 * {@link #set(String, Object)} with a {@code null} value removes the entry. Only
 * {@link #set(String, Object)} is fluent (it returns this context).</p>
 *
 * <p>The two {@code propertyMissing} methods keep the Groovy dynamic-property convention: Groovy
 * callers can read and write arbitrary properties ({@code ctx.foo = value} / {@code ctx.foo})
 * and those calls are routed through them even though the class is now written in Java
 * (the Groovy runtime resolves {@code propertyMissing} by name on any class).</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public class CoreDynamicContext implements DynamicContext {

    /** Any other data are stored in this generic map; it is initialized eagerly and never null. */
    private Map<String, Object> extensions = new LinkedHashMap<>();

    /**
     * Returns the live extensions map; callers may mutate it directly.
     *
     * @return extensions map, never {@code null}
     */
    @Override
    public Map<String, Object> extensions() {
        return extensions;
    }

    /**
     * Replaces the extensions map.
     *
     * @param extensions new map, kept by reference; {@code null} restores a fresh empty map
     */
    public void setExtensions(Map<String, Object> extensions) {
        if (extensions == null) {
            this.extensions = new LinkedHashMap<>();
            return;
        }
        this.extensions = extensions;
    }

    /**
     * Stores a value, removing the entry when the value is {@code null}.
     *
     * @param name  entry name
     * @param value value to store, {@code null} removes the entry
     * @return this context
     */
    @Override
    public CoreDynamicContext set(String name, Object value) {
        if (value == null) {
            extensions.remove(name);
        } else {
            extensions.put(name, value);
        }
        return this;
    }

    /**
     * Stores the dynamically assigned Groovy property and returns this context.
     *
     * @param name  property name
     * @param value property value, {@code null} removes the entry
     * @return this context
     */
    public CoreDynamicContext propertyMissing(String name, Object value) {
        return set(name, value);
    }

    /**
     * Returns the stored value for the name.
     *
     * @param name entry name
     * @return stored value, or {@code null} when absent
     */
    @Override
    public Object get(String name) {
        return extensions.get(name);
    }

    /**
     * Returns the dynamically read Groovy property, or {@code null} when it is absent.
     *
     * @param name property name
     * @return stored value or {@code null}
     */
    public Object propertyMissing(String name) {
        return get(name);
    }
}
