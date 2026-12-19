// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception.code;

import com.gratex.bl.exception.ClientExceptionCode;
import com.gratex.bl.repository.type.LocalizedString;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;

import java.util.Map;

/**
 * Authentication and security-token error codes.
 *
 * <p>Each constant carries a localized message template and an HTTP status. The wire identifier is
 * derived from the enum and constant name, e.g. {@code AuthenticationExceptions.BAD_CREDENTIALS}.</p>
 *
 * @see ClientExceptionCode
 */
@Getter
public enum AuthenticationExceptions implements ClientExceptionCode {

    // *********** End user errors, errors that end user understand and have to
    // be localized

    BAD_CREDENTIALS(
            "Bad username or password",
            HttpServletResponse.SC_UNAUTHORIZED,
            Map.of(
                    "sk", "Chybné heslo alebo meno používateľa.",
                    "cs", "Chybné heslo nebo uživatelské jméno."
            )),

    INVALID_TOKEN(
            "Invalid or expired security token",
            HttpServletResponse.SC_UNAUTHORIZED,
            Map.of(
                    "sk", "Neplatný alebo expirovaný bezpečnostný kód.",
                    "cs", "Neplatný nebo expirovaný bezpečnostní kód."
            )),

    USER_MUST_CHANGE_PASSWORD(
            "User must change password",
            HttpServletResponse.SC_UNAUTHORIZED,
            Map.of(
                    "sk", "Uživatel si musí zmeniť heslo.",
                    "cs", "Uživatel si musí změnit heslo."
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
    AuthenticationExceptions(String text) {
        this(text, DEFAULT_RESPONSE_CODE);
    }

    /**
     * Creates a code with the given message text and HTTP status.
     *
     * @param text         the message template
     * @param responseCode the HTTP status
     */
    AuthenticationExceptions(String text, int responseCode) {
        this(text, responseCode, null);
    }

    /**
     * Creates a code with the given message text and localized translations, using the default
     * client status.
     *
     * @param text      the default message template
     * @param localized the localized translations keyed by language tag; may be {@code null}
     */
    AuthenticationExceptions(String text, Map<String, String> localized) {
        this(text, DEFAULT_RESPONSE_CODE, localized);
    }

    /**
     * Creates a code with the given message text, HTTP status, and localized translations.
     *
     * <p>This constructor also derives the wire identifier from the enum and constant name.</p>
     *
     * @param text         the default message template
     * @param responseCode the HTTP status
     * @param localized    the localized translations keyed by language tag; may be {@code null}
     */
    AuthenticationExceptions(String text, int responseCode, Map<String, String> localized) {
        this.code = AuthenticationExceptions.class.getSimpleName() + "." + name();
        this.message = new LocalizedString(text, localized);
        this.responseCode = responseCode;
    }
}
