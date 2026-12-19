package com.gratex.bl.util;

// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5

import java.util.ArrayList;
import java.util.List;

/**
 * Lightweight, lexical-aware splitter of an SQL script into individual commands (batches).
 * <p>
 * It is NOT a full SQL parser, it only understands enough of the lexical structure to avoid
 * splitting at a separator which is not a real separator:
 * <ul>
 *   <li>line comments <code>-- ...</code></li>
 *   <li>block comments <code>/* ... *&#47;</code> (nested, as in SQL Server / PostgreSQL)</li>
 *   <li>string literals <code>'...'</code> (<code>''</code> is an escaped quote)</li>
 *   <li>quoted identifiers <code>"..."</code> and <code>[...]</code> (bracket identifier must not span lines)</li>
 *   <li>PostgreSQL dollar quoted strings <code>$tag$ ... $tag$</code></li>
 * </ul>
 * Separator semantics depend on its shape:
 * <ul>
 *   <li><b>word separator</b> (e.g. <code>GO</code>): batch separator in the sqlcmd / SSMS sense - must be alone on its
 *       line (leading / trailing whitespace and a trailing <code>-- comment</code> are allowed), case-insensitive.
 *       Word <code>GO</code> inside text, comments, strings or identifiers (<code>CATEGORY</code>, <code>-- do not GO</code>)
 *       is never a separator.</li>
 *   <li><b>symbol separator</b> (e.g. <code>;</code>): statement terminator - recognized anywhere outside of
 *       comments, strings and quoted identifiers.</li>
 * </ul>
 * Chunks that are blank or contain only comments are dropped. Separators are not part of the returned commands.
 */
public final class SqlScriptSplitter {

    private SqlScriptSplitter() {
    }

    public static List<String> split(String script, String separator) {
        List<String> result = new ArrayList<>();
        if (script == null || script.isEmpty()) {
            return result;
        }
        if (separator == null || separator.isEmpty()) {
            String single = script.trim();
            if (!single.isEmpty()) {
                result.add(single);
            }
            return result;
        }

        final boolean lineMode = isWord(separator);
        final int n = script.length();
        StringBuilder cur = new StringBuilder();
        boolean hasCode = false;    // current chunk contains something else than whitespace / comments
        boolean lineStart = true;   // only whitespace seen so far on the current line
        int i = 0;

        while (i < n) {
            char c = script.charAt(i);

            // separator
            if (lineMode) {
                if (lineStart) {
                    int next = separatorLineEnd(script, i, separator);
                    if (next >= 0) {
                        flush(result, cur, hasCode);
                        hasCode = false;
                        i = next;
                        lineStart = true;
                        continue;
                    }
                }
            } else if (script.startsWith(separator, i)) {
                flush(result, cur, hasCode);
                hasCode = false;
                i += separator.length();
                lineStart = false;
                continue;
            }

            int end = -1;
            boolean code = true;
            if (c == '-' && i + 1 < n && script.charAt(i + 1) == '-') {
                end = endOfLineComment(script, i);
                code = false;
            } else if (c == '/' && i + 1 < n && script.charAt(i + 1) == '*') {
                end = endOfBlockComment(script, i);
                code = false;
            } else if (c == '\'') {
                end = endOfQuoted(script, i, '\'');
            } else if (c == '"') {
                end = endOfQuoted(script, i, '"');
            } else if (c == '[') {
                end = endOfBracketIdentifier(script, i);
            } else if (c == '$' && (i == 0 || !isIdentChar(script.charAt(i - 1)))) {
                end = endOfDollarQuoted(script, i);
            }

            if (end > i) {
                cur.append(script, i, end);
                i = end;
                lineStart = false;
                if (code) {
                    hasCode = true;
                }
                continue;
            }

            cur.append(c);
            i++;
            if (c == '\n') {
                lineStart = true;
            } else if (c != ' ' && c != '\t' && c != '\r') {
                lineStart = false;
                hasCode = true;
            }
        }
        flush(result, cur, hasCode);
        return result;
    }

    private static void flush(List<String> result, StringBuilder cur, boolean hasCode) {
        if (hasCode) {
            String cmd = cur.toString().trim();
            if (!cmd.isEmpty()) {
                result.add(cmd);
            }
        }
        cur.setLength(0);
    }

    private static boolean isWord(String s) {
        for (int k = 0; k < s.length(); k++) {
            if (!isIdentChar(s.charAt(k))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isIdentChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == '$' || c == '#' || c == '@';
    }

    /**
     * If the line starting at {@code from} (after optional leading whitespace) contains only the separator word,
     * optionally followed by whitespace and/or a '-- comment', returns the index of the first char of the next line,
     * otherwise -1.
     */
    private static int separatorLineEnd(String s, int from, String sep) {
        final int n = s.length();
        if (!s.regionMatches(true, from, sep, 0, sep.length())) {
            return -1;
        }
        int j = from + sep.length();
        if (j < n && isIdentChar(s.charAt(j))) {
            return -1;
        }
        while (j < n) {
            char c = s.charAt(j);
            if (c == '\n') {
                return j + 1;
            }
            if (c == ' ' || c == '\t' || c == '\r') {
                j++;
            } else if (c == '-' && j + 1 < n && s.charAt(j + 1) == '-') {
                int eol = s.indexOf('\n', j);
                return eol < 0 ? n : eol + 1;
            } else {
                return -1;
            }
        }
        return n;
    }

    /** Index of the end-of-line (the '\n' itself is not consumed) or end of text. */
    private static int endOfLineComment(String s, int from) {
        int eol = s.indexOf('\n', from);
        return eol < 0 ? s.length() : eol;
    }

    /** Nested block comment, an unterminated comment runs to the end of text. */
    private static int endOfBlockComment(String s, int from) {
        final int n = s.length();
        int depth = 1;
        int j = from + 2;
        while (j < n) {
            if (s.startsWith("/*", j)) {
                depth++;
                j += 2;
            } else if (s.startsWith("*/", j)) {
                depth--;
                j += 2;
                if (depth == 0) {
                    return j;
                }
            } else {
                j++;
            }
        }
        return n;
    }

    /** String literal or "identifier", doubled quote is an escape. Unterminated runs to the end of text. */
    private static int endOfQuoted(String s, int from, char quote) {
        final int n = s.length();
        int j = from + 1;
        while (j < n) {
            if (s.charAt(j) == quote) {
                if (j + 1 < n && s.charAt(j + 1) == quote) {
                    j += 2;
                    continue;
                }
                return j + 1;
            }
            j++;
        }
        return n;
    }

    /** [identifier], ']]' is an escape. Not terminated on the same line => not an identifier (returns -1). */
    private static int endOfBracketIdentifier(String s, int from) {
        final int n = s.length();
        int j = from + 1;
        while (j < n) {
            char c = s.charAt(j);
            if (c == '\n') {
                return -1;
            }
            if (c == ']') {
                if (j + 1 < n && s.charAt(j + 1) == ']') {
                    j += 2;
                    continue;
                }
                return j + 1;
            }
            j++;
        }
        return -1;
    }

    /** PostgreSQL $tag$ ... $tag$ . Returns -1 if there is no valid opening tag or no closing tag. */
    private static int endOfDollarQuoted(String s, int from) {
        final int n = s.length();
        int j = from + 1;
        while (j < n && (Character.isLetterOrDigit(s.charAt(j)) || s.charAt(j) == '_')) {
            j++;
        }
        if (j >= n || s.charAt(j) != '$') {
            return -1;
        }
        String tag = s.substring(from, j + 1);
        // a tag must not start with a digit ($1$ is a parameter-like token)
        if (tag.length() > 2 && Character.isDigit(tag.charAt(1))) {
            return -1;
        }
        int close = s.indexOf(tag, j + 1);
        return close < 0 ? -1 : close + tag.length();
    }
}
