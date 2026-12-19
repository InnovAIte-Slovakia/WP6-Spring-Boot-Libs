// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception.code;

import com.gratex.bl.exception.ClientExceptionCode;
import com.gratex.bl.repository.type.LocalizedString;

import java.util.Map;

/**
 * Validation error codes for DMS multipart uploads.
 *
 * <p>Each constant carries a localized message template and an HTTP status. The wire identifier is
 * derived from the enum and constant name, e.g. {@code DmsValidationExceptions.EMPTY_MULTIPART}.</p>
 *
 * @see ClientExceptionCode
 */
public enum DmsValidationExceptions implements ClientExceptionCode {

    // *********** End user errors, errors that end user understand and have to
    // be localized
    ONE_FILE_MULTIPART(
            "One file in multipart is required",
            Map.of(
                    "sk", "Vyžaduje sa jeden súbor v ''multipart''",
                    "cs", "Je požadován jeden soubor v ''multipart''"
            )),

    EMPTY_MULTIPART(
            "Empty multipart uploaded. At least one file is required",
            Map.of(
                    "sk", "Bol nahraný prázdny ''multipart''. Vyžaduje sa aspoň jeden súbor.",
                    "cs", "Byl nahrán prázdný ''multipart''. Vyžaduje se alespoň jeden soubor."
            ));

    /** Wire identifier of the constant, derived from the enum and constant name. */
    private final String code;

    /** Localized message template of the constant. */
    private final LocalizedString message;

    /** HTTP status of the constant. */
    private final int responseCode;

    /**
     * Creates a code with the given message text and the default client status.
     *
     * @param text the message template
     */
    DmsValidationExceptions(String text) {
        this(text, DEFAULT_RESPONSE_CODE);
    }

    /**
     * Creates a code with the given message text and HTTP status.
     *
     * @param text         the message template
     * @param responseCode the HTTP status
     */
    DmsValidationExceptions(String text, int responseCode) {
        this(text, null, responseCode);
    }

    /**
     * Creates a code with the given message text and localized translations, using the default
     * client status.
     *
     * @param text      the default message template
     * @param localized the localized translations keyed by language tag; may be {@code null}
     */
    DmsValidationExceptions(String text, Map<String, String> localized) {
        this(text, localized, DEFAULT_RESPONSE_CODE);
    }

    /**
     * Creates a code with the given message text, localized translations, and HTTP status.
     *
     * <p>This constructor also derives the wire identifier from the enum and constant name.</p>
     *
     * @param text         the default message template
     * @param localized    the localized translations keyed by language tag; may be {@code null}
     * @param responseCode the HTTP status
     */
    DmsValidationExceptions(String text, Map<String, String> localized, int responseCode) {
        this.code = DmsValidationExceptions.class.getSimpleName() + "." + name();
        this.message = new LocalizedString(text, localized);
        this.responseCode = responseCode;
    }

    /**
     * Returns the wire identifier of the constant.
     *
     * @return the wire identifier
     */
    @Override
    public String getCode() {
        return code;
    }

    /**
     * Returns the localized message template of the constant.
     *
     * @return the localized message template
     */
    @Override
    public LocalizedString getMessage() {
        return message;
    }

    /**
     * Returns the HTTP status of the constant.
     *
     * @return the HTTP status
     */
    @Override
    public int getResponseCode() {
        return responseCode;
    }
}
