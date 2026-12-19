// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.manager;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

/**
 * Keeps the per-entity-type counters of one transaction cache and enforces the configured limit
 * when entities are added.
 *
 * <p>The limiter is disabled when constructed without a {@link CoreEntityRepositoryLimiterConfig}
 * (null config); in that case every operation is a no-op and no counters are kept.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public class CoreEntityRepositoryLimiter {

    /** Configuration providing the per-entity limits; {@code null} when constructed without one. */
    private CoreEntityRepositoryLimiterConfig limiterConfig;

    /** Per-entity-type counters of the transaction cache, keyed by repository collection name. */
    @Getter @Setter private Map<String, Integer> entityCounts = new HashMap<>();

    /** Whether the limiter is active; {@code false} when constructed without a configuration. */
    @Getter @Setter private boolean bUseLimiter;

    /**
     * Creates a limiter bound to the given configuration.
     *
     * @param limiterConfig configuration providing the limits; {@code null} leaves the limiter disabled
     */
    public CoreEntityRepositoryLimiter(CoreEntityRepositoryLimiterConfig limiterConfig) {
        bUseLimiter = limiterConfig != null;
        if (bUseLimiter) {
            this.limiterConfig = limiterConfig;
        }
    }

    /**
     * Adds the given count to the counter of the entity type and verifies the configured limit.
     *
     * <p>The counter is updated only when the limit is not exceeded, so a rejected batch leaves the
     * previously accumulated count untouched.</p>
     *
     * @param caller caller name passed to the limit lookup; only the entity type affects the limit
     * @param entity entity type (repository collection name)
     * @param count  number of entities added
     * @throws RuntimeException when the accumulated count exceeds the allowed maximum
     */
    public void onEntityAdd(String caller, String entity, int count) {
        if (!bUseLimiter) {
            return;
        }

        Integer cnt = entityCounts.get(entity);
        if (cnt == null) {
            cnt = count;
        } else {
            cnt += count;
        }

        Integer limit = limiterConfig.get(caller, entity);
        if (cnt > limit) {
            throw new RuntimeException("number of entities of type '%s' in transaction cache exceeded allowed maximum '%s'".formatted(entity, limit));
        }

        entityCounts.put(entity, cnt);
    }

    /**
     * Subtracts the given count from the counter of the entity type; untracked entity types are
     * ignored.
     *
     * @param entity entity type (repository collection name)
     * @param count  number of entities removed
     */
    public void onEntityRemove(String entity, int count) {
        if (!bUseLimiter) {
            return;
        }
        Integer cnt = entityCounts.get(entity);
        if (cnt == null) {
            return;
        }

        entityCounts.put(entity, cnt - count);
    }

    /**
     * Clears all counters.
     */
    public void clear() {
        entityCounts.clear();
    }
}
