// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception.code;

import com.gratex.bl.exception.ClientExceptionCode;
import com.gratex.bl.repository.type.LocalizedString;
import lombok.Getter;

import java.util.Map;

/**
 * Workflow state and action error codes.
 *
 * <p>Each constant carries a localized message template and an HTTP status. The wire identifier is
 * derived from the enum and constant name, e.g. {@code WorkflowExceptions.WF_ACTION_UNAVAILABLE}.</p>
 *
 * @see ClientExceptionCode
 */
@Getter
public enum WorkflowExceptions implements ClientExceptionCode {

    // *********** End user errors, errors that end user understand and have to
    // be localized

    WF_COMPONENT_MISSING(
            "No component available on path: {1} for workflow: {2}",
            Map.of(
                    "sk", "Žiadny komponent nie je dostupný na ceste: {1} pre workflow: {2}.",
                    "cs", "Žádná komponenta není dostupná na cestě: {1} pro workflow: {2}."
            )),

    WF_START_UNAVAILABLE(
            "Workflow start action not available. Please read new version of document and type your changes again.",
            Map.of(
                    "sk", "Akcia start vo workflow nie je dostupná. Načítajte si prosím novú verziu dokumentu a znova zadajte vaše zmeny.",
                    "cs", "Akce start ve workflow není dostupná. Načtěte si prosím novou verzi dokumentu a znovu zadejte vaše změny."
            )),

    WF_ACTION_UNAVAILABLE(
            "Workflow action not available. Please read new version of document and type your changes again.",
            Map.of(
                    "sk", "Akcia vo workflow nie je dostupná. Načítajte si prosím novú verziu dokumentu a znova zadajte vaše zmeny.",
                    "cs", "Akce ve workflow není dostupná. Načtěte si prosím novou verzi dokumentu a znovu zadejte vaše změny."
            )),

    WF_STATE_UNAVAILABLE(
            "Transition to state {0} not available from state {1} for workflow {2}",
            Map.of(
                    "sk", "Prechod do stavu {0} nie je dostupný zo stavu {1} pre workflow {2}.",
                    "cs", "Přechod do stavu {0} není dostupný ze stavu {1} pro workflow {2}."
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
    WorkflowExceptions(String text) {
        this(text, DEFAULT_RESPONSE_CODE);
    }

    /**
     * Creates a code with the given message text and HTTP status.
     *
     * @param text         the message template
     * @param responseCode the HTTP status
     */
    WorkflowExceptions(String text, int responseCode) {
        this(text, responseCode, null);
    }

    /**
     * Creates a code with the given message text and localized translations, using the default
     * client status.
     *
     * @param text      the default message template
     * @param localized the localized translations keyed by language tag; may be {@code null}
     */
    WorkflowExceptions(String text, Map<String, String> localized) {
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
    WorkflowExceptions(String text, int responseCode, Map<String, String> localized) {
        this.code = WorkflowExceptions.class.getSimpleName() + "." + name();
        this.message = new LocalizedString(text, localized);
        this.responseCode = responseCode;
    }
}
