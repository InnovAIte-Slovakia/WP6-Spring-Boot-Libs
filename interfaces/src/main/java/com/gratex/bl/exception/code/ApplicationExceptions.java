// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception.code;

import com.gratex.bl.exception.ClientExceptionCode;
import com.gratex.bl.repository.type.LocalizedString;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;

import java.util.Map;

/**
 * Application-level error codes for generic GKO operations.
 *
 * <p>Each constant carries a localized message template and an HTTP status. The wire identifier is
 * derived from the enum and constant name, e.g. {@code ApplicationExceptions.EVENT_NOT_FINISHED}.</p>
 *
 * @see ClientExceptionCode
 */
@Getter
public enum ApplicationExceptions implements ClientExceptionCode {

    // *********** End user errors, errors that end user understand and have to
    // be localized

    EVENT_NOT_FINISHED(
            "Event async batch not finished yet and will be checked later.",
            HttpServletResponse.SC_REQUEST_TIMEOUT),

    STALE_CHECK_ERROR(
            "Document was changed by other user. Please read new version of document and type your changes again.",
            HttpServletResponse.SC_CONFLICT,
            Map.of(
                    "sk", "Dokument bol zmenený iným používateľom. Načítajte si prosím novú verziu dokumentu a znova zadajte vaše zmeny.",
                    "cs", "Dokument byl změněn jiným uživatelem. Načtěte si prosím novou verzi dokumentu a znovu zadejte vaše změny."
            )),

    RESOURCE_NOT_FOUND(
            "Resource not found {0}. Contact your administrator.",
            HttpServletResponse.SC_NOT_FOUND,
            Map.of(
                    "sk", "Chybný odkaz na stránku {0}. Kontaktujte Vášho administrátora systému.",
                    "cs", "Chybný odkaz na stránku {0}. Kontaktujte Vašeho administrátora systému."
            )),

    METHOD_NOT_ALLOWED(
            "Method not allowed for resource {0}. Contact your administrator.",
            HttpServletResponse.SC_METHOD_NOT_ALLOWED,
            Map.of(
                    "sk", "Nepovolená metóda pre stránku {0}. Kontaktujte Vášho administrátora systému.",
                    "cs", "Nepovolená metoda pro stránku {0}. Kontaktujte Vašeho administrátora systému."
            )),

    ENTITY_NOT_FOUND(
            "Entity not found {0}",
            HttpServletResponse.SC_INTERNAL_SERVER_ERROR),

    INSUFFICIENT_PRIVILEGES(
            "Insufficient privileges",
            HttpServletResponse.SC_FORBIDDEN,
            Map.of(
                    "sk", "Nedostatočné oprávnenia",
                    "cs", "Nedostatečná oprávnění"
            )),

    CURRENT_USER_MISSING_DB(
            "Current user is authenticated but missing in database",
            HttpServletResponse.SC_FORBIDDEN,
            Map.of(
                    "sk", "Prihlásený používateľ sa nenachádza v databáze",
                    "cs", "Prihlásený používateľ sa nenachádza v databáze"
            )),

    CURRENT_USER_MISSING_CACHE(
            "Current user is authenticated but missing in cache",
            HttpServletResponse.SC_FORBIDDEN,
            Map.of(
                    "sk", "Prihlásený používateľ sa nenachádza v cache",
                    "cs", "Prihlásený používateľ sa nenachádza v cache"
            )),

    TENANT_NOT_ALLOWED(
            "Tenant not allowed",
            HttpServletResponse.SC_FORBIDDEN),

    TENANT_REQUIRED(
            "Tenant required",
            HttpServletResponse.SC_FORBIDDEN),

    // exception thrown to caller as client error with http status 400
    // it is used in B2B scenarios. Need not to be localized
    INTERNAL_VALIDATION_ERROR(
            "{0}",
            HttpServletResponse.SC_BAD_REQUEST),

    RQL_EXCEPTION(
            "{0}",
            HttpServletResponse.SC_BAD_REQUEST),

    BAD_FORMAT_REVISIONID(
            "Incorrect format of revisionId",
            HttpServletResponse.SC_BAD_REQUEST),

    RQL_NOT_ALLOWED_OPERATOR(
            "Rql query operator {1} not allowed for property {0}.",
            HttpServletResponse.SC_BAD_REQUEST),

    RQL_NOT_ALLOWED_COMBINATION(
            "Rql query field combination is not allowed.",
            HttpServletResponse.SC_BAD_REQUEST),

    RQL_MIN_CHARS_EXCEPTION(
            "Property {0} requires at least {1} characters in rql search expression",
            HttpServletResponse.SC_BAD_REQUEST),

    EMPTY_CONTROLLER_PERMISSION(
            "Controller has empty permission definition. Access denied for {0}",
            HttpServletResponse.SC_FORBIDDEN);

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
    ApplicationExceptions(String text) {
        this(text, DEFAULT_RESPONSE_CODE);
    }

    /**
     * Creates a code with the given message text and HTTP status.
     *
     * @param text         the message template
     * @param responseCode the HTTP status
     */
    ApplicationExceptions(String text, int responseCode) {
        this(text, responseCode, null);
    }

    /**
     * Creates a code with the given message text and localized translations, using the default
     * client status.
     *
     * @param text      the default message template
     * @param localized the localized translations keyed by language tag; may be {@code null}
     */
    ApplicationExceptions(String text, Map<String, String> localized) {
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
    ApplicationExceptions(String text, int responseCode, Map<String, String> localized) {
        this.code = ApplicationExceptions.class.getSimpleName() + "." + name();
        this.message = new LocalizedString(text, localized);
        this.responseCode = responseCode;
    }
}
