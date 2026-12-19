// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence.dms;

/**
 * Receives notifications about lifecycle events of stored files.
 *
 * <p>Implementations are attached to a {@link FileStorageService} to react to operations
 * such as purges.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface StorageListener {

    /**
     * Called after a file has been permanently purged from the storage.
     *
     * @param fi info of the purged file
     */
    void afterPurge(FileInfo fi);
}
