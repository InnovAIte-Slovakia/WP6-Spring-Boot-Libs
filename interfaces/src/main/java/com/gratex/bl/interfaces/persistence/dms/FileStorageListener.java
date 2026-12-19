// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence.dms;

/**
 * Storage listener that receives write notifications.
 *
 * <p>Implemented by indexing components that need to process file content after a write
 * (e.g. {@code FsTextExtractor}, {@code DmsElasticIndex}).</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface FileStorageListener extends StorageListener {

    /**
     * Called before a file is written to the storage.
     *
     * @param uuidId     generated uuid of the file
     * @param fileName   name displayed to the user
     * @param contentType MIME content type of the file
     */
    void beforeWrite(String uuidId, String fileName, String contentType);

    /**
     * Called after a file has been written to the storage.
     *
     * @param fi info of the written file
     */
    void afterWrite(FileInfo fi);
}
