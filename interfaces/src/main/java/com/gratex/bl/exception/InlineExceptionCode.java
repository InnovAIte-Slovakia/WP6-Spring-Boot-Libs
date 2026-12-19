// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception;

import com.gratex.bl.repository.type.LocalizedString;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;

/**
 * Helper for creating ad hoc {@link ExceptionCode} instances without declaring a dedicated enum.
 *
 * <p>The class is immutable and gets its getters from Lombok. Use the static
 * {@code exceptionCode(...)} factories to build an instance from plain text, a localized map, or an
 * existing {@link LocalizedString}.</p>
 */
@Getter
@RequiredArgsConstructor
public class InlineExceptionCode implements ExceptionCode {

    /** Default HTTP status used when a factory is called without an explicit response code. */
    private static final int DEFAULT_RESPONSE_CODE = 400;

    /** The wire identifier; may be {@code null} when not supplied. */
    private final String code;

    /** The localized message template; may be {@code null} when not supplied. */
    private final LocalizedString message;

    /** The HTTP status associated with this code. */
    private final int responseCode;

    /**
     * Returns the wire identifier as the code name.
     *
     * @return the code, or {@code null} when none was supplied
     */
    @Override
    public String name() {
        return code;
    }

    /**
     * Creates a code from a plain message using the default client status.
     *
     * @param message the message template
     * @return the inline code
     */
    public static ExceptionCode exceptionCode(String message) {
        return exceptionCode(message, null, DEFAULT_RESPONSE_CODE);
    }

    /**
     * Creates a code from a plain message and an explicit wire identifier.
     *
     * @param message the message template
     * @param code    the wire identifier; may be {@code null}
     * @return the inline code
     */
    public static ExceptionCode exceptionCode(String message, String code) {
        return exceptionCode(message, code, DEFAULT_RESPONSE_CODE);
    }

    /**
     * Creates a code from a plain message, an explicit wire identifier, and an explicit status.
     *
     * @param message      the message template
     * @param code         the wire identifier; may be {@code null}
     * @param responseCode the HTTP status
     * @return the inline code
     */
    public static ExceptionCode exceptionCode(String message, String code, int responseCode) {
        return exceptionCode(new LocalizedString(message), code, responseCode);
    }

    /**
     * Creates a code from a localized map using the default client status.
     *
     * @param localized the localized messages keyed by language tag
     * @return the inline code
     */
    public static ExceptionCode exceptionCode(Map<String, String> localized) {
        return exceptionCode(localized, null, DEFAULT_RESPONSE_CODE);
    }

    /**
     * Creates a code from a localized map and an explicit wire identifier.
     *
     * @param localized the localized messages keyed by language tag
     * @param code      the wire identifier; may be {@code null}
     * @return the inline code
     */
    public static ExceptionCode exceptionCode(Map<String, String> localized, String code) {
        return exceptionCode(localized, code, DEFAULT_RESPONSE_CODE);
    }

    /**
     * Creates a code from a localized map, an explicit wire identifier, and an explicit status.
     *
     * @param localized    the localized messages keyed by language tag
     * @param code         the wire identifier; may be {@code null}
     * @param responseCode the HTTP status
     * @return the inline code
     */
    public static ExceptionCode exceptionCode(Map<String, String> localized, String code, int responseCode) {
        return exceptionCode(new LocalizedString(localized), code, responseCode);
    }

    /**
     * Creates a code from an existing localized string using the default client status.
     *
     * @param localized the localized message
     * @return the inline code
     */
    public static ExceptionCode exceptionCode(LocalizedString localized) {
        return exceptionCode(localized, null, DEFAULT_RESPONSE_CODE);
    }

    /**
     * Creates a code from an existing localized string and an explicit wire identifier.
     *
     * @param localized the localized message
     * @param code      the wire identifier; may be {@code null}
     * @return the inline code
     */
    public static ExceptionCode exceptionCode(LocalizedString localized, String code) {
        return exceptionCode(localized, code, DEFAULT_RESPONSE_CODE);
    }

    /**
     * Creates a code from an existing localized string, an explicit wire identifier, and an
     * explicit status.
     *
     * @param localized    the localized message
     * @param code         the wire identifier; may be {@code null}
     * @param responseCode the HTTP status
     * @return the inline code
     */
    public static ExceptionCode exceptionCode(LocalizedString localized, String code, int responseCode) {
        return new InlineExceptionCode(code, localized, responseCode);
    }
}
