// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.repository.type

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.application.ApplicationEnvironmentTestSupport
import com.gratex.bl.interfaces.TransactionContext
import groovy.transform.CompileStatic
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.context.ApplicationContext

import java.util.stream.Stream

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotSame
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.when

/**
 * Behavior-pinning tests for {@link LocalizedString}. Each test sets its own process state
 * (default locale, {@code ApplicationEnvironmentStatic} flags) and does not rely on values left
 * by other test classes; {@code QUIRK}-marked tests pin established but non-obvious behavior and change only
 * with a deliberate production change.
 */
@CompileStatic
class LocalizedStringTest {

    private static final Locale ORIGINAL_LOCALE = Locale.getDefault()

    @BeforeEach
    void isolateStaticState() {
        Locale.setDefault(Locale.US)
        ApplicationEnvironmentTestSupport.setDefaultLanguage(null)
        ApplicationEnvironmentTestSupport.setIsSpringContext(false)
    }

    @AfterAll
    static void resetProcessState() {
        Locale.setDefault(ORIGINAL_LOCALE)
        ApplicationEnvironmentTestSupport.setDefaultLanguage(null)
        ApplicationEnvironmentTestSupport.setIsSpringContext(false)
        new ApplicationEnvironment().setApplicationContext(null)
    }

    // =====================================================================
    // constructors
    // =====================================================================

    @Test
    void textConstructorStoresTextAndLeavesLocalizedNull() {
        LocalizedString ls = new LocalizedString('hello')

        assertEquals('hello', ls.text)
        assertNull(ls.localized)
    }

    @Test
    void mapConstructorStoresLocalizedAndLeavesTextNull() {
        LocalizedString ls = new LocalizedString([en: 'hello'])

        assertEquals([en: 'hello'], ls.localized)
        assertNull(ls.text)
    }

    @Test
    void textAndMapConstructorStoresBoth() {
        LocalizedString ls = new LocalizedString('hello', [de: 'hallo'])

        assertEquals('hello', ls.text)
        assertEquals([de: 'hallo'], ls.localized)
    }

    // =====================================================================
    // fromObject
    // =====================================================================

    @Test
    void fromObjectReturnsTheSameLocalizedStringInstance() {
        LocalizedString source = new LocalizedString('x')

        assertSame(source, LocalizedString.fromObject(source))
    }

    @Test
    void fromObjectWrapsStringAsTextOnly() {
        LocalizedString ls = LocalizedString.fromObject('x')

        assertEquals('x', ls.text)
        assertNull(ls.localized)
    }

    @Test
    void fromObjectWrapsMapAsLocalizedOnly() {
        LocalizedString ls = LocalizedString.fromObject([en: 'x'])

        assertEquals([en: 'x'], ls.localized)
        assertNull(ls.text)
    }

    @ParameterizedTest(name = '{0}')
    @MethodSource('unsupportedFromObjectInputs')
    void fromObjectOfUnsupportedInputIsNull(String name, Object input) {
        assertNull(LocalizedString.fromObject(input))
    }

    // =====================================================================
    // findValue
    // =====================================================================

    @ParameterizedTest(name = '{0}')
    @MethodSource('findValueCases')
    void findValueResolvesByFullLanguageTagThenLanguage(String name,
                                                        Map<String, String> localized,
                                                        Locale locale,
                                                        String expected) {
        assertEquals(expected, new LocalizedString(localized).findValue(locale))
    }

    @Test
    void findValueOnNullLocalizedThrowsNullPointerException() {
        LocalizedString ls = new LocalizedString('only text')

        assertThrows(NullPointerException) { ls.findValue(Locale.US) }
    }

    // =====================================================================
    // findDefaultMatch
    // =====================================================================

    @Test
    void findDefaultMatchPrefersTextOverLocalized() {
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.ENGLISH)
        LocalizedString ls = new LocalizedString('text', [en: 'localized'])

        assertEquals('text', ls.findDefaultMatch())
    }

    @Test
    void findDefaultMatchUsesConfiguredDefaultLanguageWhenTextIsAbsent() {
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.GERMAN)
        LocalizedString ls = new LocalizedString([de: 'hallo', en: 'hello'])

        assertEquals('hallo', ls.findDefaultMatch())
    }

    @Test
    void findDefaultMatchFallsBackToSystemDefaultLocaleWhenNoDefaultLanguageConfigured() {
        ApplicationEnvironmentTestSupport.setDefaultLanguage(null)
        LocalizedString ls = new LocalizedString([en: 'hello'])

        assertEquals('hello', ls.findDefaultMatch())
    }

    @Test
    void findDefaultMatchReturnsNullWhenNothingMatches() {
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.ENGLISH)
        LocalizedString ls = new LocalizedString([de: 'hallo'])

        assertNull(ls.findDefaultMatch())
    }

    /**
     * QUIRK: an empty text string is Groovy-falsy, so it is treated as absent and the localized
     * value wins; verified at runtime.
     */
    @Test
    void findDefaultMatchTreatsEmptyTextAsAbsent() {
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.ENGLISH)
        LocalizedString ls = new LocalizedString('', [en: 'hello'])

        assertEquals('hello', ls.findDefaultMatch())
    }

    @Test
    void findDefaultMatchOnNullLocalizedAndNoTextThrowsNullPointerException() {
        LocalizedString ls = new LocalizedString((String) null)

        assertThrows(NullPointerException) { ls.findDefaultMatch() }
    }

    // =====================================================================
    // findBestMatch
    // =====================================================================

    @Test
    void findBestMatchReturnsTextWhenLocalizedIsNull() {
        LocalizedString ls = new LocalizedString('text')

        assertEquals('text', ls.findBestMatch())
    }

    @Test
    void findBestMatchReturnsTextForEmptyLocalizedMapEvenInSpringContextWithoutTransactionContext() {
        LocalizedString ls = new LocalizedString('text', [:])

        assertEquals('text', ls.findBestMatch())
    }

    @Test
    void findBestMatchReturnsNullForEmptyLocalizedMapAndNullText() {
        LocalizedString ls = new LocalizedString((String) null, [:])

        assertNull(ls.findBestMatch())
    }

    @Test
    void findBestMatchUsesTransactionLanguageInsideSpringContext() {
        installTransactionContext(Locale.GERMAN, null)
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.ENGLISH)
        LocalizedString ls = new LocalizedString('text', [de: 'hallo', en: 'hello'])

        assertEquals('hallo', ls.findBestMatch())
    }

    @Test
    void findBestMatchFallsBackToDefaultLanguageWhenTransactionLanguageMisses() {
        installTransactionContext(Locale.FRENCH, null)
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.ENGLISH)
        LocalizedString ls = new LocalizedString('text', [en: 'hello'])

        assertEquals('hello', ls.findBestMatch())
    }

    @Test
    void findBestMatchFallsBackToTextWhenNoLocalizedValueMatches() {
        installTransactionContext(Locale.FRENCH, null)
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.ENGLISH)
        LocalizedString ls = new LocalizedString('text', [de: 'hallo'])

        assertEquals('text', ls.findBestMatch())
    }

    @Test
    void findBestMatchUsesDefaultLanguageOutsideSpringContext() {
        ApplicationEnvironmentTestSupport.setIsSpringContext(false)
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.ENGLISH)
        LocalizedString ls = new LocalizedString('text', [en: 'hello'])

        assertEquals('hello', ls.findBestMatch())
    }

    @Test
    void findBestMatchFallsBackToSystemDefaultLocaleWhenNoDefaultLanguageConfigured() {
        ApplicationEnvironmentTestSupport.setIsSpringContext(false)
        ApplicationEnvironmentTestSupport.setDefaultLanguage(null)
        LocalizedString ls = new LocalizedString('text', [en: 'hello'])

        assertEquals('hello', ls.findBestMatch())
    }

    // =====================================================================
    // toString
    // =====================================================================

    @Test
    void toStringReturnsTheBestMatch() {
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.ENGLISH)
        LocalizedString ls = new LocalizedString('text', [en: 'hello'])

        assertEquals('hello', ls.toString())
    }

    // =====================================================================
    // getValue
    // =====================================================================

    @Test
    void getValueReturnsLocalizedMapWhenPresent() {
        Map<String, String> localized = [en: 'hello']
        LocalizedString ls = new LocalizedString(localized)

        Object value = ls.getValue()

        assertTrue(value instanceof Map)
        assertEquals(localized, value)
    }

    @Test
    void getValueReturnsTextWhenLocalizedIsNull() {
        assertEquals('text', new LocalizedString('text').getValue())
    }

    /**
     * QUIRK: an empty localized map is Groovy-falsy, so {@code getValue()} falls through to text;
     * verified at runtime.
     */
    @Test
    void getValueReturnsTextForEmptyLocalizedMap() {
        assertEquals('text', new LocalizedString('text', [:]).getValue())
    }

    @Test
    void getValueReturnsNullForEmptyLocalizedMapAndNullText() {
        assertNull(new LocalizedString((String) null, [:]).getValue())
    }

    // =====================================================================
    // equals
    // =====================================================================

    /**
     * QUIRK: the identity short-circuit runs before {@link LocalizedString#findDefaultMatch()}, so
     * an all-null instance is equal to itself instead of throwing; verified at runtime.
     */
    @Test
    void equalsIsReflexiveEvenWhenAllFieldsAreNull() {
        LocalizedString ls = new LocalizedString((String) null)

        assertTrue(ls.equals(ls))
    }

    @Test
    void equalsReturnsFalseForAnotherType() {
        assertFalse(new LocalizedString('text').equals('text'))
    }

    /**
     * QUIRK: comparing to {@code null} dereferences {@code o.class} before any null check, so
     * {@code equals(null)} throws instead of returning false; verified at runtime.
     */
    @Test
    void equalsOnNullThrowsNullPointerException() {
        LocalizedString ls = new LocalizedString('text')

        assertThrows(NullPointerException) { ls.equals(null) }
    }

    @Test
    void equalsComparesTheDefaultMatchAcrossTextAndLocalized() {
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.ENGLISH)
        LocalizedString textOnly = new LocalizedString('hello')
        LocalizedString localizedOnly = new LocalizedString([en: 'hello'])

        assertTrue(textOnly.equals(localizedOnly))
        assertTrue(localizedOnly.equals(textOnly))
    }

    /**
     * QUIRK: equality is based only on the default match, so two instances with different
     * non-default translations are still equal; verified at runtime.
     */
    @Test
    void equalsIgnoresNonDefaultLocalizedEntries() {
        LocalizedString a = new LocalizedString('hello')
        LocalizedString b = new LocalizedString('hello', [de: 'hallo'])

        assertTrue(a.equals(b))
    }

    @Test
    void equalsReturnsFalseWhenDefaultMatchesDiffer() {
        assertFalse(new LocalizedString('a').equals(new LocalizedString('b')))
    }

    @Test
    void twoEmptyLocalizedStringsAreEqual() {
        LocalizedString a = new LocalizedString((String) null, [:])
        LocalizedString b = new LocalizedString((String) null, [:])

        assertTrue(a.equals(b))
    }

    // =====================================================================
    // hashCode
    // =====================================================================

    @Test
    void hashCodeOfTextUsesTextHash() {
        assertEquals('hello'.hashCode(), new LocalizedString('hello').hashCode())
    }

    @Test
    void hashCodeIsZeroWhenDefaultMatchIsNull() {
        assertEquals(0, new LocalizedString((String) null, [:]).hashCode())
    }

    @Test
    void equalInstancesShareHashCode() {
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.ENGLISH)
        LocalizedString textOnly = new LocalizedString('hello')
        LocalizedString localizedOnly = new LocalizedString([en: 'hello'])

        assertEquals(textOnly, localizedOnly)
        assertEquals(textOnly.hashCode(), localizedOnly.hashCode())
    }

    // =====================================================================
    // clone
    // =====================================================================

    @Test
    void cloneReturnsANewInstanceWithCopiedValues() {
        LocalizedString original = new LocalizedString('text', [en: 'hello'])

        Object copy = original.clone()

        assertTrue(copy instanceof LocalizedString)
        LocalizedString cloned = (LocalizedString) copy
        assertNotSame(original, cloned)
        assertEquals('text', cloned.text)
        assertEquals([en: 'hello'], cloned.localized)
    }

    @Test
    void cloneLocalizedMapIsIndependentOfOriginal() {
        LocalizedString original = new LocalizedString('text', new LinkedHashMap<String, String>([en: 'hello']))

        LocalizedString cloned = (LocalizedString) original.clone()
        cloned.localized['en'] = 'changed'

        assertEquals('hello', original.localized['en'])
    }

    /**
     * QUIRK: {@code clone()} copies {@code localized} into a new {@link LinkedHashMap} without a
     * null guard, so cloning a text-only instance throws; verified at runtime.
     */
    @Test
    void cloneOfTextOnlyInstanceThrowsNullPointerException() {
        LocalizedString original = new LocalizedString('text')

        assertThrows(NullPointerException) { original.clone() }
    }

    // =====================================================================
    // compareTo
    // =====================================================================

    @Test
    void compareToIsZeroForEqualValues() {
        assertEquals(0, new LocalizedString('a').compareTo(new LocalizedString('a')))
    }

    @Test
    void compareToOrdersAsciiValuesByDefaultCollation() {
        assertTrue(new LocalizedString('a').compareTo(new LocalizedString('b')) < 0)
        assertTrue(new LocalizedString('b').compareTo(new LocalizedString('a')) > 0)
    }

    @Test
    void compareToUsesTheBestMatchNotTheRawText() {
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.ENGLISH)
        LocalizedString a = new LocalizedString('m')
        LocalizedString b = new LocalizedString('z', [en: '0'])

        assertTrue(a.compareTo(b) > 0)
    }

    @Test
    void compareToTreatsANullBestMatchAsEmptyString() {
        LocalizedString empty = new LocalizedString((String) null, [:])

        assertTrue(empty.compareTo(new LocalizedString('a')) < 0)
        assertTrue(new LocalizedString('a').compareTo(empty) > 0)
    }

    /**
     * QUIRK: the right operand is dereferenced before comparison, so {@code compareTo(null)} throws;
     * verified at runtime.
     */
    @Test
    void compareToOnNullThrowsNullPointerException() {
        assertThrows(NullPointerException) { new LocalizedString('a').compareTo(null) }
    }

    @Test
    void compareToUsesTransactionLocaleInsideSpringContext() {
        installTransactionContext(Locale.ENGLISH, Locale.of('cs'))

        assertTrue(new LocalizedString('ch').compareTo(new LocalizedString('h')) > 0)
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static void installTransactionContext(Locale language, Locale locale) {
        TransactionContext tx = mock(TransactionContext)
        when(tx.getLanguage()).thenReturn(language)
        if (locale != null) {
            when(tx.getLocale()).thenReturn(locale)
        }

        ApplicationContext ctx = mock(ApplicationContext)
        when(ctx.getBean(TransactionContext.class)).thenReturn(tx)

        installApplicationContext(ctx)
        ApplicationEnvironmentTestSupport.setIsSpringContext(true)
    }

    private static void installApplicationContext(ApplicationContext ctx) {
        ApplicationEnvironment appEnv = new ApplicationEnvironment()
        appEnv.setApplicationContext(ctx)
    }

    private static Stream<Arguments> unsupportedFromObjectInputs() {
        Stream.of(
                Arguments.of('integer', 1),
                Arguments.of('boolean', Boolean.TRUE),
                Arguments.of('plain object', new Object())
        )
    }

    private static Stream<Arguments> findValueCases() {
        Stream.of(
                Arguments.of('full language tag wins',
                        ['en-US': 'US', 'en': 'EN'] as Map<String, String>, Locale.of('en', 'US'), 'US'),
                Arguments.of('language fallback when full tag is missing',
                        ['en': 'EN'] as Map<String, String>, Locale.of('en', 'US'), 'EN'),
                // QUIRK: an empty full-tag value is falsy, so the language entry is used instead
                Arguments.of('empty full tag value falls back to language',
                        ['en-US': '', 'en': 'EN'] as Map<String, String>, Locale.of('en', 'US'), 'EN'),
                Arguments.of('no matching key yields null',
                        ['de': 'DE'] as Map<String, String>, Locale.of('en', 'US'), null),
                Arguments.of('empty map yields null',
                        [:] as Map<String, String>, Locale.of('en', 'US'), null)
        )
    }
}
