// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cron

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.ObjectProvider
import org.springframework.beans.factory.support.DefaultListableBeanFactory

import java.util.concurrent.Callable
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link LockManager}, in source member order.
 *
 * The manager is a thin facade over {@link LockCoordinator}; these tests pin delegation, the
 * null-id fast paths, unlock-on-exception and the timeout contract.
 */
@CompileStatic
class LockManagerTest {

    // =====================================================================
    // constructor / default coordinator
    // =====================================================================

    @Test
    void constructorInstallsASimpleCoordinatorWhenNoneIsPresent() {
        LockManager manager = managerWithoutCoordinator()

        assertNotNull(manager.getLock('abc'))
        assertTrue(manager.locked().isEmpty())
    }

    @Test
    void constructorKeepsAnAlreadyConfiguredCoordinator() {
        StubCoordinator coordinator = new StubCoordinator()
        LockManager manager = managerWith(coordinator)

        manager.getLock('abc')

        assertEquals(1, coordinator.getLockCalls)
    }

    // =====================================================================
    // getLock(String)
    // =====================================================================

    @Test
    void getLockWithNullIdThrowsIllegalArgumentException() {
        LockManager manager = managerWithoutCoordinator()

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException) {
            manager.getLock(null)
        }

        assertEquals('id is null', thrown.message)
    }

    // =====================================================================
    // with(String, Runnable)
    // =====================================================================

    @Test
    void withNullIdRunsTheBodyWithoutTouchingTheCoordinator() {
        StubCoordinator coordinator = new StubCoordinator()
        LockManager manager = managerWith(coordinator)
        AtomicInteger runs = new AtomicInteger()

        boolean executed = manager.with(null, { runs.incrementAndGet() } as Runnable)

        assertTrue(executed)
        assertEquals(1, runs.get())
        assertEquals(0, coordinator.getLockCalls)
    }

    @Test
    void withRunsTheBodyAndUnlocksWhenTheLockIsAcquired() {
        StubLock lock = new StubLock()
        StubCoordinator coordinator = coordinatorWith('abc', lock)
        LockManager manager = managerWith(coordinator)
        AtomicInteger runs = new AtomicInteger()

        boolean executed = manager.with('abc', { runs.incrementAndGet() } as Runnable)

        assertTrue(executed)
        assertEquals(1, runs.get())
        assertEquals(1, lock.unlockCount)
    }

    @Test
    void withReturnsFalseAndSkipsTheBodyWhenTheLockIsBusy() {
        StubLock lock = new StubLock()
        lock.tryLockResult = false
        StubCoordinator coordinator = coordinatorWith('abc', lock)
        LockManager manager = managerWith(coordinator)
        AtomicInteger runs = new AtomicInteger()

        boolean executed = manager.with('abc', { runs.incrementAndGet() } as Runnable)

        assertFalse(executed)
        assertEquals(0, runs.get())
        assertEquals(0, lock.unlockCount)
    }

    @Test
    void withUnlocksWhenTheBodyThrows() {
        StubLock lock = new StubLock()
        StubCoordinator coordinator = coordinatorWith('abc', lock)
        LockManager manager = managerWith(coordinator)

        assertThrows(IllegalStateException) {
            manager.with('abc', { throw new IllegalStateException('boom') } as Runnable)
        }

        assertEquals(1, lock.unlockCount)
    }

    // =====================================================================
    // lock(String, long, TimeUnit, Callable)
    // =====================================================================

    @Test
    void lockWithNullIdCallsTheCallableWithoutTouchingTheCoordinator() {
        StubCoordinator coordinator = new StubCoordinator()
        LockManager manager = managerWith(coordinator)

        String value = manager.lock(null, 1, TimeUnit.SECONDS, { 'value' } as Callable<String>)

        assertEquals('value', value)
        assertEquals(0, coordinator.getLockCalls)
    }

    @Test
    void lockReturnsTheCallableResultAndUnlocks() {
        StubLock lock = new StubLock()
        StubCoordinator coordinator = coordinatorWith('abc', lock)
        LockManager manager = managerWith(coordinator)

        String value = manager.lock('abc', 1, TimeUnit.SECONDS, { 'value' } as Callable<String>)

        assertEquals('value', value)
        assertEquals(1, lock.unlockCount)
    }

    @Test
    void lockThrowsTimeoutExceptionWhenTheLockIsNotAcquired() {
        StubLock lock = new StubLock()
        lock.lockResult = false
        StubCoordinator coordinator = coordinatorWith('abc', lock)
        LockManager manager = managerWith(coordinator)

        TimeoutException thrown = assertThrows(TimeoutException) {
            manager.lock('abc', 1, TimeUnit.SECONDS, { 'value' } as Callable<String>)
        }

        assertEquals('lock timeout abc', thrown.message)
        assertEquals(0, lock.unlockCount)
    }

    @Test
    void lockUnlocksWhenTheCallableThrows() {
        StubLock lock = new StubLock()
        StubCoordinator coordinator = coordinatorWith('abc', lock)
        LockManager manager = managerWith(coordinator)

        assertThrows(IllegalStateException) {
            manager.lock('abc', 1, TimeUnit.SECONDS, { throw new IllegalStateException('boom') } as Callable<String>)
        }

        assertEquals(1, lock.unlockCount)
    }

    // =====================================================================
    // locked()
    // =====================================================================

    @Test
    void lockedDelegatesToTheCoordinator() {
        StubCoordinator coordinator = coordinatorWith('abc', new StubLock())
        LockManager manager = managerWith(coordinator)

        assertEquals(1, manager.locked().size())
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static LockManager managerWithoutCoordinator() {
        new LockManager(emptyProvider())
    }

    private static LockManager managerWith(LockCoordinator coordinator) {
        DefaultListableBeanFactory factory = new DefaultListableBeanFactory()
        factory.registerSingleton('coordinator', coordinator)
        new LockManager(factory.getBeanProvider(LockCoordinator))
    }

    private static ObjectProvider<LockCoordinator> emptyProvider() {
        new DefaultListableBeanFactory().getBeanProvider(LockCoordinator)
    }

    private static StubCoordinator coordinatorWith(String id, Lock lock) {
        StubCoordinator coordinator = new StubCoordinator()
        coordinator.locks.put(id, lock)
        coordinator
    }

    private static class StubLock implements Lock {

        boolean locked = false
        boolean tryLockResult = true
        boolean lockResult = true
        int unlockCount = 0

        @Override
        boolean tryLock() {
            if (tryLockResult) {
                locked = true
            }
            tryLockResult
        }

        @Override
        boolean lock(long time, TimeUnit unit) throws InterruptedException {
            if (lockResult) {
                locked = true
            }
            lockResult
        }

        @Override
        void unlock() {
            unlockCount++
            locked = false
        }

        @Override
        boolean isLocked() {
            locked
        }
    }

    private static class StubCoordinator implements LockCoordinator {

        Map<String, Lock> locks = new HashMap<>()
        int getLockCalls = 0

        @Override
        Lock getLock(String id) {
            getLockCalls++
            locks.get(id)
        }

        @Override
        List<RunInfo> locked() {
            List<RunInfo> result = new ArrayList<>()
            for (Map.Entry<String, Lock> entry : locks.entrySet()) {
                result.add(new RunInfo(entry.key, 1L, Thread.currentThread()))
            }
            result
        }
    }
}
