// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence.dms;

import com.gratex.bl.utils.Traversable;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.FileSystem;
import java.time.LocalDate;
import java.util.function.Consumer;

/**
 * Provides basic features for storing and retrieving large files.
 *
 * <p>Can be implemented in many ways; the project ships an OS file system implementation
 * ({@code AbstractDms}). The storage is date-partitioned and notifies registered
 * {@link FileStorageListener} and {@link FileTransactionListener} instances.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface FileStorageService extends Traversable<FileInfo> {

    /** Writes new file into file storage and returns generated file id
     * @param fileName fileName displayed to user
     * @param stream file content
     * @return fileId generated */
    FileInfo write(String fileName, InputStream stream);

    /** Writes new file into file storage and returns generated file id
     * @param fileName fileName displayed to user
     * @param stream file content
     * @param contentType file content type
     * @return fileId generated */
    FileInfo write(String fileName, String contentType, InputStream stream);

    /** Writes new file into file storage and returns generated file id
     * @param fileName fileName displayed to user
     * @param data file content stream
     * @return fileId generated */
    FileInfo write(String fileName, Consumer<OutputStream> data);

    /** Writes new file into file storage and returns generated file id
     * @param fileName fileName displayed to user
     * @param contentType file content type
     * @param data file content stream
     * @return fileId generated */
    FileInfo write(String fileName, String contentType, Consumer<OutputStream> data);

    /**
     * Writes a file with an explicit uuid.
     *
     * @param uuid        explicit file uuid
     * @param fileName    fileName displayed to user
     * @param contentType file content type
     * @param data        file content
     * @return fileId generated
     */
    FileInfo write(String uuid, String fileName, String contentType, Consumer<OutputStream> data);

    /** reads file content
     * @param fileId identity of file in storage
     * @param data consumer receiving the file content stream */
    void read(String fileId, Consumer<InputStream> data);

    /** reads file content
     * @param fileId identity of file in storage
     * @return input stream with file content */
    InputStream read(String fileId);

    /** read thumbnail
     * @param fileId identity of file in storage
     * @param data consumer receiving the thumbnail stream
     */
    void thumbnail(String fileId, Consumer<InputStream> data);

    /** read thumbnail
     * @param fileId identity of file in storage
     * @return input stream with thumbnail content */
    InputStream thumbnail(String fileId);

    /** reads basic info about file
     * @param fileId identity of file in storage
     * @return file basic info */
    FileInfo readFileInfo(String fileId);

    /** gdpr delete
     * @param fileId identity of file in storage
     * @param reason reason for deletion
     * @return {@code true} when the file was deleted
     */
    boolean delete(String fileId, String reason);

    /** removes file from storage permanently
     * @param fileId identity of file in storage
     * @param data consumer receiving the file content, can be null
     * @return {@code true} when the file was purged
     */
    boolean purge(String fileId, Consumer<InputStream> data);

    /** iterate over files created at date
     * @param date date partition to iterate
     * @param block action to perform for each file info
     */
    void forEach(LocalDate date, Consumer<? super FileInfo> block);

    /** reads basic info about file
     * @param fileId identity of file in storage
     * @return file basic info */
    FileSystem getFileSystem(String fileId);

    /**
     * Renames a file.
     *
     * @param fileId file id
     * @param name   new file name
     */
    void rename(String fileId, String name);

    /**
     * Registers a listener for storage events.
     *
     * @param l listener to add
     */
    void addFileStorageListener(FileStorageListener l);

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

    /**
     * Commits a file, making it permanently available.
     *
     * @param fi file info to commit
     * @return {@code true} when the commit succeeded
     */
    boolean commit(FileInfo fi);

    /**
     * Checks whether a file is committed.
     *
     * @param fi file info to check
     * @return {@code true} when the file is committed
     */
    boolean isCommited(FileInfo fi);
}
