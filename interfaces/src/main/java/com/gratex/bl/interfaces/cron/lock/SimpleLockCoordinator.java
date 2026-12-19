// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cron.lock;

import com.gratex.bl.interfaces.cron.Lock;
import com.gratex.bl.interfaces.cron.LockCoordinator;
import com.gratex.bl.interfaces.cron.RunInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory {@link LockCoordinator} backed by a {@link HashMap}.
 *
 * <p>Creates {@link SimpleLock} instances on demand and reports currently held locks via
 * {@link RunInfo}. All operations are synchronized on the locks map for thread safety.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public class SimpleLockCoordinator implements LockCoordinator {

    private final Map<String, SimpleLock> locks = new HashMap<>();

    /**
     * Returns the lock for the given id, creating it if it does not yet exist.
     *
     * @param id unique lock id
     * @return lock for the given id
     */
    @Override
    public Lock getLock(String id) {
        synchronized (locks) {
            SimpleLock l = locks.get(id);
            if (l == null) {
                l = new SimpleLock();
                locks.put(id, l);
            }
            return l;
        }
    }

    /**
     * @return information about all locks currently held, derived from the lock map
     */
    @Override
    public List<RunInfo> locked() {
        synchronized (locks) {
            return locks.entrySet().stream()
                    .filter(e -> e.getValue().isLocked())
                    .map(e -> new RunInfo(
                            e.getKey(),
                            e.getValue().lastLocked(),
                            e.getValue().thread()
                    ))
                    .toList();
        }
    }
}
