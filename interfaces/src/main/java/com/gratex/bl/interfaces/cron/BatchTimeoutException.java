// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.cron;

/**
 * Thrown when a batch processing interval exceeds its configured timeout.
 *
 * <p>Extends {@link InterruptException} so batch timeouts are caught by the same interrupt-handling
 * logic. Provides a {@link #contains(Throwable)} helper to test whether an exception chain carries
 * this type.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public class BatchTimeoutException extends InterruptException {

    public BatchTimeoutException() {
    }

    public BatchTimeoutException(String message) {
        super(message);
    }

    public BatchTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }

    public BatchTimeoutException(Throwable cause) {
        super(cause);
    }

    public BatchTimeoutException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    /**
     * Tests whether the given exception chain contains a {@code BatchTimeoutException}.
     *
     * @param e exception chain to inspect, may be {@code null}
     * @return {@code true} if a {@code BatchTimeoutException} is found in the cause chain
     */
    public static boolean contains(Throwable e) {
        while (e != null) {
            if (e instanceof BatchTimeoutException) {
                return true;
            }
            e = e.getCause();
        }
        return false;
    }
}
