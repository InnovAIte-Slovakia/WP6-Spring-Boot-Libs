// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.template;

import java.io.InputStream;
import java.io.OutputStream;

/**
 * Converts one template format to another (e.g. HTML to PDF, DOC to XLS).
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface TemplateConverter {

    /**
     * @return the source format accepted by this converter
     */
    OutputFormat fromFormat();

    /**
     * @return the target format produced by this converter
     */
    OutputFormat toFormat();

    /**
     * Converts the input stream to the target format, writing the result to the output stream.
     *
     * @param input  stream of the source document
     * @param output stream receiving the converted document
     */
    void convert(InputStream input, OutputStream output);
}
