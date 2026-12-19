// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence.dms;

/**
 * Base class for {@link StorageListener} implementations, holding a reference to the
 * {@link FileStorageService} that owns the stored files.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public class AbstractStorageListener implements StorageListener {

    /** file storage service that owns the files this listener observes */
    protected FileStorageService dms;

    /**
     * @param dms file storage service to reference
     */
    public AbstractStorageListener(FileStorageService dms) {
        this.dms = dms;
    }

    @Override
    public void afterPurge(FileInfo fi) {
    }
}
