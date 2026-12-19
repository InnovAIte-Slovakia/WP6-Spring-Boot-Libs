// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cron;

import java.util.List;

/**
 * Coordinates lock acquisition and tracks locks held across the application.
 *
 * <p>Implementations may be in-memory ({@code SimpleLockCoordinator}) or backed by a Spring
 * Integration {@code LockRegistry}. The coordinator is responsible for creating locks on demand
 * and reporting which lock ids are currently held.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface LockCoordinator {

    /**
     * Returns the lock identified by the given id, creating it if it does not yet exist.
     *
     * @param id unique lock id
     * @return lock for the given id
     */
    Lock getLock(String id);

    /**
     * @return information about all locks currently held
     */
    List<RunInfo> locked();
}
