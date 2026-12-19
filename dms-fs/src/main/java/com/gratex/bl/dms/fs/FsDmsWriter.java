// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.dms.fs;

import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.persistence.dms.DmsThumbnail;
import com.gratex.bl.interfaces.persistence.dms.FileInfo;
import com.gratex.bl.interfaces.persistence.dms.FileStorageListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Orchestrates a single {@link FsDms#write} call. Kept out of {@link FsDms} so the storage class
 * does not carry the whole write workflow's branching complexity.
 */
@Slf4j
@RequiredArgsConstructor
final class FsDmsWriter {

    /** Document store the write is performed against. */
    private final FsDms dms;

    /**
     * Performs the complete write workflow: notify listeners, create the document directory, write the
     * content, compute the hash, resolve the content type, generate thumbnails and persist the metadata,
     * leaving the document marked as uncommitted. On failure the partially created directory is removed
     * and purge listeners are notified so they can release any associated resources.
     *
     * @param uuidId      optional existing document id to reuse ({@code year-month-day-uuid}); when
     *                    {@code null} a new id is generated from the current transaction time
     * @param fileName    original file name recorded in the metadata
     * @param contentType declared content type, may be {@code null} to rely on content probing
     * @param data        callback that writes the document bytes to the supplied stream
     * @return metadata of the newly written document
     */
    FileInfo write(String uuidId, String fileName, String contentType, Consumer<OutputStream> data) {
        List<FileStorageListener> listeners = dms.getStorageListener();
        notifyBeforeWrite(listeners, uuidId, fileName, contentType);

        Path p = null;
        FileInfo fi = null;
        try {
            TransactionContext tctx = dms.getTransactionContext().getObject();
            LocalDateTime dt = tctx.getTransactionTime();
            String uuid = UUID.randomUUID().toString().replace("-", "");

            if (uuidId != null) {
                String[] s = uuidId.split("-");
                dt = dt.withYear(Integer.parseInt(s[0]));
                dt = dt.withMonth(Integer.parseInt(s[1]));
                dt = dt.withDayOfMonth(Integer.parseInt(s[2]));
                uuid = s[3];
            }

            String createdBy = tctx.getCurrentUser();
            p = dms.createDir(String.valueOf(dt.getYear()), String.valueOf(dt.getMonthValue()), String.valueOf(dt.getDayOfMonth()), uuid);

            Path con = p.resolve("content.data");
            File df = con.toFile();
            writeContent(df, data);

            long size = df.length();
            String hash = HashUtils.compute(df);
            String ct = dms.handleContentType(contentType, dms.probeContentType(con, fileName), con, fileName);
            if (ct == null) {
                ct = "application/octet-stream";
            }

            fi = new FileInfo(
                    dms.getTransaction(),
                    "" + dt.getYear() + '-' + dt.getMonthValue() + '-' + dt.getDayOfMonth() + '-' + uuid,
                    size,
                    fileName,
                    dt,
                    createdBy,
                    ct,
                    "",
                    hash
            );

            writeTransactionState(p);
            applyThumbnails(fi, p, df);
            notifyAfterWrite(listeners, fi);
            dms.writeFileInfo(p, fi);

            return fi;
        } catch (Exception exc) {
            log.error(exc.getMessage(), exc);
            notifyAfterPurgeOnFailure(listeners, fi);
            deleteDirectory(p);
            throw exc;
        }
    }

    /**
     * Notifies all listeners that a write is about to start.
     *
     * @param listeners registered listeners
     * @param uuidId    document id being written, may be {@code null} for a new document
     * @param fileName  original file name
     * @param contentType declared content type
     */
    private void notifyBeforeWrite(List<FileStorageListener> listeners, String uuidId, String fileName, String contentType) {
        for (FileStorageListener sl : listeners) {
            sl.beforeWrite(uuidId, fileName, contentType);
        }
    }

    /**
     * Writes the document bytes produced by the callback into {@code content.data}.
     *
     * @param df   target content file
     * @param data callback that writes the document bytes to the supplied stream
     */
    private void writeContent(File df, Consumer<OutputStream> data) {
        try (OutputStream out = new FileOutputStream(df)) {
            data.accept(out);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Creates the {@code transaction.state} marker that keeps the document uncommitted until the
     * surrounding business transaction succeeds.
     *
     * @param p document directory; nothing is written when no transaction bridge is registered
     */
    private void writeTransactionState(Path p) {
        if (dms.getTransaction() == null) {
            return;
        }
        try (OutputStream os = new FileOutputStream(p.resolve("transaction.state").toFile())) {
            os.write("uncommited".getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Generates and stores a thumbnail using the first provider that produces one.
     *
     * @param fi metadata of the document being written, updated with the thumbnail content type
     * @param p  document directory
     * @param df written content file passed to the providers
     */
    private void applyThumbnails(FileInfo fi, Path p, File df) {
        if (dms.getThumbnail() <= 0 || dms.getDmsThumbnails() == null) {
            return;
        }
        for (DmsThumbnail thumbnailProvider : dms.getDmsThumbnails()) {
            InputStream thumbnailStream = thumbnailProvider.create(fi, dms.getThumbnail(), df);
            if (thumbnailStream == null) {
                continue;
            }
            File thumbnailFile = p.resolve("content.thumbnail").toFile();
            try (thumbnailStream; OutputStream thumbnailOut = new FileOutputStream(thumbnailFile)) {
                thumbnailStream.transferTo(thumbnailOut);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            fi.setThumbnailContentType(thumbnailProvider.contentType());
            break;
        }
    }

    /**
     * Notifies all listeners that the document has been written.
     *
     * @param listeners registered listeners
     * @param fi        metadata of the written document
     */
    private void notifyAfterWrite(List<FileStorageListener> listeners, FileInfo fi) {
        for (FileStorageListener sl : listeners) {
            sl.afterWrite(fi);
        }
    }

    /**
     * Fires the purge notification when a write failed after the metadata was created, so listeners can
     * release resources associated with the rolled back document.
     *
     * @param listeners registered listeners
     * @param fi        metadata of the failed document, may be {@code null} when the failure happened
     *                  before it was created
     */
    private void notifyAfterPurgeOnFailure(List<FileStorageListener> listeners, FileInfo fi) {
        if (fi == null) {
            return;
        }
        for (FileStorageListener sl : listeners) {
            try {
                sl.afterPurge(fi);
            } catch (Exception ex) {
                log.warn(ex.getMessage(), ex);
            }
        }
    }

    /**
     * Deletes a partially written document directory and all its files.
     *
     * @param p document directory to remove, may be {@code null} when nothing was created yet
     */
    private void deleteDirectory(Path p) {
        if (p == null) {
            return;
        }
        File f = p.toFile();
        File[] files = f.listFiles();
        if (files != null) {
            for (File i : files) {
                i.delete();
            }
        }
        f.delete();
    }
}
