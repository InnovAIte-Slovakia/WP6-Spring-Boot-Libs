// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.rql;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Spring-managed holder for the request-level RQL configuration values.
 *
 * <p>Values are published through a static reference so that non-Spring call sites such as
 * {@link RqlRequest} can read them without dependency injection. The reference becomes available
 * after {@link #init()} runs; until then the static accessors return {@code null}.</p>
 */
@Component
public class RequestConfig {

    /** Most recently initialized instance; {@code null} before {@link #init()}. */
    private volatile static RequestConfig config;

    /** Attribute or comparison name that should be ignored when present in a query. */
    private final String ignore;

    /** Query-string suffix that, when present alone, is ignored entirely. */
    private final String queryIgnore;

    /**
     * Creates the configuration holder.
     *
     * @param ignore value of {@code rql.request.ignore}, defaults to {@code token}
     * @param queryIgnore value of {@code rql.request.query-ignore}, defaults to {@code continue}
     */
    public RequestConfig(@Value("${rql.request.ignore:token}") String ignore,
                         @Value("${rql.request.query-ignore:continue}") String queryIgnore) {
        this.ignore = ignore;
        this.queryIgnore = queryIgnore;
    }

    /**
     * Publishes this instance as the static configuration source; invoked by Spring after
     * construction.
     */
    @PostConstruct
    public void init() {
        config = this;
    }

    /**
     * Returns the configured attribute name to ignore.
     *
     * @return the ignored attribute name, or {@code null} when unconfigured or empty
     */
    public static String ignore() {
        RequestConfig c = config;
        if (c == null) {
            return null;
        }
        return c.ignore == null || c.ignore.isEmpty() ? null : c.ignore;
    }

    /**
     * Returns the configured query-string suffix to ignore.
     *
     * @return the ignored query-string suffix, or {@code null} when unconfigured or empty
     */
    public static String queryIgnore() {
        RequestConfig c = config;
        if (c == null) {
            return null;
        }
        return c.queryIgnore == null || c.queryIgnore.isEmpty() ? null : c.queryIgnore;
    }
}
