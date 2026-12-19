// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.template;

import java.io.InputStream;
import java.io.OutputStream;

/**
 * Processes template generation by selecting the appropriate engine and converter for the requested format pair.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface TemplateProcessor {

    /**
     * Generates a document from the template, merging the given data and converting to the target format.
     *
     * @param input       stream of the template
     * @param data        model data to merge into the template
     * @param output      stream receiving the generated document
     * @param fromFormat  source template format
     * @param toFormat    target output format
     */
    void generate(InputStream input, Object data, OutputStream output, TemplateFormat fromFormat, OutputFormat toFormat);
}
