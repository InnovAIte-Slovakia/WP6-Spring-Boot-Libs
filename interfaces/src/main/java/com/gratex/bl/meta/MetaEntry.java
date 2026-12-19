// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta;

import lombok.AllArgsConstructor;

import java.util.Map;

/**
 * A {@link Map.Entry} for one property of an object, backed by an {@link IMeta} accessor.
 *
 * <p>The entry holds a value snapshot captured when it was created. {@link #setValue(Object)}
 * updates that snapshot and writes the new value through to the object.
 *
 * @param <T> type of the backing object
 */
@AllArgsConstructor
public class MetaEntry<T> implements Map.Entry<String, Object> {

    /** The object whose property this entry represents. */
    protected final T obj;
    /** Accessor used to write values back to {@link #obj}. */
    protected final IMeta<T> meta;
    /** Property name. */
    protected final String key;

    /** Current value snapshot for {@link #key}. */
    protected Object data;

    /**
     * Returns the property name.
     *
     * @return the property name
     */
    @Override
    public String getKey() {
        return key;
    }

    /**
     * Returns the value snapshot of this entry.
     *
     * @return the cached value
     */
    @Override
    public Object getValue() {
        return data;
    }

    /**
     * Writes the new value through to the backing object and updates this entry's snapshot.
     *
     * @param value new value
     * @return the previous cached value
     */
    @Override
    public Object setValue(Object value) {
        Object t = data;
        data = value;
        meta.setValue(obj, key, value);
        return t;
    }

    /**
     * Compares this entry with another map entry by key and value.
     *
     * @param o object to compare with
     * @return {@code true} when {@code o} is a map entry with an equal key and value
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Map.Entry e2)) return false;

        return (this.getKey() == null ? e2.getKey() == null : this.getKey().equals(e2.getKey())) &&
                (this.getValue() == null ? e2.getValue() == null : this.getValue().equals(e2.getValue()));
    }

    /**
     * Returns a hash code combining the key and value, as prescribed by {@link Map.Entry}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return (this.getKey() == null ? 0 : this.getKey().hashCode()) ^
                (this.getValue() == null ? 0 : this.getValue().hashCode());
    }
}
