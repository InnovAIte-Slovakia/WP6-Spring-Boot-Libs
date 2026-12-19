// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.persistence.dms;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Metadata of a file stored in the document management system.
 *
 * <p>Carries the file id, size, name, timestamps, hash, content type and transaction reference.
 * Instances are created by {@link FileStorageService} and serialised to JSON for REST responses.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
@EqualsAndHashCode
@NoArgsConstructor /* for jackson */
public class FileInfo {

    /** unique identifier of the file in the storage */
    @JsonProperty("dmsId")
    private String fileId;

    /** size of the file in bytes */
    @JsonProperty
    private long fileSize;

    /** name of the file displayed to the user */
    @JsonProperty
    private String fileName;

    /** timestamp when the file was stored */
    @JsonProperty
    private LocalDateTime created;

    /** user who stored the file */
    @JsonProperty
    private String createdBy;

    /** content hash used for integrity checks */
    @JsonProperty
    private String hash;

    /** whether the file has been committed to the storage */
    @JsonProperty
    private boolean commited;

    /** MIME content type of the file */
    @JsonProperty
    private String contentType;

    /** MIME content type of the thumbnail, if any */
    @JsonProperty
    private String thumbnailContentType;

    /** transaction that owns this file */
    @Getter @Setter
    private FileStorageServiceTransaction transaction;

    /** soft-delete marker, non-{@code null} when marked for deletion */
    @Getter @Setter
    private String delete;

    /**
     * Creates a file info with the given transaction, used for wrongly written files where the
     * file id is {@code null}.
     *
     * @param t transaction that owns this file
     */
    public FileInfo(FileStorageServiceTransaction t) {
        this.transaction = t;
    }

    /**
     * Creates a file info with all fields populated.
     *
     * @param t           transaction that owns this file
     * @param fileId      unique file identifier
     * @param fileSize    size in bytes
     * @param fileName    display name
     * @param created     creation timestamp
     * @param createdBy   user who stored the file
     * @param contentType MIME content type
     * @param delete      soft-delete marker
     * @param hash        content hash
     */
    public FileInfo(FileStorageServiceTransaction t, String fileId, long fileSize, String fileName,
                    LocalDateTime created, String createdBy, String contentType, String delete, String hash) {
        this.transaction = t;
        this.fileId = fileId;
        this.fileSize = fileSize;
        this.created = created;
        this.createdBy = createdBy;
        this.fileName = fileName;
        this.contentType = contentType;
        this.delete = delete;
        this.hash = hash;
    }

    /**
     * @return unique file identifier
     */
    public String fileId() {
        return fileId;
    }

    /**
     * @return file size in bytes
     */
    public long fileSize() {
        return fileSize;
    }

    /**
     * @return display name of the file
     */
    public String fileName() {
        return fileName;
    }

    /**
     * @return timestamp when the file was stored
     */
    public LocalDateTime created() {
        return created;
    }

    /**
     * @return user who stored the file
     */
    public String createdBy() {
        return createdBy;
    }

    /**
     * @return content hash of the file
     */
    public String hash() {
        return hash;
    }

    /**
     * Returns the committed flag as a string.
     *
     * @return string representation of the committed flag
     */
    public String commited() {
        return String.valueOf(commited);
    }

    /**
     * Returns the content type with carriage returns and newlines stripped.
     *
     * @return cleaned content type, or {@code null}
     */
    public String contentType() {
        if (contentType != null) {
            return contentType.replace("\n", "").replace("\r", "");
        }
        return null;
    }

    /**
     * @return MIME content type of the thumbnail
     */
    public String thumbnailContentType() {
        return thumbnailContentType;
    }

    /**
     * Reports whether the file is committed, delegating to the transaction.
     *
     * @return {@code true} when the file is committed or no transaction is set
     */
    @JsonGetter("committed")
    public boolean isCommitted() {
        return transaction == null || transaction.isCommitted(this);
    }

    /**
     * Sets the thumbnail content type if the value is non-null and non-empty.
     *
     * @param ct thumbnail content type to set
     * @return this file info, for chaining
     */
    public FileInfo setThumbnailContentType(String ct) {
        if (ct != null && !ct.isEmpty()) {
            thumbnailContentType = ct;
        }
        return this;
    }
}
