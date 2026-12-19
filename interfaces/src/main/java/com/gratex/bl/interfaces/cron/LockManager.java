// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cron;

import com.gratex.bl.interfaces.cron.lock.SimpleLockCoordinator;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

/**
 * Spring component providing convenience lock helpers around a {@link LockCoordinator}.
 *
 * <p>The coordinator is obtained from the Spring context, defaulting to {@link
 * SimpleLockCoordinator} when none is registered. Locks are held for the duration of the
 * action and released automatically when it completes.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Component
public class LockManager {

    private final LockCoordinator coordinator;

    /**
     * @param coordinator provider that resolves the configured {@link LockCoordinator}, falling back
     *                     to a {@link SimpleLockCoordinator} when none is available
     */
    public LockManager(ObjectProvider<LockCoordinator> coordinator) {
        this.coordinator = coordinator.getIfAvailable(SimpleLockCoordinator::new);
    }

    /**
     * Returns the lock identified by the given id, creating it if necessary.
     *
     * @param id unique lock id
     * @return lock for the given id
     * @throws IllegalArgumentException if {@code id} is {@code null}
     */
    public Lock getLock(String id) {
        Assert.notNull(id, "id is null");
        return coordinator.getLock(id);
    }

    /**
     * Runs the given action while holding the lock, using a non-blocking {@code tryLock}.
     *
     * <p>When {@code id} is {@code null} the action runs without locking.</p>
     *
     * @param id lock id, or {@code null} for no locking
     * @param r  action to run while holding the lock
     * @return {@code true} if the lock was acquired and the action ran; {@code false} if the lock
     *         was already held by another thread
     */
    public boolean with(String id, Runnable r) {
        // if lock id is null just call callable
        if (id == null) {
            r.run();
            return true;
        }
        Lock l = getLock(id);
        boolean locked = l.tryLock();
        if (locked) {
            try {
                r.run();
            } finally {
                l.unlock();
            }
        }
        return locked;
    }

    /**
     * Runs the given callable while holding the lock, blocking up to the specified timeout.
     *
     * <p>When {@code id} is {@code null} the callable runs without locking.</p>
     *
     * @param id   lock id, or {@code null} for no locking
     * @param time maximum wait time
     * @param unit time unit of {@code time}
     * @param r    callable to run while holding the lock
     * @param <T>  result type
     * @return callable result
     * @throws TimeoutException  if the lock could not be acquired within the timeout
     * @throws Exception         if the callable throws
     */
    public <T> T lock(String id, long time, TimeUnit unit, Callable<T> r) throws Exception {
        // if lock id is null just call callable
        if (id == null) {
            return r.call();
        }

        Lock l = getLock(id);
        boolean v = l.lock(time, unit);
        if (v) {
            try {
                return r.call();
            } finally {
                l.unlock();
            }
        } else {
            throw new TimeoutException("lock timeout " + id);
        }
    }

    /**
     * @return information about all locks currently held
     */
    public List<RunInfo> locked() {
        return coordinator.locked();
    }
}
