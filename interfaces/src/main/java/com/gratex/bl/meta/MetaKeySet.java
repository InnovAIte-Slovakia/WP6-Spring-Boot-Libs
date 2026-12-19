// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta;

import lombok.RequiredArgsConstructor;

import java.util.AbstractSet;
import java.util.Iterator;

/**
 * A {@link java.util.Set} view of the property names of an object, backed by an {@link IMeta}
 * accessor.
 *
 * <p>The iterator skips properties whose value is {@code null}, so the set exposes only names of
 * non-null properties. Removal delegates to {@link MapObject#remove(Object)}: a modelled property
 * is cleared (set to {@code null}) and an additional-property entry is dropped from the raw
 * additional map.
 *
 * @param <T> concrete {@link MapObject} type whose property names are exposed
 */
@RequiredArgsConstructor
public class MetaKeySet<T extends MapObject> extends AbstractSet<String> {

    /** Object whose property names are exposed. */
    private final T obj;
    /** Accessor used to read and enumerate properties. */
    private final IMeta<T> meta;

    /**
     * Returns an iterator over the non-null property names.
     *
     * @return the iterator
     */
    @Override
    public Iterator<String> iterator() {
        return new MetaViewIterator<>(obj, meta) {

            @Override
            protected String toElement(String property, Object value) {
                return property;
            }
        };
    }

    /**
     * Returns the number of non-null properties.
     *
     * @return the size
     */
    @Override
    public int size() {
        return meta.size(obj);
    }

    /**
     * Tells whether no property has a non-null value.
     *
     * @return {@code true} when the set is empty
     */
    @Override
    public boolean isEmpty() {
        return meta.isEmpty(obj);
    }

    /** Clears all modelled properties and the additional-property map. */
    @Override
    public void clear() {
        meta.clear(obj);
    }

    /**
     * Tells whether the given name identifies a non-null property.
     *
     * @param o name to test
     * @return {@code true} when {@code o} is a {@link String} naming a non-null property
     */
    @Override
    public boolean contains(Object o) {
        return o instanceof String key && meta.getValue(obj, key) != null;
    }

    /**
     * Removes the named property through the owning {@link MapObject}. A modelled property is
     * cleared (set to {@code null}); an additional-property entry is removed from the raw
     * additional map.
     *
     * @param o name to remove
     * @return {@code true} when {@code o} is a {@link String} and the property had a non-null value
     */
    @Override
    public boolean remove(Object o) {
        return o instanceof String key && obj.remove(key) != null;
    }
}
