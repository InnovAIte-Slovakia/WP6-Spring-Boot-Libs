// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.manager;

import com.gratex.bl.util.MapUtils;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Configuration of the per-transaction entity cache limits.
 *
 * <p>The configured {@link #getConfig() config} maps an entity type (repository collection name) to
 * its maximum allowed count. The caller passed to {@link #get(String, String)} is accepted for
 * compatibility but only the entity type is used as the lookup key, so all callers share one limit
 * per entity type. When no specific entry exists (or it is falsy, e.g. {@code 0}) the
 * {@link #getDefaultCountLimit() default count limit} applies.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Component
@Getter
@Setter
@NoArgsConstructor
public class CoreEntityRepositoryLimiterConfig {

    /**
     * Default limit applied to entity types without a specific entry.
     *
     * <p>The field is initialized to {@code 200} for direct construction; when the bean is managed
     * by Spring, the {@code call.cache.entity.count} property is injected instead and defaults to
     * {@code 100000} when the property is absent.</p>
     */
    @Value("${call.cache.entity.count:100000}")
    private int defaultCountLimit = 200;

    /** Per-entity-type limits, keyed by repository collection name. */
    private Map<String, Integer> config = new LinkedHashMap<>();

    /**
     * Returns the limit for the given entity type.
     *
     * @param who  caller name, kept for compatibility; not used as a key
     * @param what entity type (repository collection name)
     * @return configured limit for the entity type or the default count limit
     */
    public Integer get(String who, String what) {
        Integer limit = config.get(what);
        return MapUtils.isTruthy(limit) ? limit : defaultCountLimit;
    }
}
