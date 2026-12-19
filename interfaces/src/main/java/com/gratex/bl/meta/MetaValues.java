// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta;

import lombok.RequiredArgsConstructor;

import java.util.AbstractCollection;
import java.util.Iterator;

/**
 * A {@link java.util.Collection} view of the non-null property values of an object, backed by an
 * {@link IMeta} accessor.
 *
 * <p>The iterator skips properties whose value is {@code null}. {@link Iterator#remove()} removes
 * the currently iterated property by key through the owning {@link MapObject};
 * {@link #remove(Object)} follows {@link java.util.Collection} semantics and removes a property by
 * its value.
 *
 * @param <T> concrete {@link MapObject} type whose property values are exposed
 */
@RequiredArgsConstructor
public class MetaValues<T extends MapObject> extends AbstractCollection<Object> {

    /** Object whose property values are exposed. */
    private final T obj;
    /** Accessor used to read and remove properties. */
    private final IMeta<T> meta;

    /**
     * Returns an iterator over the non-null property values.
     *
     * @return the iterator
     */
    @Override
    public Iterator<Object> iterator() {
        return new MetaViewIterator<>(obj, meta) {
            @Override
            protected Object toElement(String property, Object value) {
                return value;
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
     * @return {@code true} when the collection is empty
     */
    @Override
    public boolean isEmpty() {
        return meta.isEmpty(obj);
    }

    /**
     * Clears all modelled properties and the additional-property map.
     */
    @Override
    public void clear() {
        meta.clear(obj);
    }

    /**
     * Tells whether some property has the given value.
     *
     * @param o value to look for
     * @return {@code true} when a property matches; {@code false} for {@code null}
     */
    @Override
    public boolean contains(Object o) {
        if (o == null) {
            return false;
        }
        return meta.containsValue(obj, o);
    }

    /**
     * Removes one property whose value equals the given value.
     *
     * @param o value identifying the property to remove
     * @return {@code true} when a property was removed; {@code false} for {@code null}
     */
    @Override
    public boolean remove(Object o) {
        if (o == null) {
            return false;
        }
        return meta.remove(obj, o);
    }
}
