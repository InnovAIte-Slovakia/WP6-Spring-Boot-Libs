// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cron.lock

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link SimpleLock}, in source member order.
 *
 * The lock is a small concurrency primitive; these tests pin acquisition, ownership metadata,
 * release, timeout and interruption behavior so the Java port cannot change it silently.
 */
@CompileStatic
class SimpleLockTest {

    // =====================================================================
    // tryLock()
    // =====================================================================

    @Test
    void tryLockOnAFreeLockSucceedsAndMarksItLocked() {
        SimpleLock lock = new SimpleLock()

        boolean acquired = lock.tryLock()

        assertTrue(acquired)
        assertTrue(lock.isLocked())
    }

    @Test
    void tryLockOnALockedLockFailsAndKeepsItLocked() {
        SimpleLock lock = new SimpleLock()
        lock.tryLock()

        boolean acquired = lock.tryLock()

        assertFalse(acquired)
        assertTrue(lock.isLocked())
    }

    @Test
    void tryLockRecordsTheOwningThreadAndTimestamp() {
        SimpleLock lock = new SimpleLock()

        lock.tryLock()

        assertSame(Thread.currentThread(), lock.thread())
        assertTrue(lock.lastLocked() > 0)
    }

    // =====================================================================
    // unlock()
    // =====================================================================

    @Test
    void unlockReleasesALockedLock() {
        SimpleLock lock = new SimpleLock()
        lock.tryLock()

        lock.unlock()

        assertFalse(lock.isLocked())
    }

    @Test
    void unlockWithoutLockThrowsIllegalStateException() {
        SimpleLock lock = new SimpleLock()

        IllegalStateException thrown = assertThrows(IllegalStateException) {
            lock.unlock()
        }

        assertEquals('was not locked', thrown.message)
    }

    // =====================================================================
    // lock(long, TimeUnit)
    // =====================================================================

    @Test
    void lockOnAFreeLockSucceedsImmediately() throws Exception {
        SimpleLock lock = new SimpleLock()

        boolean acquired = lock.lock(50, TimeUnit.MILLISECONDS)

        assertTrue(acquired)
        assertTrue(lock.isLocked())
        assertSame(Thread.currentThread(), lock.thread())
    }

    @Test
    void lockReturnsFalseWhenTheTimeoutExpires() throws Exception {
        SimpleLock lock = new SimpleLock()
        lock.tryLock()

        boolean acquired = lock.lock(50, TimeUnit.MILLISECONDS)

        assertFalse(acquired)
        assertTrue(lock.isLocked())
        lock.unlock()
    }

    @Test
    void lockThrowsInterruptedExceptionWhenTheWaitingThreadIsInterrupted() throws Exception {
        SimpleLock lock = new SimpleLock()
        lock.tryLock()

        CountDownLatch aboutToWait = new CountDownLatch(1)
        AtomicReference<Throwable> failure = new AtomicReference<>()

        Thread waiter = new Thread({
            aboutToWait.countDown()
            try {
                lock.lock(10, TimeUnit.SECONDS)
            } catch (Throwable t) {
                failure.set(t)
            }
        } as Runnable)
        waiter.start()

        assertTrue(aboutToWait.await(2, TimeUnit.SECONDS))
        waiter.interrupt()
        waiter.join(2000)

        try {
            assertFalse(waiter.isAlive())
            assertTrue(failure.get() instanceof InterruptedException)
        } finally {
            lock.unlock()
        }
    }
}
