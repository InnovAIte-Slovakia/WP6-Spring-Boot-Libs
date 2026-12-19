// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence.dms;

/**
 * Storage listener that receives commit notifications.
 *
 * <p>Implemented by components that need to finalise file processing only after the
 * enclosing transaction has committed.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface FileTransactionListener extends StorageListener {

    /**
     * Called after the file's transaction has been committed.
     *
     * @param fi info of the committed file
     */
    void afterCommit(FileInfo fi);
}
