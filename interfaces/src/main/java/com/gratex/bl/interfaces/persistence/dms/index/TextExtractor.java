// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence.dms.index;

import com.gratex.bl.interfaces.persistence.dms.FileInfo;

import java.io.Reader;
import java.nio.file.Path;

/**
 * Extracts full-text content from a stored file for indexing.
 *
 * <p>Implemented by {@code FsTextExtractor} which reads the file from the provided path.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface TextExtractor {

    /**
     * Reads textual content from the file for indexing.
     *
     * @param fi   info of the file to extract text from
     * @param path path where the file content is available on disk
     * @return reader over the extracted text
     */
    Reader toText(FileInfo fi, Path path);
}
