// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import lombok.experimental.UtilityClass;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

// copied from shared/spring-boot-libs/core/src/main/java/com/gratex/bl/config/el/ElValueFn.java
/**
 * Decodes configuration values containing inline tokens: a value wrapped as {@code {b64}...{b64}}
 * is Base64-decoded, and one wrapped as {@code {file}...{file}} is replaced with the file's UTF-8
 * content.
 *
 * <p>Values without a token are returned unchanged, and only the first token type found in a value
 * is expanded. This is the standalone twin of {@code core}'s {@code ElValueFn}, kept in
 * {@code interfaces} so non-Spring code can decode values without depending on {@code core}.</p>
 */
@UtilityClass
public class ValueInterpolator {

    private static final HashMap<String, Function<String, String>> FUNCS = new HashMap<>();

    static {
        FUNCS.put("{b64}", in -> new String(
                Base64.getDecoder().decode(in.replace("\n", "").replace("\r", "")),
                StandardCharsets.UTF_8
        ));

        FUNCS.put("{file}", nm -> readFile(nm));
    }

    /** Decodes the first token type found in {@code prop}; returns it unchanged when it has none. */
    public static String decode(String prop) {
        if (prop == null) return null;

        for (Map.Entry<String, Function<String, String>> e : FUNCS.entrySet()) {
            if (prop.contains(e.getKey())) {
                return tokenize(prop, e.getKey(), e.getValue());
            }
        }

        return prop;
    }

    /** Reads the UTF-8 text of the file at {@code nm} (the {@code {file}} token). */
    private static String readFile(String nm) {
        try (FileInputStream in = new FileInputStream(nm);
             InputStreamReader isr = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            int r;
            char[] buff = new char[1024];
            StringBuilder sb = new StringBuilder();

            while ((r = isr.read(buff)) != -1) {
                sb.append(buff, 0, r);
            }

            return sb.toString();
        } catch (IOException e) {
            throw new RuntimeException("unable to read " + nm, e);
        }
    }

    /** Replaces each {@code t...t} segment with the result of {@code tr} applied to its content. */
    private static String tokenize(String in, String t, Function<String, String> tr) {
        int i = in.indexOf(t);
        int j = in.indexOf(t, i + 1);

        if (i == -1 || j == -1) {
            throw new RuntimeException("wrong format " + in + " / " + t);
        }

        int l = 0;
        StringBuilder sb = new StringBuilder();
        while (i >= 0 && j >= 0) {
            sb.append(in, l, i);
            sb.append(tr.apply(in.substring(i + t.length(), j)));

            l = j + t.length();

            i = in.indexOf(t, j + 1);
            j = i == -1 ? -1 : in.indexOf(t, i + 1);

            if (i == 1) {
                throw new RuntimeException("wrong format " + in + " / " + t);
            }
        }

        sb.append(in.substring(l));

        return sb.toString();
    }
}
