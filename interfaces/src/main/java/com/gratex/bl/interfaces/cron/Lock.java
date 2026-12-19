// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cron;

import java.util.concurrent.TimeUnit;

/**
 * Mutual-exclusion lock with optimistic and blocking-with-timeout acquisition strategies.
 *
 * <p>Implementations may be in-memory ({@code SimpleLock}) or distributed via a Spring Integration
 * {@code LockRegistry}. A lock id identifies the protected resource and should be unique within the
 * coordinator scope.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface Lock {

    /**
     * Attempts to acquire the lock without blocking.
     *
     * @return {@code true} if the lock was acquired
     */
    boolean tryLock();

    /**
     * Acquires the lock, waiting up to the given timeout.
     *
     * @param time maximum wait time
     * @param unit time unit of {@code time}
     * @return {@code true} if the lock was acquired within the timeout, {@code false} otherwise
     * @throws InterruptedException if the current thread is interrupted while waiting
     */
    boolean lock(long time, TimeUnit unit) throws InterruptedException;

    /**
     * Releases the lock so that waiting acquirers may proceed.
     */
    void unlock();

    /**
     * @return {@code true} if the lock is currently held
     */
    boolean isLocked();
}
