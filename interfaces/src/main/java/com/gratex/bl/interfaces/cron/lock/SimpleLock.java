// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cron.lock;

import com.gratex.bl.interfaces.cron.Lock;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Simple in-memory {@link Lock} based on {@link AtomicBoolean} compare-and-set.
 *
 * <p>Not distributed — suitable only for single-JVM locking. When a thread fails to acquire the
 * lock, it waits on the object monitor until notified by an unlock or until the timeout expires.
 * The owning thread and last-lock timestamp are tracked for diagnostics.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public class SimpleLock implements Lock {

    /** Lock state, {@code true} when held. */
    private final AtomicBoolean locked = new AtomicBoolean(false);

    /** Wall-clock time of the last successful lock, in milliseconds since the epoch. */
    private volatile long lastLocked = 0;

    /** Thread currently holding the lock, or {@code null} when unlocked. */
    private volatile Thread thread = null;

    /**
     * Attempts to acquire the lock immediately via compare-and-set.
     *
     * @return {@code true} if the lock was acquired, {@code false} if it is already held
     */
    @Override
    public boolean tryLock() {
        boolean l = locked.compareAndSet(false, true);
        if (l) {
            thread = Thread.currentThread();
            lastLocked = System.currentTimeMillis();
        }
        return l;
    }

    /**
     * Blocks until the lock is acquired or the timeout expires.
     *
     * @param time maximum wait time
     * @param unit time unit of {@code time}
     * @return {@code true} if the lock was acquired within the timeout, {@code false} otherwise
     * @throws InterruptedException if the current thread is interrupted while waiting
     */
    @Override
    public boolean lock(long time, TimeUnit unit) throws InterruptedException {
        long to = System.currentTimeMillis() + TimeUnit.MILLISECONDS.convert(time, unit);

        while (!tryLock()) {
            long t = to - System.currentTimeMillis();
            if (t <= 0) {
                return false;
            }

            synchronized (this) {
                this.wait(t);
            }
        }

        thread = Thread.currentThread();
        lastLocked = System.currentTimeMillis();
        return true;
    }

    /**
     * Releases the lock and notifies all waiting threads.
     *
     * @throws IllegalStateException if the lock was not held
     */
    @Override
    public void unlock() {
        if (!locked.compareAndSet(true, false)) {
            throw new IllegalStateException("was not locked");
        }
        synchronized (this) {
            this.notifyAll();
        }
    }

    /**
     * @return {@code true} if the lock is currently held
     */
    @Override
    public boolean isLocked() {
        return locked.get();
    }

    /**
     * @return wall-clock time of the last successful lock, in milliseconds since the epoch
     */
    public long lastLocked() {
        return lastLocked;
    }

    /**
     * @return thread currently holding the lock, or {@code null} if unlocked
     */
    public Thread thread() {
        return thread;
    }
}
