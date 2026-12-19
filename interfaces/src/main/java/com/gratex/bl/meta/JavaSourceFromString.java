// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta;

import javax.tools.SimpleJavaFileObject;
import java.net.URI;

/**
 * In-memory Java source file handed to the Java compiler.
 *
 * <p>The class name is turned into a {@code string:///} URI with a {@code .java} extension, so the
 * compiler can treat the supplied text as a regular source file that does not exist on disk.
 */
public class JavaSourceFromString extends SimpleJavaFileObject {

    /** The Java source code supplied to the compiler. */
    private final String code;

    /**
     * Creates a source object for the given class name and source text.
     *
     * @param name binary or qualified class name
     * @param code Java source code
     */
    public JavaSourceFromString(String name, String code) {
        super(URI.create("string:///" + name.replace('.', '/') + Kind.SOURCE.extension), Kind.SOURCE);
        this.code = code;
    }

    /**
     * Returns the source text.
     *
     * @param ignoreEncodingErrors ignored; the text is already in memory
     * @return the Java source code
     */
    @Override
    public CharSequence getCharContent(boolean ignoreEncodingErrors) {
        return code;
    }

}
