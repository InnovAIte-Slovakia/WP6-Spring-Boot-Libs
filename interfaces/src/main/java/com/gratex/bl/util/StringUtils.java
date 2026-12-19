// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.List;

/**
 * Lightweight string helpers used on hot paths.
 *
 * <p>Unless stated otherwise, methods require non-null input.
 */
@UtilityClass
public class StringUtils {

    /**
     * Checks that a string consists only of ASCII letters and digits.
     *
     * @param text string to check
     * @return {@code true} when every character is in {@code [0-9A-Za-z]}
     */
    public static boolean containsOnlyAlphaNum(String text) {
        int length = text.length();
        for (int i = 0; i < length; i++) {
            char ch = text.charAt(i);
            if (ch < 0x30 || (ch >= 0x3a && ch <= 0x40) || (ch > 0x5a && ch <= 0x60) || ch > 0x7a) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks whether a string contains the given character.
     *
     * @param text   string to search
     * @param target character to look for
     * @return {@code true} if the character occurs at least once
     */
    static boolean containsChar(String text, char target) {
        int length = text.length();
        for (int i = 0; i < length; i++) {
            if (text.charAt(i) == target) {
                return true;
            }
        }

        return false;
    }

    /**
     * Replaces every occurrence of one character with another.
     *
     * @param text        source string
     * @param target      character to replace
     * @param replacement replacement character
     * @return the new string, or {@code text} when the character is absent
     */
    static String replaceCharByChar(String text, char target, char replacement) {
        if (!containsChar(text, target)) {
            return text;
        }

        int length = text.length();
        StringBuilder result = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            char ch = text.charAt(i);
            result.append(ch == target ? replacement : ch);
        }

        return result.toString();
    }

    /**
     * Removes every occurrence of the given character.
     *
     * @param text   source string
     * @param target character to remove
     * @return the new string, or {@code text} when the character is absent
     */
    static String removeChar(String text, char target) {
        if (!containsChar(text, target)) {
            return text;
        }

        int length = text.length();
        StringBuilder result = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            char ch = text.charAt(i);
            if (ch != target) {
                result.append(ch);
            }
        }

        return result.toString();
    }


    /**
     * Caching matcher for {@code *}/{@code ?} wildcard patterns.
     *
     * <p>{@code *} matches any sequence (including the empty sequence) and
     * {@code ?} matches exactly one character.
     */
    private static final class WildcardMatcher {

        /**
         * source characters of the text being matched
         */
        private final char[] source;
        /**
         * pattern characters containing {@code *} and {@code ?}
         */
        private final char[] pattern;
        /**
         * cache indexed by pattern position {@code patternIndex} and source position {@code sourceIndex}
         */
        private final boolean[][] memo;

        /**
         * @param sourceChars  characters of the text to match
         * @param patternChars characters of the wildcard pattern
         */
        WildcardMatcher(char[] sourceChars, char[] patternChars) {
            this.source = sourceChars;
            this.pattern = patternChars;
            this.memo = new boolean[sourceChars.length + 1][patternChars.length + 1];
        }

        /**
         * Tests whether the first {@code sourceIndex + 1} source characters match
         * the first {@code patternIndex + 1} pattern characters.
         *
         * @param sourceIndex  index of the last source character, or {@code -1} when empty
         * @param patternIndex index of the last pattern character, or {@code -1} when empty
         * @return {@code true} on a match
         */
        boolean matches(int sourceIndex, int patternIndex) {
            if (patternIndex < 0) {
                return sourceIndex < 0;
            }
            if (sourceIndex < 0) {
                return patternIsAllStars(patternIndex);
            }
            if (memo[patternIndex][sourceIndex]) {
                return true;
            }
            memo[patternIndex][sourceIndex] = computeMatch(sourceIndex, patternIndex);
            return memo[patternIndex][sourceIndex];
        }

        /**
         * Computes the match for the given positions; the caller caches the result.
         *
         * @param sourceIndex  source position
         * @param patternIndex pattern position
         * @return {@code true} when the prefixes match
         */
        private boolean computeMatch(int sourceIndex, int patternIndex) {
            if (pattern[patternIndex] == '*') {
                return matches(sourceIndex - 1, patternIndex) || matches(sourceIndex, patternIndex - 1);
            }
            if (pattern[patternIndex] == '?' || pattern[patternIndex] == source[sourceIndex]) {
                return matches(sourceIndex - 1, patternIndex - 1);
            }
            return false;
        }

        /**
         * @param patternIndex last pattern index to inspect
         * @return {@code true} when the first {@code patternIndex + 1} pattern characters are all {@code *}
         */
        private boolean patternIsAllStars(int patternIndex) {
            for (int i = 0; i <= patternIndex; i++) {
                if (pattern[i] != '*') {
                    return false;
                }
            }
            return true;
        }
    }

    /**
     * Matches a string against a wildcard pattern where {@code *} matches any
     * sequence (including the empty sequence) and {@code ?} matches exactly one
     * character.
     *
     * <p>Note: the memo table is sized from the input lengths, so some length
     * combinations (for example, a single {@code *} pattern against a longer
     * source) can throw {@link ArrayIndexOutOfBoundsException}.
     *
     * @param source   string to match
     * @param wildcard pattern that may contain {@code *} and {@code ?}
     * @return {@code true} when the whole string matches the pattern
     */
    public static boolean wildcardMatch(String source, String wildcard) {
        char[] sourceChars = source.toCharArray();
        char[] patternChars = wildcard.toCharArray();

        return new WildcardMatcher(sourceChars, patternChars).matches(sourceChars.length - 1, patternChars.length - 1);

    }

    /**
     * Splits a string and returns the parts as an array.
     *
     * @param string       string to split
     * @param delimiterStr non-empty delimiter; only its first character is used
     * @return the parts, possibly including empty strings
     */
    public static String[] splitArray(String string, String delimiterStr) {
        return split(string, delimiterStr).toArray(new String[0]);
    }

    /**
     * Splits a string on a single delimiter character.
     *
     * <p>Only the first character of {@code delimiterStr} is used. Consecutive,
     * leading, and trailing delimiters produce empty parts.
     *
     * @param string       string to split
     * @param delimiterStr non-empty delimiter string
     * @return the parts in order
     */
    public static List<String> split(String string, String delimiterStr) {
        char delimiter = delimiterStr.charAt(0);
        int length = string.length();
        List<String> result = new ArrayList<>();
        int start = 0;
        for (; ; ) {
            int nextDelimiter = string.indexOf(delimiter, start);
            if (nextDelimiter == -1) {
                result.add(string.substring(start));
                return result;
            } else {
                result.add(string.substring(start, nextDelimiter));
                start = nextDelimiter + 1;
                if (nextDelimiter == length) {
                    return result;
                }
            }

        }

    }

    /**
     * Removes trailing whitespace.
     *
     * @param src source string
     * @return the string without trailing whitespace characters
     */
    public static String rightTrim(String src) {
        return org.apache.commons.lang3.StringUtils.stripEnd(src, null);
    }
}
