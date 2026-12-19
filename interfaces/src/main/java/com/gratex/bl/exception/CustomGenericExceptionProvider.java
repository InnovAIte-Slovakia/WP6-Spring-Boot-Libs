// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception;

/**
 * Strategy for translating an arbitrary {@link Exception} into the framework's
 * {@link FrameworkException}.
 */
public interface CustomGenericExceptionProvider {

    /**
     * Wraps the given exception as a {@link FrameworkException}.
     *
     * @param ex the exception to translate
     * @return the framework exception carrying a suitable error code and the original cause
     */
    FrameworkException createGenericException(Exception ex);
}
