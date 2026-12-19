// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

import java.util.stream.Stream

import static org.junit.jupiter.api.Assertions.assertArrayEquals
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link StringUtils}.
 *
 * Every test records the OBSERVED contract of the current implementation. QUIRK-marked tests
 * document non-obvious or defective but established behavior that a rewrite must reproduce; they
 * are not bug claims and change only with a deliberate production behavior change.
 *
 * Organized in member order. All fixtures are local so the suite stays self-contained and
 * deterministic.
 */
@CompileStatic
class StringUtilsTest {

    // =====================================================================
    // containsOnlyAlphaNum
    // =====================================================================

    @ParameterizedTest(name = '{0}')
    @MethodSource('alphaNumAcceptedCases')
    void containsOnlyAlphaNumReturnsTrueForAlphaNumericText(String name, String input) {
        assertTrue(StringUtils.containsOnlyAlphaNum(input))
    }

    @ParameterizedTest(name = '{0}')
    @MethodSource('alphaNumRejectedCases')
    void containsOnlyAlphaNumReturnsFalseForOtherCharacters(String name, String input) {
        assertFalse(StringUtils.containsOnlyAlphaNum(input))
    }

    @Test
    void containsOnlyAlphaNumThrowsNullPointerExceptionForNullInput() {
        assertThrows(NullPointerException) { StringUtils.containsOnlyAlphaNum(null) }
    }

    // =====================================================================
    // containsChar
    // =====================================================================

    @Test
    void containsCharFindsTheCharacterAnywhereInTheString() {
        assertTrue(StringUtils.containsChar('abc', c('b')))
        assertTrue(StringUtils.containsChar('abc', c('a')))
        assertTrue(StringUtils.containsChar('abc', c('c')))
    }

    @Test
    void containsCharReturnsFalseWhenTheCharacterIsAbsent() {
        assertFalse(StringUtils.containsChar('abc', c('z')))
        assertFalse(StringUtils.containsChar('', c('a')))
    }

    @Test
    void containsCharThrowsNullPointerExceptionForNullInput() {
        assertThrows(NullPointerException) { StringUtils.containsChar(null, c('a')) }
    }

    // =====================================================================
    // replaceCharByChar
    // =====================================================================

    @Test
    void replaceCharByCharReplacesEveryOccurrence() {
        assertEquals('a-b-c', StringUtils.replaceCharByChar('a.b.c', c('.'), c('-')))
        assertEquals('-a-b-c-', StringUtils.replaceCharByChar('.a.b.c.', c('.'), c('-')))
    }

    @Test
    void replaceCharByCharReturnsTheOriginalContentWhenTheCharacterIsAbsent() {
        assertEquals('abc', StringUtils.replaceCharByChar('abc', c('.'), c('-')))
        assertEquals('', StringUtils.replaceCharByChar('', c('.'), c('-')))
    }

    @Test
    void replaceCharByCharThrowsNullPointerExceptionForNullInput() {
        assertThrows(NullPointerException) { StringUtils.replaceCharByChar(null, c('.'), c('-')) }
    }

    // =====================================================================
    // removeChar
    // =====================================================================

    @Test
    void removeCharRemovesEveryOccurrence() {
        assertEquals('abc', StringUtils.removeChar('a.b.c', c('.')))
        assertEquals('abc', StringUtils.removeChar('.a.b.c.', c('.')))
    }

    @Test
    void removeCharReturnsTheOriginalContentWhenTheCharacterIsAbsent() {
        assertEquals('abc', StringUtils.removeChar('abc', c('.')))
        assertEquals('', StringUtils.removeChar('', c('.')))
    }

    @Test
    void removeCharThrowsNullPointerExceptionForNullInput() {
        assertThrows(NullPointerException) { StringUtils.removeChar(null, c('.')) }
    }

    // =====================================================================
    // wildcardMatch
    // =====================================================================

    @ParameterizedTest(name = '{0}')
    @MethodSource('wildcardMatchCases')
    void wildcardMatchReturnsTheObservedResult(String name, String source, String wildcard, boolean expected) {
        assertEquals(expected, StringUtils.wildcardMatch(source, wildcard))
    }

    /**
     * QUIRK: the memoization table is indexed with the pattern index on the source-length axis,
     * so a pattern whose length differs from the source by two or more dereferences outside the
     * array and throws; verified at runtime. This is an existing defect, pinned so a rewrite
     * does not silently change it.
     */
    @Test
    void wildcardMatchThrowsArrayIndexOutOfBoundsForASingleStarPattern() {
        assertThrows(ArrayIndexOutOfBoundsException) { StringUtils.wildcardMatch('abc', '*') }
    }

    /**
     * QUIRK: a pattern much longer than the source throws the same out-of-bounds exception;
     * verified at runtime.
     */
    @Test
    void wildcardMatchThrowsArrayIndexOutOfBoundsForAMuchLongerPattern() {
        assertThrows(ArrayIndexOutOfBoundsException) { StringUtils.wildcardMatch('abc', '*abc*') }
    }

    /**
     * QUIRK: a pattern much shorter than the source throws the same out-of-bounds exception;
     * verified at runtime.
     */
    @Test
    void wildcardMatchThrowsArrayIndexOutOfBoundsForAMuchShorterPattern() {
        assertThrows(ArrayIndexOutOfBoundsException) { StringUtils.wildcardMatch('abcd', 'a*') }
    }

    @ParameterizedTest(name = '{0}')
    @MethodSource('wildcardMatchNullArgumentCases')
    void wildcardMatchThrowsNullPointerExceptionForNullArgument(String name, String source, String wildcard) {
        assertThrows(NullPointerException) { StringUtils.wildcardMatch(source, wildcard) }
    }

    // =====================================================================
    // splitArray
    // =====================================================================

    @Test
    void splitArrayReturnsEveryPart() {
        assertArrayEquals(['a', 'b', 'c'] as String[], StringUtils.splitArray('a.b.c', '.'))
    }

    @Test
    void splitArrayOfAnEmptyStringIsOneEmptyPart() {
        assertArrayEquals([''] as String[], StringUtils.splitArray('', '.'))
    }

    // =====================================================================
    // split
    // =====================================================================

    @ParameterizedTest(name = '{0}')
    @MethodSource('splitCases')
    void splitReturnsTheObservedParts(String name, String input, String delimiter, List<String> expected) {
        assertEquals(expected, StringUtils.split(input, delimiter))
    }

    /**
     * QUIRK: only the first character of the delimiter argument is used; any further characters
     * are ignored; verified at runtime.
     */
    @Test
    void splitUsesOnlyTheFirstCharacterOfTheDelimiter() {
        assertEquals(['a', '', 'b'], StringUtils.split('a::b', '::'))
        assertEquals(['a', 'b'], StringUtils.split('a.b', '.X'))
    }

    @Test
    void splitThrowsStringIndexOutOfBoundsForAnEmptyDelimiter() {
        assertThrows(StringIndexOutOfBoundsException) { StringUtils.split('abc', '') }
    }

    @ParameterizedTest(name = '{0}')
    @MethodSource('splitNullArgumentCases')
    void splitThrowsNullPointerExceptionForNullArgument(String name, String input, String delimiter) {
        assertThrows(NullPointerException) { StringUtils.split(input, delimiter) }
    }

    // =====================================================================
    // rightTrim
    // =====================================================================

    @ParameterizedTest(name = '{0}')
    @MethodSource('rightTrimCases')
    void rightTrimStripsTrailingWhitespace(String name, String input, String expected) {
        assertEquals(expected, StringUtils.rightTrim(input))
    }

    @Test
    void rightTrimOfNullIsNull() {
        assertNull(StringUtils.rightTrim(null))
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static char c(String s) {
        s.charAt(0)
    }

    private static Stream<Arguments> alphaNumAcceptedCases() {
        Stream.of(
                Arguments.of('empty string', ''),
                Arguments.of('lower case letters', 'abc'),
                Arguments.of('upper case letters', 'XYZ'),
                Arguments.of('digits', '0123456789'),
                Arguments.of('mixed alpha numeric', 'abc123XYZ'),
                Arguments.of('digit zero boundary', '0'),
                Arguments.of('digit nine boundary', '9'),
                Arguments.of('upper A boundary', 'A'),
                Arguments.of('upper Z boundary', 'Z'),
                Arguments.of('lower a boundary', 'a'),
                Arguments.of('lower z boundary', 'z')
        )
    }

    private static Stream<Arguments> alphaNumRejectedCases() {
        Stream.of(
                Arguments.of('space', 'a b'),
                Arguments.of('underscore', 'a_b'),
                Arguments.of('hyphen', 'a-b'),
                Arguments.of('colon', ':'),
                Arguments.of('at sign', '@'),
                Arguments.of('opening bracket', '['),
                Arguments.of('backtick', '`'),
                Arguments.of('opening brace', '{'),
                Arguments.of('slash', '/'),
                Arguments.of('non-ascii letter', '\u00e9')
        )
    }

    private static Stream<Arguments> wildcardMatchCases() {
        Stream.of(
                Arguments.of('literal match', 'abc', 'abc', true),
                Arguments.of('literal mismatch', 'abc', 'abd', false),
                Arguments.of('question mark matches one character', 'abc', 'a?c', true),
                Arguments.of('question mark mismatch', 'abc', 'a?d', false),
                Arguments.of('question mark at the start', 'abc', '?bc', true),
                Arguments.of('star at the end', 'abc', 'a*', true),
                Arguments.of('star at the start', 'abc', '*c', true),
                Arguments.of('star in the middle', 'abc', 'a*c', true),
                Arguments.of('star between characters', 'abc', '*b*', true),
                Arguments.of('case sensitive star', 'abc', 'A*', false),
                Arguments.of('empty source and pattern', '', '', true),
                Arguments.of('empty source and star', '', '*', true),
                Arguments.of('empty pattern with non-empty source', 'abc', '', false),
                Arguments.of('empty source and question mark', '', '?', false),
                Arguments.of('double star', 'abc', '**', true)
        )
    }

    private static Stream<Arguments> wildcardMatchNullArgumentCases() {
        Stream.of(
                Arguments.of('null source', null, '*'),
                Arguments.of('null wildcard', 'abc', null)
        )
    }

    private static Stream<Arguments> splitCases() {
        Stream.of(
                Arguments.of('simple split', 'a.b.c', '.', ['a', 'b', 'c']),
                Arguments.of('empty input', '', '.', ['']),
                Arguments.of('delimiter only', '.', '.', ['', '']),
                Arguments.of('delimiter absent', 'abc', '.', ['abc']),
                Arguments.of('leading delimiter', '.a', '.', ['', 'a']),
                Arguments.of('trailing delimiter', 'a.', '.', ['a', '']),
                Arguments.of('consecutive delimiters', 'a..b', '.', ['a', '', 'b'])
        )
    }

    private static Stream<Arguments> splitNullArgumentCases() {
        Stream.of(
                Arguments.of('null input', null, '.'),
                Arguments.of('null delimiter', 'a.b', null)
        )
    }

    private static Stream<Arguments> rightTrimCases() {
        Stream.of(
                Arguments.of('no trailing whitespace', 'abc', 'abc'),
                Arguments.of('trailing spaces', 'abc   ', 'abc'),
                Arguments.of('trailing tab and newlines', 'abc\t\n', 'abc'),
                Arguments.of('empty string', '', ''),
                Arguments.of('whitespace only', '   ', ''),
                Arguments.of('leading and internal whitespace preserved', '  a  b  ', '  a  b'),
                Arguments.of('non-breaking space preserved', 'a\u00a0', 'a\u00a0')
        )
    }
}
