// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception;

import com.gratex.bl.repository.type.LocalizedString;

/**
 * Common contract implemented by every application error code.
 *
 * <p>A code exposes three pieces of information: a stable wire identifier
 * ({@link #getCode()}), a localized human-readable message ({@link #getMessage()}), and the HTTP
 * status that should be returned to the caller ({@link #getResponseCode()}).</p>
 *
 * <p>Client-facing codes normally default to HTTP 400 via {@link ClientExceptionCode}; internal
 * codes default to HTTP 500 via {@link ServerExceptionCode}.</p>
 *
 * @see ClientExceptionCode
 * @see ServerExceptionCode
 * @see InlineExceptionCode
 */
public interface ExceptionCode {

    /**
     * Returns the name of the code, matching {@link Enum#name()} for enum-based codes.
     *
     * @return the code name; may be {@code null} for an inline code created without one
     */
    String name();

    /**
     * Returns the unique wire identifier, typically {@code <EnumSimpleName>.<CONSTANT_NAME>}.
     *
     * @return the unique code identifier
     */
    String getCode();

    /**
     * Returns the localized message template for this code.
     *
     * @return the localized message; never {@code null} for enum-based codes
     */
    LocalizedString getMessage();

    /**
     * Returns the HTTP status associated with this code.
     *
     * @return the HTTP response status
     */
    int getResponseCode();
}
