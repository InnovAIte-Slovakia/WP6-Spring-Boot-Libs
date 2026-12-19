// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;

import java.util.Map;

/**
 * Lazy resolver for a Spring bean, caching the result after the first lookup.
 *
 * <p>Looks up beans by type and optional qualifier from the {@link ApplicationContext}. The
 * lookup is performed on the first call to {@link #get()} and cached. When no bean is found and
 * {@code required} is false, {@code null} is returned; when {@code required} is true, a
 * {@link RuntimeException} is thrown. After the bean is cached the fast path avoids
 * synchronization; there is no re-check inside the synchronized block, so concurrent first calls
 * may repeat the lookup.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@RequiredArgsConstructor
public class LazyRef<T> {

    private final Class<T> tpe;
    private final ApplicationContext ctx;
    private final boolean required;
    private final String qualifier;

    /** Cached bean after first successful lookup, or {@code null}. */
    private volatile T bean = null;

    /** Flag indicating that a lookup already ran and found no bean. */
    private volatile boolean beanNull = false;

    /**
     * Creates a non-required lazy reference for the given type and qualifier.
     *
     * @param tpe       bean type to look up
     * @param ctx       Spring application context
     * @param qualifier bean qualifier, or {@code null}
     */
    public LazyRef(Class<T> tpe, ApplicationContext ctx, String qualifier) {
        this(tpe, ctx, false, qualifier);
    }

    /**
     * Returns the bean, performing the lookup on first access.
     *
     * <p>The cached value is read without locking; the lookup itself is synchronized.</p>
     *
     * @return the bean, or {@code null} when not found and {@code required} is false
     * @throws RuntimeException when the bean is not found and {@code required} is true
     */
    public T get() {
        T cached = bean;
        if (cached != null) return cached;

        if (beanNull) return missingBean();

        synchronized (this) {
            bean = lookupBean();
            return bean;
        }
    }

    /**
     * Looks up the bean from the application context by type and qualifier.
     *
     * @return the bean, or {@code null} when not found
     */
    private T lookupBean() {
        Map<String, T> beans = ctx.getBeansOfType(tpe);
        if (beans.isEmpty()) {
            beanNull = true;
            return missingBean();
        }
        T preferred = qualifier == null ? null : beans.get(qualifier);
        return preferred != null ? preferred : beans.values().iterator().next();
    }

    /**
     * Returns {@code null} or throws, depending on whether this reference is required.
     *
     * @return {@code null} when {@code required} is false
     * @throws RuntimeException when {@code required} is true
     */
    private T missingBean() {
        if (required) {
            throw new RuntimeException("bean " + tpe + " not found");
        }
        return null;
    }
}
