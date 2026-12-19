// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta;

import lombok.RequiredArgsConstructor;

import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

/**
 * A {@link java.util.Set} view of the non-null properties of an object as
 * {@link Map.Entry} objects, backed by an {@link IMeta} accessor.
 *
 * <p>Each returned entry is a {@link MetaEntry} that caches the property value and writes changes
 * back to the object. Properties with a {@code null} value are skipped. Removal delegates to
 * {@link MapObject#remove(Object)}, so an additional-property entry is dropped from the raw
 * additional map.
 *
 * @param <T> concrete {@link MapObject} type whose properties are exposed
 */
@RequiredArgsConstructor
public class MetaSet<T extends MapObject> extends AbstractSet<Map.Entry<String, Object>> {

    /** Object whose properties are exposed. */
    private final T obj;
    /** Accessor used to read and modify properties. */
    private final IMeta<T> meta;

    /**
     * Returns an iterator over the non-null properties as entries.
     *
     * @return the iterator
     */
    @Override
    public Iterator<Map.Entry<String, Object>> iterator() {
        return new MetaViewIterator<>(obj, meta) {

            @Override
            protected Map.Entry<String, Object> toElement(String property, Object value) {
                return new MetaEntry<>(obj, meta, property, value);
            }
        };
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
     * Clears all modelled properties and the additional-property map.
     */
    @Override
    public void clear() {
        meta.clear(obj);
    }

    /**
     * Tells whether an entry with the same key and current value exists.
     *
     * @param o object to test
     * @return {@code true} when {@code o} is an entry with a {@link String} key whose current
     *         non-null value equals the entry value
     */
    @Override
    public boolean contains(Object o) {
        if (o instanceof Map.Entry<?, ?> e && e.getKey() instanceof String k) {
            Object v = meta.getValue(obj, k);
            return v != null && Objects.equals(v, e.getValue());
        }
        return false;
    }

    /**
     * Removes the property described by the given entry when its current value matches.
     *
     * <p>The property is removed through the owning {@link MapObject}: a modelled property is
     * cleared and an additional-property entry is dropped from the raw additional map.
     *
     * @param o entry to remove
     * @return {@code true} when an entry with a {@link String} key and matching non-null value was
     *         removed
     */
    @Override
    public boolean remove(Object o) {
        if (o instanceof Map.Entry<?, ?> e && e.getKey() instanceof String k) {
            Object v = meta.getValue(obj, k);
            if (v != null && Objects.equals(v, e.getValue())) {
                obj.remove(k);
                return true;
            }
        }
        return false;
    }
}
