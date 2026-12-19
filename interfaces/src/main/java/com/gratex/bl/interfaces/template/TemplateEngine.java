// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.template;

import java.io.InputStream;
import java.io.OutputStream;

/**
 * Generates documents from templates by merging data into a template engine.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface TemplateEngine {

    /**
     * @return the source template format accepted by this engine
     */
    TemplateFormat fromFormat();

    /**
     * @return the target output format produced by this engine
     */
    OutputFormat toFormat();

    /**
     * Generates a document by merging the given data into the template, writing the result to the output stream.
     *
     * @param input  stream of the template
     * @param data   model data to merge into the template
     * @param output stream receiving the generated document
     */
    void generate(InputStream input, Object data, OutputStream output);
}
