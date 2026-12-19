package com.gratex.bl.interfaces.persistence;

/**
 * Iterable that is also {@link AutoCloseable}, so the resources behind the iterator can be released.
 *
 * <p>Used by {@link EntityFinder#closeableIterable()} to provide a cursor that must be closed after
 * iteration completes.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface AutoCloseableIterable<T> extends Iterable<T>, AutoCloseable {

}
