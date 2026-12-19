// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.cron;

/**
 * Signals that a cron or batch operation was interrupted, typically by a stop request or a
 * batch timeout.
 *
 * <p>Extends {@link RuntimeException} so callers may handle interrupt conditions at a higher
 * level without forced catch blocks. Provides a {@link #contains(Throwable)} helper to test
 * whether an exception chain carries this type.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public class InterruptException extends RuntimeException {

    public InterruptException() {
    }

    public InterruptException(String message) {
        super(message);
    }

    public InterruptException(String message, Throwable cause) {
        super(message, cause);
    }

    public InterruptException(Throwable cause) {
        super(cause);
    }

    public InterruptException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    /**
     * Tests whether the given exception chain contains an {@code InterruptException}.
     *
     * @param e exception chain to inspect, may be {@code null}
     * @return {@code true} if an {@code InterruptException} is found in the cause chain
     */
    public static boolean contains(Throwable e) {
        while (e != null) {
            if (e instanceof InterruptException) {
                return true;
            }
            e = e.getCause();
        }
        return false;
    }
}
