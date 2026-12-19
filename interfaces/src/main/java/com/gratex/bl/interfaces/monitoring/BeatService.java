// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.monitoring;

/**
 * Service for emitting heartbeat/beat events used in cluster monitoring.
 *
 * <p>Beats are typically emitted by the tick listener to signal that the master scheduler is
 * alive.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface BeatService {

    /**
     * Emits a heartbeat.
     *
     * @param name     beat name
     * @param source   origin of the beat
     * @param period   interval in seconds between beats
     * @param severity severity level (e.g. {@code "fatal"})
     */
    void beat(String name, String source, long period, String severity);
}
