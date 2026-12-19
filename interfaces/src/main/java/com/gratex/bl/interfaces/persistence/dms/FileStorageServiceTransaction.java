// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence.dms;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Transaction support for {@link FileStorageService}, managing commit state and cleanup
 * of temporary files.
 *
 * <p>Implemented by {@code FsDmsTransaction}, which also acts as a
 * {@link FileStorageListener} for write notifications.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface FileStorageServiceTransaction {

    /**
     * Commits a file by its id.
     *
     * @param fileId id of the file to commit
     * @return {@code true} when the commit succeeded
     */
    boolean commit(String fileId);

    /**
     * Removes uncommitted temporary files older than the given time.
     *
     * @param date      date partition to clean
     * @param olderThan remove files older than this time
     */
    void cleanUp(LocalDate date, LocalDateTime olderThan);

    /**
     * Checks whether the given file is committed.
     *
     * @param fi file info to check
     * @return {@code true} when the file is committed
     */
    boolean isCommitted(FileInfo fi);

    /**
     * @return date partition this storage is currently writing to
     */
    LocalDate getDate();

    /**
     * Sets the date partition for new writes.
     *
     * @param d date partition
     */
    void setDate(LocalDate d);
}
