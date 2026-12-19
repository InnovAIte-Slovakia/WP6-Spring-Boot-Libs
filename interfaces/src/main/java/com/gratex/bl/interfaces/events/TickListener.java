// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

/**
 * Listener notified on every scheduler tick.
 *
 * <p>A tick carries the current wall-clock time and whether it is handled by the master cluster
 * member, allowing listeners to run periodic work only on the master.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface TickListener {

    /**
     * Called on each tick.
     *
     * @param time   epoch millis of the tick
     * @param master whether the current node is the cluster master
     */
    void tick(long time, boolean master);
}
