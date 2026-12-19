// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Accessor contract generated for a concrete {@link MapObject} subclass.
 *
 * <p>An implementation exposes the modelled properties of one entity class through its getters and
 * setters and holds non-modelled ("additional") properties in a string-keyed map. The methods
 * mirror the corresponding {@link java.util.Map} operations, using {@code t} as the receiver. A
 * {@code null} value is treated as an absent property, as in {@link MapObject}.
 *
 * @param <T> concrete entity type whose properties are accessed
 */
public interface IMeta<T> {

    /**
     * Returns the names of all current properties: the modelled properties followed by the
     * non-null additional properties.
     *
     * @param t target object
     * @return the property names
     */
    String[] properties(T t);

    /**
     * Returns the value of a property.
     *
     * @param t        target object
     * @param property property name
     * @return the value, or {@code null} when the property is absent or its value is {@code null}
     */
    Object getValue(T t, String property);

    /**
     * Sets a property. A modelled property is written through its setter; any other name is stored
     * as an additional property.
     *
     * @param t        target object
     * @param property property name
     * @param value    value to set; may be {@code null}
     */
    void setValue(T t, String property, Object value);

    /**
     * Sets a property unconditionally.
     *
     * @param t        target object
     * @param property property name
     * @param value    value to set; may be {@code null}
     * @return the previous value, or {@code null} when the property was absent
     */
    Object replace(T t, String property, Object value);

    /**
     * Replaces a property only when its current value equals {@code oldValue}.
     *
     * @param t        target object
     * @param property property name
     * @param oldValue expected current value
     * @param newValue value to set when the current value matches
     * @return {@code true} when the value was replaced
     */
    boolean replace(T t, String property, Object oldValue, Object newValue);

    /**
     * Sets a property only when it is currently absent.
     *
     * @param t     target object
     * @param key   property name
     * @param value value to set when absent
     * @return the current value, or {@code null} when it was absent and has been set
     */
    Object putIfAbsent(T t, String key, Object value);

    /**
     * Computes and stores a value when the property is absent or {@code null}.
     *
     * @param t               target object
     * @param key             property name
     * @param mappingFunction function producing the value to store
     * @return the current value, or the newly computed and stored value
     */
    Object computeIfAbsent(T t, String key, Function<? super String, ?> mappingFunction);

    /**
     * Recomputes and stores the value when the property is present (non-{@code null}).
     *
     * @param t     target object
     * @param key   property name
     * @param f     function receiving the property name and current value
     * @return the resulting value, or {@code null} when the property was absent
     */
    Object computeIfPresent(T t, String key, BiFunction<? super String, ? super Object, ?> f);

    /**
     * Recomputes the value regardless of presence and stores it.
     *
     * @param t   target object
     * @param key property name
     * @param f   function receiving the property name and current value ({@code null} when absent)
     * @return the newly computed and stored value
     */
    Object compute(T t, String key, BiFunction<? super String, ? super Object, ?> f);

    /**
     * Merges a value into the property: uses {@code value} when the property is absent, otherwise
     * applies {@code f} to the current value and {@code value}.
     *
     * @param t     target object
     * @param key   property name
     * @param value value to merge
     * @param f     merge function receiving the current value and {@code value}
     * @return the stored value
     */
    Object merge(T t, String key, Object value, BiFunction<? super Object, ? super Object, ?> f);

    /**
     * Tests whether any property currently equals the given value, using
     * {@link java.util.Objects#equals(Object, Object)}.
     *
     * @param t     target object
     * @param value value to look for
     * @return {@code true} when a matching property exists
     */
    boolean containsValue(T t, Object value);

    /**
     * Removes one property whose current value equals the given value.
     *
     * @param t     target object
     * @param value value identifying the property to remove
     * @return {@code true} when a property was removed
     */
    boolean remove(T t, Object value);

    /**
     * Returns the number of properties with a non-{@code null} value.
     *
     * @param t target object
     * @return the property count
     */
    int size(T t);

    /**
     * Tells whether no property has a non-{@code null} value.
     *
     * @param t target object
     * @return {@code true} when every property is absent or {@code null}
     */
    boolean isEmpty(T t);

    /**
     * Performs the given action for every non-{@code null} modelled property and for every
     * additional-property entry.
     *
     * @param t      target object
     * @param action action to perform
     */
    void forEach(T t, BiConsumer<? super String, ? super Object> action);

    /**
     * Recomputes every property value with the given function. Modelled properties are only visited
     * when non-{@code null}.
     *
     * @param t        target object
     * @param function function receiving the property name and current value
     */
    void replaceAll(T t, BiFunction<? super String, ? super Object, ?> function);

    /**
     * Clears every modelled property and the additional-property map.
     *
     * @param t target object
     */
    void clear(T t);

}
