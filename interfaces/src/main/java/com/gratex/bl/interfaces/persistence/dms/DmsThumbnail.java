// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence.dms;

import java.io.File;
import java.io.InputStream;

/**
 * Creates a thumbnail image for a stored file.
 *
 * <p>Implemented by {@code ImageThumbnail} which produces image thumbnails using
 * image-processing libraries.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface DmsThumbnail {

    /**
     * Generates a thumbnail of the given size for the given file.
     *
     * @param fi   info of the source file
     * @param size maximum dimension in pixels
     * @param data temporary file holding the source data
     * @return stream with the thumbnail image bytes
     */
    InputStream create(FileInfo fi, int size, File data);

    /**
     * @return mime content type of the generated thumbnails
     */
    String contentType();
}
