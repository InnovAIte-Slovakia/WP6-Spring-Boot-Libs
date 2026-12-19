// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.repository.type;

import com.gratex.bl.application.ApplicationEnvironment;
import com.gratex.bl.application.ApplicationEnvironmentStatic;
import com.gratex.bl.database.LocalizedStringType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.text.Collator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * A string that carries a plain {@code text} value and/or a map of translations keyed by language
 * tag.
 *
 * <p>Java port of the former Groovy implementation. Groovy truthiness is preserved deliberately: a
 * {@code null} or empty {@code text} is treated as absent, and an empty {@code localized} map is
 * treated as absent. Non-obvious behavior (for example a {@code null} comparison throwing, or
 * {@link #toString()} returning {@code null}) is kept for behavior compatibility and is pinned by
 * {@code com.gratex.bl.repository.type.LocalizedStringTest}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@AllArgsConstructor
public class LocalizedString implements Cloneable, Comparable<LocalizedString>, LocalizedStringType {

    /**
     * Plain, non-localized text; treated as absent when {@code null} or empty.
     */
    private String text;

    /**
     * Translations keyed by full language tag (for example {@code sk-SK}) or bare language code
     * ({@code sk}); treated as absent when {@code null} or empty.
     */
    private Map<String, String> localized;

    /**
     * Creates an instance carrying plain text only.
     *
     * @param text the plain text, possibly {@code null}
     */
    public LocalizedString(String text) {
        this.text = text;
    }

    /**
     * Creates an instance carrying translations only.
     *
     * @param localized translations keyed by language tag or bare language code, possibly
     *                  {@code null}
     */
    public LocalizedString(Map<String, String> localized) {
        this.localized = localized;
    }

    /**
     * Converts a supported source value into a {@code LocalizedString}.
     *
     * @param from a {@code LocalizedString}, {@code String} or {@code Map}
     * @return the same instance for a {@code LocalizedString}, a wrapped value otherwise, or
     * {@code null} for an unsupported input
     */
    public static LocalizedString fromObject(Object from) {
        if (from instanceof LocalizedString localizedString) {
            return localizedString;
        }
        if (from instanceof String text) {
            return new LocalizedString(text);
        }
        if (from instanceof Map) {
            Map<String, String> localized = (Map<String, String>) from;
            return new LocalizedString(localized);
        }
        return null;
    }

    /**
     * Finds the translation for the given locale.
     *
     * <p>Lookup tries the full language tag (for example {@code sk-SK}) first and then the bare
     * language ({@code sk}); empty translations are skipped. Unlike the other lookup methods this
     * one dereferences {@code localized} without a null check, so it throws when the map is
     * {@code null}.</p>
     *
     * @param locale the locale to look up; must not be {@code null}
     * @return the matching translation, or {@code null} if none applies
     */
    public String findValue(Locale locale) {
        String result = localized.get(locale.toLanguageTag());
        if (result != null && !result.isEmpty()) {
            return result;
        }

        result = localized.get(locale.getLanguage());
        if (result != null && !result.isEmpty()) {
            return result;
        }

        return null;
    }

    /**
     * Returns the plain text when present, otherwise the translation for the application's default
     * language.
     *
     * <p>Falls back to {@link Locale#getDefault()} when no default language is configured, and then
     * to {@link #findValue(Locale)}. May return {@code null}, and throws
     * {@link NullPointerException} when there is no plain text and {@code localized} is
     * {@code null} (inherited from {@link #findValue(Locale)}).</p>
     *
     * @return the plain text, the default-language translation, or {@code null}
     */
    public String findDefaultMatch() {
        if (text != null && !text.isEmpty()) {
            return text;
        }

        Locale defaultLang = ApplicationEnvironmentStatic.getDefaultLanguage();
        if (defaultLang == null) {
            defaultLang = Locale.getDefault();
        }
        return findValue(defaultLang);
    }

    /**
     * Returns the best translation for the current context, falling back to the plain text.
     *
     * <p>When no translations exist the plain text is returned directly. Otherwise, the translation
     * for the current transaction context language is tried first (only inside a Spring context),
     * then the default language, and finally the plain text. May return {@code null}.</p>
     *
     * @return the context translation, default-language translation, plain text, or {@code null}
     */
    public String findBestMatch() {
        if (localized == null || localized.isEmpty()) {
            return text;
        }

        String result;
        if (ApplicationEnvironmentStatic.isSpringContext()) {
            Locale contextLang = ApplicationEnvironment.tctx().getLanguage();
            result = findValue(contextLang);
            if (result != null && !result.isEmpty()) {
                return result;
            }
        }

        Locale defaultLang = ApplicationEnvironmentStatic.getDefaultLanguage();
        if (defaultLang == null) {
            defaultLang = Locale.getDefault();
        }
        result = findValue(defaultLang);
        if (result != null && !result.isEmpty()) {
            return result;
        }

        return text;
    }

    /**
     * Returns {@link #findBestMatch()} and therefore may return {@code null}.
     *
     * @return the best match, or {@code null}
     */
    @Override
    public String toString() {
        return findBestMatch();
    }

    /**
     * Returns the value exposed through the {@link LocalizedStringType} contract: the translations
     * map when non-empty, otherwise the plain text.
     *
     * @return the translations map, the plain text, or {@code null}
     */
    @Override
    public Object getValue() {
        return localized != null && !localized.isEmpty() ? localized : text;
    }

    /**
     * Compares equality by class and by {@link #findDefaultMatch()}, so differing full translation
     * maps may still be considered equal when their default matches agree.
     *
     * <p>The identity check short-circuits first, so comparing an instance to itself always returns
     * {@code true}. Comparing to {@code null} throws {@link NullPointerException} because the class
     * check dereferences the argument before any null check; this is preserved for behavior
     * compatibility.</p>
     *
     * @param o the object to compare with
     * @return {@code true} if both are {@code LocalizedString} instances with equal default matches
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (getClass() != o.getClass()) {
            return false;
        }

        LocalizedString that = (LocalizedString) o;

        String ours = findDefaultMatch();
        String theirs = that.findDefaultMatch();

        return Objects.equals(ours, theirs);
    }

    /**
     * Returns the hash of {@link #findDefaultMatch()}, keeping the {@link #equals(Object)}
     * contract, or {@code 0} when the default match is {@code null}.
     *
     * <p>Throws {@link NullPointerException} under the same conditions as
     * {@link #findDefaultMatch()}.</p>
     *
     * @return the hash code of the default match, or {@code 0}
     */
    @Override
    public int hashCode() {
        String ours = findDefaultMatch();
        return ours != null ? ours.hashCode() : 0;
    }

    /**
     * Creates a copy holding the same plain text and a new {@link LinkedHashMap} of the current
     * translations.
     *
     * <p>Because the map is copied eagerly, calling this method with {@code localized == null}
     * throws a {@link NullPointerException}; this is preserved for behavior compatibility.</p>
     *
     * @return a clone with a copied translations map
     */
    @Override
    public LocalizedString clone() {
        return new LocalizedString(text, new LinkedHashMap<>(localized));
    }

    /**
     * Compares the {@link #toString()} best matches using a {@link Collator} for the current context
     * locale (or the JVM default locale outside a Spring context).
     *
     * <p>{@code null} best matches are treated as empty strings for comparison.</p>
     *
     * @param o the other instance; must not be {@code null}
     * @return a negative integer, zero, or a positive integer as this instance sorts before, equal
     * to, or after {@code o}
     */
    @Override
    public int compareTo(LocalizedString o) {
        Objects.requireNonNull(o);

        Locale locale = ApplicationEnvironmentStatic.isSpringContext()
                ? ApplicationEnvironment.tctx().getLocale()
                : Locale.getDefault();

        Collator collator = Collator.getInstance(locale);
        String thisStr = nullToEmpty(this.toString());
        String otherStr = nullToEmpty(o.toString());

        return collator.compare(thisStr, otherStr);
    }

    /**
     * Returns {@code value}, or the empty string when it is {@code null}.
     *
     * @param value the value to normalize
     * @return the value itself, or {@code ""} for {@code null}
     */
    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
