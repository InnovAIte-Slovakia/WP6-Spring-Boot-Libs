// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.cron;

import java.io.Serializable;

/**
 * Service for triggering async batch operations and querying their state.
 *
 * <p>Implemented by the event subsystem's {@code AkkaExecuteAsyncService}. The
 * {@link #ask} method is internal and uses a different worker pool with built-in timeouts.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface ExecuteAsyncService {

    /**
     * Triggers an async batch run identified by {@code batchId}.
     *
     * @param batchId unique identifier of the batch
     * @param params  serialized parameters for the batch
     */
    void run(String batchId, Serializable params);

    /**
     * Synchronously asks the async handler for a result (internal API).
     *
     * <p>Uses a different worker pool and applies timeouts; not intended for regular use.</p>
     *
     * @param beanId bean name to invoke
     * @param params serialized parameters
     * @return serialized result
     * @throws Exception if the invocation fails or times out
     */
    Serializable ask(String beanId, Serializable params) throws Exception;

    /**
     * @return current serialized state of the async service
     */
    Serializable state();

}
