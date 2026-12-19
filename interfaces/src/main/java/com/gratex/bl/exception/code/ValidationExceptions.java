// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception.code;

import com.gratex.bl.exception.ClientExceptionCode;
import com.gratex.bl.repository.type.LocalizedString;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * Validation error codes for input data, models, and RQL queries.
 *
 * <p>Each constant carries a localized message template and an HTTP status. The wire identifier is
 * derived from the enum and constant name, e.g. {@code ValidationExceptions.INVALID_ARGUMENT}.</p>
 *
 * @see ClientExceptionCode
 */
@Getter
public enum ValidationExceptions implements ClientExceptionCode {

    // *********** End user errors, errors that end user understand and have to
    // be localized

    LANGUAGE_NOT_ALLOWED(
            "Language not allowed: {0}, Allowed values are: {1}",
            Map.of(
                    "sk", "Jazyk nie je povolený: {0}, Povolené hodnoty sú: {1}.",
                    "cs", "Jazyk není povolen: {0}, Povolené hodnoty jsou: {1}."
            )),

    SCHEMA_VALIDATION_ERROR(
            "Input data are invalid according to validation schema",
            Map.of(
                    "sk", "Vstupné dáta sú neplatné podľa validačnej schémy.",
                    "cs", "Vstupní data jsou neplatná podle validační schémy."
            )),

    SCHEMA_SERVER_VALIDATION_ERROR(
            "Server data are invalid according to validation schema",
            HttpStatus.INTERNAL_SERVER_ERROR,
            Map.of(
                    "sk", "Dáta na serveri sú neplatné podľa validačnej schémy.",
                    "cs", "Data na serveru jsou neplatná podle validační schémy."
            )),

    MODEL_VALIDATION_ERROR(
            "Input data are invalid.",
            Map.of(
                    "sk", "Vstupné dáta sú neplatné.",
                    "cs", "Vstupní data jsou neplatná."
            )),

    INSUFFICIENT_RIGHTS(
            "Insufficient rights at property: {1}",
            Map.of(
                    "sk", "Nedostatočné oprávnenia pre zmenu poľa: {1}",
                    "cs", "Nedostatečná oprávnění pro změnu pole: {1}"
            )),

    CONVERSION_VALIDATION_ERROR(
            "Invalid value: {0} at property: {1}",
            Map.of(
                    "sk", "Neplatná hodnota: {0} v poli: {1}.",
                    "cs", "Neplatná hodnota: {0} v poli: {1}."
            )),

    INVALID_ARGUMENT(
            "Invalid argument: {0}",
            Map.of(
                    "sk", "Neplatná hodnota: {0}.",
                    "cs", "Neplatná hodnota: {0}."
            )),

    REQUIRED_ARGUMENT(
            "The following properties are required: {0}",
            Map.of(
                    "sk", "Nasledujúce položky sú povinné: {0}.",
                    "cs", "Následující položky jsou povinné: {0}."
            )),

    VERSION_INTERVAL_ERROR(
            "Version date intervals are overlapping",
            HttpStatus.UNPROCESSABLE_CONTENT,
            Map.of(
                    "sk", "Intervaly dátumov verzií sa prekrývajú.",
                    "cs", "Intervaly datumů verze se překrývají."
            )),

    RQL_VALIDATION_ERROR(
            "Input rql query is invalid according to validation pattern: {0}",
            Map.of(
                    "sk", "Vstupný rql dopyt je neplatný podľa validačného vzoru: {0}.",
                    "cs", "Vstupní rql poptávka je neplatná podle validačního vzoru: {0}."
            )),

    RQL_REQUIRED_PROPERTY_ERROR(
            "Input rql query requires property: {0}",
            Map.of(
                    "sk", "Vstupný rql dopyt vyžaduje atribút: {0}.",
                    "cs", "Vstupní rql poptávka vyžaduje atribut: {0}."
            )),

    MODEL_UNWANTED_PROPERTY_ERROR(
            "Unwanted property: {0} on path: {1}",
            Map.of(
                    "sk", "Nežiadaná property: {0} na ceste: {1}.",
                    "cs", "Nežádaná property: {0} na cestě: {1}."
            )),

    MODEL_REQUIRED_PROPERTY_ERROR(
            "Input data are missing required property: {0} on path: {1}.",
            Map.of(
                    "sk", "Vo vstupných údajoch chýba požadovaný atribút: {0} na ceste: {1}.",
                    "cs", "Ve vstupních údajích chybí požadovaný atribut: {0} na cestě: {1}."
            )),

    MODEL_DUPLICATE_ITEM_ERROR(
            "Input data contains duplicate array items for value: {0} on path: {1}.",
            Map.of(
                    "sk", "Vstupné dáta obsahujú duplicitné položky v poli pre hodnotu: {0} na ceste: {1}.",
                    "cs", "Vstupní data obsahují duplicitní položky v poli pro hodnotu: {0} na cestě: {1}."
            )),

    UNIQUE_INTEGRITY_ERROR(
            "Duplicate value: {0} not allowed.",
            Map.of(
                    "sk", "Duplicitná hodnota: {0} nie je povolená.",
                    "cs", "Duplicitní hodnota: {0} není povolena."
            )),

    FILE_NAME_TOO_LONG(
            "File name {0} is too long. Max allowed length is {1}",
            Map.of(
                    "sk", "Názov súboru {0} je príliš dlhý. Maximálna povolená dĺžka je {1}.",
                    "cs", "Název souboru {0} je příliš dlouhý. Maximální povolená délka je {1}."
            )),

    REFERENTIAL_INTEGRITY_ERROR(
            "{0}",
            Map.of(
                    "sk", "{0}",
                    "cs", "{0}"
            )),

    REFERENCE_NOT_FOUND(
            "Reference not found for property {0} containing value: {1} on entity: {2} and path: {3}.",
            Map.of(
                    "sk", "Nenašla sa referencia číselníku pre atribút {0} obsahujúci hodnotu: {1} na entite {2} a ceste {3}.",
                    "cs", "Nenašla se reference číselníku pro atribut {0} obsahující hodnotu: {1} na entite {2} a ceste {3}."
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
    ValidationExceptions(String text) {
        this(text, DEFAULT_RESPONSE_CODE);
    }

    /**
     * Creates a code with the given message text and HTTP status.
     *
     * @param text         the message template
     * @param responseCode the HTTP status
     */
    ValidationExceptions(String text, int responseCode) {
        this(text, responseCode, null);
    }

    /**
     * Creates a code with the given message text and Spring {@link HttpStatus}.
     *
     * @param text         the message template
     * @param responseCode the HTTP status
     */
    ValidationExceptions(String text, HttpStatus responseCode) {
        this(text, responseCode.value(), null);
    }

    /**
     * Creates a code with the given message text and localized translations, using the default
     * client status.
     *
     * @param text      the default message template
     * @param localized the localized translations keyed by language tag; may be {@code null}
     */
    ValidationExceptions(String text, Map<String, String> localized) {
        this(text, DEFAULT_RESPONSE_CODE, localized);
    }

    /**
     * Creates a code with the given message text, Spring {@link HttpStatus}, and localized
     * translations.
     *
     * @param text         the default message template
     * @param responseCode the HTTP status
     * @param localized    the localized translations keyed by language tag; may be {@code null}
     */
    ValidationExceptions(String text, HttpStatus responseCode, Map<String, String> localized) {
        this(text, responseCode.value(), localized);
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
    ValidationExceptions(String text, int responseCode, Map<String, String> localized) {
        this.code = ValidationExceptions.class.getSimpleName() + "." + name();
        this.message = new LocalizedString(text, localized);
        this.responseCode = responseCode;
    }
}
