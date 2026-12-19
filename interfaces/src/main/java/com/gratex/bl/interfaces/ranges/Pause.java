// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.ranges;

/**
 * Contract for pausing batch processing.
 *
 * <p>Implemented by {@link BatchCoordinator}, which delegates to an injected {@code Pause}
 * instance.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface Pause {

    /**
     * Pauses the current batch processing.
     */
    void pause();
}
