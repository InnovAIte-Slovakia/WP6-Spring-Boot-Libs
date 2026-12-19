// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception;

import jakarta.servlet.http.HttpServletResponse;

/**
 * Marker for error codes that default to HTTP 500 (Internal Server Error).
 *
 * <p>Implementations are expected to use {@link #DEFAULT_RESPONSE_CODE} when no explicit status is
 * supplied, for example in their convenience constructors.</p>
 */
public interface ServerExceptionCode extends ExceptionCode {

    /** Default HTTP response status for server error codes. */
    int DEFAULT_RESPONSE_CODE = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
}
