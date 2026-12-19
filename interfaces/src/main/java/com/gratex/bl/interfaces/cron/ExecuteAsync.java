// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.cron;

import java.io.Serializable;

/**
 * Defines an async batch handler that can be started, stopped and identified by its parameters.
 *
 * <p>Extends {@link Stoppable} so async handlers can be canceled. The
 * {@link #internalBatchId(Serializable)} method produces a deterministic id for the given
 * parameters, typically used as a lock id or batch identifier.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface ExecuteAsync extends Stoppable {

    /**
     * Produces a deterministic batch id from the given parameters.
     *
     * @param params serializable parameters, or {@code null}
     * @return unique batch identifier for this invocation
     */
    String internalBatchId(Serializable params);

    /**
     * Creates a runnable that executes the async handler with the given parameters.
     *
     * @param params serializable parameters, or {@code null}
     * @return runnable that performs the async execution
     */
    Runnable run(Serializable params);
}
