// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception.code;

import com.gratex.bl.exception.ServerExceptionCode;
import com.gratex.bl.repository.type.LocalizedString;
import lombok.Getter;

import java.util.Map;

/**
 * Internal infrastructure error codes.
 *
 * <p>These are server-side failures and default to HTTP 500. Each constant carries a localized
 * message template and an HTTP status; the wire identifier is derived from the enum and constant
 * name, e.g. {@code InfrastructureExceptions.DB_WRITE_ERROR}.</p>
 *
 * @see ServerExceptionCode
 */
@Getter
public enum InfrastructureExceptions implements ServerExceptionCode {

    // *********** End user errors, errors that end user understand and have to
    // be localized
    GENERIC_INFRA_ERROR(
            "Generic infrastructure error. Please try later or contact your administrator",
            Map.of(
                    "sk", "Všeobecná chyba infraštruktúry. Prosím skúste neskôr alebo kontaktujte Vášho administrátora systému.",
                    "cs", "Obecná chyba infrastruktury. Prosím zkuste později nebo kontaktujte Vašeho administrátora systému."
            )),

    CACHE_MISSING_ITEM(
            "Missing item in cache with code: {0} , in cache provider: {1}",
            Map.of(
                    "sk", "Chýba položka v cache s kódom: {0}, v cache providerovi: {1}.",
                    "cs", "Chybí položka v cache s kódem: {0}, v cache providerovi: {1}."
            )),

    INTERNAL_DB_WRITE_ERROR(
            "Internal database write error:\n {0}",
            Map.of(
                    "sk", "Interná chyba počas zápisu do databázy:\n {0}.",
                    "cs", "Interní chyba během zápisu do databáze:\n {0}."
            )),

    CACHE_DUPLICATE_ITEM(
            "Duplicate item in cache with code: {0} , in cache provider: {1}",
            Map.of(
                    "sk", "Duplicitná položka v cache s kódom: {0}, v cache providerovi: {1}.",
                    "cs", "Duplicitní položka v cache s kódem: {0}, v cache providerovi: {1}."
            )),

    EVENT_CIRCUIT_BREAKER(
            "Event circuit breaker on class: {0}",
            Map.of(
                    "sk", "Event circuit breaker v triede: {0}.",
                    "cs", "Event circuit breaker v tříde: {0}."
            )),

    RULE_EXECUTION_ERROR(
            "Error in applying business rules",
            Map.of(
                    "sk", "Chyba počas uplatňovania businessových pravidiel.",
                    "cs", "Chyba během uplatňování businessových pravidel."
            )),

    BATCH_EXECUTION_ERROR(
            "Error while evaluating entity id: {0} , job : {1}",
            Map.of(
                    "sk", "Chyba počas vyhodnocovania entity id: {0}, úloha: {1}.",
                    "cs", "Chyba během vyhodnocování entity id: {0}, úloha: {1}."
            )),

    PERMISSION_EXECUTION_ERROR(
            "Error in applying token permissions. Token not defined in ActivityModel or SecurityModel. Token: {0}",
            Map.of(
                    "sk", "Chyba počas uplatňovania povolení tokenu. Token nie je definovaný v ActivityModel alebo SecurityModel. Token: {0}.",
                    "cs", "Chyba během používání povolení tokenu. Token není definován v ActivityModel nebo SecurityModel. Token: {0}."
            )),

    MISSING_ITEM_ID_VALUE(
            "Keys (properties with itemId=true) not found on path: {0} in value: {1}",
            Map.of(
                    "sk", "Kľúče (properties s itemId=true) sa nenašli na ceste: {0} v hodnote: {1}.",
                    "cs", "Klíče (properties s itemId=true) nebyly nalezeny na cestě: {0} v hodnotě: {1}."
            )),

    MISSING_ITEM_ID_PROPERTIES(
            "Keys (properties with itemId=true) are required in model on path: {0} , model :{1}",
            Map.of(
                    "sk", "Kľúče (properties s itemId=true) sa vyžadujú v modeli na ceste: {0}, model :{1}.",
                    "cs", "Klíče (properties s itemId=true) jsou vyžadovány v modelu na cestě: {0}, model :{1}."
            )),

    MISSING_PROPERTIES(
            "\"Properties are required in model on path: {0} , model : {1}",
            Map.of(
                    "sk", "Properties sú povinné v modeli na ceste: {0}, model : {1}.",
                    "cs", "Properties jsou povinné v modelu na cestě: {0}, model : {1}."
            )),

    GROOVY_PARSER_ERROR(
            "Groovy rule parser error: {0}",
            Map.of(
                    "sk", "Groovy rule parser problém: {0}.",
                    "cs", "Groovy rule parser problém: {0}."
            )),

    DB_WRITE_ERROR(
            "DB write failed on sql exception, retry count: {0}",
            Map.of(
                    "sk", "Zápis do databázy zlyhal na SQL výnimke, počet opakovaní: {0}.",
                    "cs", "Zápis do databáze selhal na SQL výjimce, počet opakování: {0}."
            )),

    DB_COMPENSATION_ERROR(
            "Bulk insert failed and compensation command failed",
            Map.of(
                    "sk", "Zlyhalo hromadné vkladanie a príkaz kompenzácie zlyhal.",
                    "cs", "Selhalo hromadné vkládání a příkaz kompenzace selhal."
            ));

    /** Wire identifier of the constant, derived from the enum and constant name. */
    private final String code;

    /** Localized message template of the constant. */
    private final LocalizedString message;

    /** HTTP status of the constant. */
    private final int responseCode;

    /**
     * Creates a code with the given message text and the default server status.
     *
     * @param text the message template
     */
    InfrastructureExceptions(String text) {
        this(text, DEFAULT_RESPONSE_CODE);
    }

    /**
     * Creates a code with the given message text and HTTP status.
     *
     * @param text         the message template
     * @param responseCode the HTTP status
     */
    InfrastructureExceptions(String text, int responseCode) {
        this(text, responseCode, null);
    }

    /**
     * Creates a code with the given message text and localized translations, using the default
     * server status.
     *
     * @param text      the default message template
     * @param localized the localized translations keyed by language tag; may be {@code null}
     */
    InfrastructureExceptions(String text, Map<String, String> localized) {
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
    InfrastructureExceptions(String text, int responseCode, Map<String, String> localized) {
        this.code = InfrastructureExceptions.class.getSimpleName() + "." + name();
        this.message = new LocalizedString(text, localized);
        this.responseCode = responseCode;
    }
}
