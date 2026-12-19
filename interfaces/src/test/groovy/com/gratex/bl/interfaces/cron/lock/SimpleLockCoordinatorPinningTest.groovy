// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cron.lock

import com.gratex.bl.interfaces.cron.Lock
import com.gratex.bl.interfaces.cron.RunInfo
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotSame
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link SimpleLockCoordinator}, in source member order.
 *
 * The lock map is synchronized and creates locks lazily; these tests pin identity, laziness and
 * the {@link RunInfo} projection used by {@code LockManager.locked()}.
 */
@CompileStatic
class SimpleLockCoordinatorPinningTest {

    // =====================================================================
    // getLock(String)
    // =====================================================================

    @Test
    void getLockReturnsTheSameInstanceForTheSameId() {
        SimpleLockCoordinator coordinator = new SimpleLockCoordinator()

        Lock first = coordinator.getLock('abc')
        Lock second = coordinator.getLock('abc')

        assertSame(first, second)
    }

    @Test
    void getLockReturnsDifferentInstancesForDifferentIds() {
        SimpleLockCoordinator coordinator = new SimpleLockCoordinator()

        Lock first = coordinator.getLock('abc')
        Lock second = coordinator.getLock('def')

        assertNotSame(first, second)
    }

    // =====================================================================
    // locked()
    // =====================================================================

    @Test
    void lockedIsEmptyBeforeAnyLockExists() {
        SimpleLockCoordinator coordinator = new SimpleLockCoordinator()

        assertTrue(coordinator.locked().isEmpty())
    }

    @Test
    void lockedReportsALockedEntryWithItsOwner() {
        SimpleLockCoordinator coordinator = new SimpleLockCoordinator()
        coordinator.getLock('abc').tryLock()

        List<RunInfo> locked = coordinator.locked()

        assertEquals(1, locked.size())
        RunInfo info = locked.get(0)
        assertEquals('abc', info.id)
        assertSame(Thread.currentThread(), info.thread)
        assertTrue(info.started > 0)
    }

    @Test
    void lockedKeepsOnlyLockedEntries() {
        SimpleLockCoordinator coordinator = new SimpleLockCoordinator()
        coordinator.getLock('abc').tryLock()
        coordinator.getLock('def')

        List<RunInfo> locked = coordinator.locked()

        assertEquals(1, locked.size())
        assertEquals('abc', locked.get(0).id)
    }

    @Test
    void lockedDropsAnEntryAfterUnlock() {
        SimpleLockCoordinator coordinator = new SimpleLockCoordinator()
        Lock lock = coordinator.getLock('abc')
        lock.tryLock()

        lock.unlock()

        assertTrue(coordinator.locked().isEmpty())
    }
}
