// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Exception carrying an already prepared response payload that should be returned to the caller
 * instead of a generic error body.
 *
 * <p>The payload is deliberately untyped; callers are expected to read it through
 * {@link #getResponse()} and serialize it themselves.</p>
 */
@Getter
@RequiredArgsConstructor
public class ResponsePayloadException extends RuntimeException {

    /** The payload to be returned to the caller. */
    private final Object response;

    /**
     * Returns a string representation of the payload.
     *
     * @return {@link String#valueOf(Object)} of the payload; never {@code null}
     */
    @Override
    public String toString() {
        return String.valueOf(response);
    }
}
