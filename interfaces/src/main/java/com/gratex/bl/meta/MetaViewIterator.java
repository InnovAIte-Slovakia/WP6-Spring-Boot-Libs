// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Shared iterator over the non-null properties of a {@link MapObject}, backed by its {@link IMeta}
 * accessor.
 *
 * <p>Subclasses project each visited property into a key, a value or a {@link java.util.Map.Entry}
 * through {@link #toElement(String, Object)}. Properties whose value is {@code null} are skipped.
 * The property-name snapshot is taken when the iterator is created, so structural changes made to
 * the object afterward are only partially visible: the iterator is weakly consistent and not
 * fail-fast.
 *
 * <p>Removal delegates to {@link MapObject#remove(Object)}, which clears a modelled property and
 * drops an additional-property entry from the raw additional map.
 *
 * @param <T> concrete {@link MapObject} type whose properties are iterated
 * @param <R> element type produced by the iterator
 */
public abstract class MetaViewIterator<T extends MapObject, R> implements Iterator<R> {

    /** Object whose properties are iterated. */
    protected final T obj;

    /** Accessor of {@link #obj}; must be the object's own accessor. */
    protected final IMeta<T> meta;

    /** Property-name snapshot taken when the iterator was created. */
    private final String[] props;

    /** Current position in {@link #props}; {@code -1} before the first advance. */
    private int cursor = -1;

    /** Index of the last property returned by {@link #next()}, or {@code -1}. */
    private int lastReturned = -1;

    /** Value read for {@link #cursor}, or {@code null} before the first advance and once exhausted. */
    private Object current;

    /** Whether {@link #current} points at a property that {@link #next()} has not returned yet. */
    private boolean hasNext;

    /**
     * Creates an iterator over the current non-null properties of {@code obj}.
     *
     * @param obj  object whose properties are iterated
     * @param meta accessor of {@code obj}; must be the object's own accessor
     */
    MetaViewIterator(T obj, IMeta<T> meta) {
        this.obj = obj;
        this.meta = meta;
        this.props = meta.properties(obj);
        this.hasNext = advance();
    }

    /**
     * Advances the cursor to the next property whose value is not {@code null}.
     *
     * @return {@code true} when such a property was found
     */
    private boolean advance() {
        while (++cursor < props.length) {
            current = meta.getValue(obj, props[cursor]);
            if (current != null) {
                return true;
            }
        }
        current = null;
        return false;
    }

    /** {@inheritDoc} */
    @Override
    public final boolean hasNext() {
        return hasNext;
    }

    /**
     * {@inheritDoc}
     *
     * @throws NoSuchElementException when the iterator is exhausted
     */
    @Override
    public final R next() {
        if (!hasNext) {
            throw new NoSuchElementException();
        }
        lastReturned = cursor;
        R result = toElement(props[cursor], current);
        hasNext = advance();
        return result;
    }

    /**
     * {@inheritDoc}
     *
     * <p>The property is removed through {@link MapObject#remove(Object)}, so an additional-property
     * entry is dropped from the raw map instead of being left as a {@code null} value.
     *
     * @throws IllegalStateException when {@link #next()} has not been called, or when
     *                               {@code remove()} has already been called after the last
     *                               {@link #next()}
     */
    @Override
    public final void remove() {
        if (lastReturned < 0) {
            throw new IllegalStateException("next() has not been called");
        }
        obj.remove(props[lastReturned]);
        lastReturned = -1;
    }

    /**
     * Projects one non-null property into an iterator element.
     *
     * @param property property name
     * @param value    non-null property value
     * @return the element returned by {@link #next()}
     */
    protected abstract R toElement(String property, Object value);
}
