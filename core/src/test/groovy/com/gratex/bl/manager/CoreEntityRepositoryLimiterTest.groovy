// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.manager

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link CoreEntityRepositoryLimiter}: the per-entity counter kept for
 * one transaction cache and the limit check performed on add.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * Organized in member order. The entity key observed here is the repository collection name.
 */
@CompileStatic
class CoreEntityRepositoryLimiterTest {

    // =====================================================================
    // constructor
    // =====================================================================

    @Test
    void constructorWithoutConfigLeavesTheLimiterDisabled() {
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(null)

        assertFalse(limiter.isBUseLimiter())

        limiter.onEntityAdd('caller', 'coll', 1000)

        assertTrue(limiter.entityCounts.isEmpty())
    }

    @Test
    void constructorWithConfigEnablesTheLimiter() {
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(configWithLimit(10))

        assertTrue(limiter.isBUseLimiter())
    }

    // =====================================================================
    // onEntityAdd
    // =====================================================================

    @Test
    void onEntityAddStoresTheCountOfTheFirstBatch() {
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(configWithLimit(10))

        limiter.onEntityAdd('caller', 'coll', 3)

        assertEquals(3, limiter.entityCounts.get('coll'))
    }

    @Test
    void onEntityAddAccumulatesCountsOfTheSameEntity() {
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(configWithLimit(10))

        limiter.onEntityAdd('caller', 'coll', 2)
        limiter.onEntityAdd('caller', 'coll', 3)

        assertEquals(5, limiter.entityCounts.get('coll'))
    }

    @Test
    void onEntityAddKeepsEntitiesIndependent() {
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(configWithLimit(10))

        limiter.onEntityAdd('caller', 'collA', 2)
        limiter.onEntityAdd('caller', 'collB', 4)

        assertEquals(2, limiter.entityCounts.get('collA'))
        assertEquals(4, limiter.entityCounts.get('collB'))
    }

    @Test
    void onEntityAddAtTheDefaultLimitDoesNotThrow() {
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(configWithLimit(200))

        limiter.onEntityAdd('caller', 'coll', 200)

        assertEquals(200, limiter.entityCounts.get('coll'))
    }

    @Test
    void onEntityAddAboveTheDefaultLimitThrowsWithoutStoringTheCount() {
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(configWithLimit(200))

        RuntimeException ex = assertThrows(RuntimeException) {
            limiter.onEntityAdd('caller', 'coll', 201)
        }

        assertEquals("number of entities of type 'coll' in transaction cache exceeded allowed maximum '200'", ex.getMessage())
        assertNull(limiter.entityCounts.get('coll'))
    }

    @Test
    void onEntityAddAboveAnEntitySpecificLimitThrows() {
        CoreEntityRepositoryLimiterConfig config = configWithLimit(200)
        config.config.put('coll', 1)
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(config)

        limiter.onEntityAdd('caller', 'other', 100)

        assertThrows(RuntimeException) {
            limiter.onEntityAdd('caller', 'coll', 2)
        }
    }

    @Test
    void onEntityAddThrowsWhenTheAccumulatedTotalExceedsTheLimit() {
        CoreEntityRepositoryLimiterConfig config = configWithLimit(200)
        config.config.put('coll', 2)
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(config)

        limiter.onEntityAdd('caller', 'coll', 1)
        limiter.onEntityAdd('caller', 'coll', 1)

        assertEquals(2, limiter.entityCounts.get('coll'))

        RuntimeException ex = assertThrows(RuntimeException) {
            limiter.onEntityAdd('caller', 'coll', 1)
        }

        assertEquals(2, limiter.entityCounts.get('coll'))
        assertEquals("number of entities of type 'coll' in transaction cache exceeded allowed " +
                "maximum '2'", ex.getMessage())
    }

    /**
     * QUIRK: the config lookup receives the caller but keys only on the entity, so all callers share
     * one counter and the limit is reached across callers.
     */
    @Test
    void onEntityAddSharesTheCounterBetweenCallers() {
        CoreEntityRepositoryLimiterConfig config = configWithLimit(200)
        config.config.put('coll', 2)
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(config)

        limiter.onEntityAdd('firstCaller', 'coll', 1)
        limiter.onEntityAdd('secondCaller', 'coll', 1)

        assertEquals(2, limiter.entityCounts.get('coll'))

        assertThrows(RuntimeException) {
            limiter.onEntityAdd('firstCaller', 'coll', 1)
        }
    }

    @Test
    void onEntityAddIsANoOpWhenTheLimiterIsDisabled() {
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(null)

        limiter.onEntityAdd('caller', 'coll', 1)

        assertTrue(limiter.entityCounts.isEmpty())
    }

    // =====================================================================
    // onEntityRemove
    // =====================================================================

    @Test
    void onEntityRemoveSubtractsTheCount() {
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(configWithLimit(10))
        limiter.onEntityAdd('caller', 'coll', 3)

        limiter.onEntityRemove('coll', 1)

        assertEquals(2, limiter.entityCounts.get('coll'))
    }

    @Test
    void onEntityRemoveForAnUntrackedEntityDoesNothing() {
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(configWithLimit(10))

        limiter.onEntityRemove('coll', 1)

        assertTrue(limiter.entityCounts.isEmpty())
    }

    @Test
    void onEntityRemoveIsANoOpWhenTheLimiterIsDisabled() {
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(null)

        limiter.onEntityRemove('coll', 1)

        assertTrue(limiter.entityCounts.isEmpty())
    }

    // =====================================================================
    // clear
    // =====================================================================

    @Test
    void clearEmptiesAllCounts() {
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(configWithLimit(10))
        limiter.onEntityAdd('caller', 'collA', 1)
        limiter.onEntityAdd('caller', 'collB', 2)

        limiter.clear()

        assertTrue(limiter.entityCounts.isEmpty())
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static CoreEntityRepositoryLimiterConfig configWithLimit(int defaultLimit) {
        CoreEntityRepositoryLimiterConfig config = new CoreEntityRepositoryLimiterConfig()
        config.defaultCountLimit = defaultLimit
        config
    }
}
