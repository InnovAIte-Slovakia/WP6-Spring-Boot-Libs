// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.dms.fs;

import com.gratex.bl.interfaces.persistence.dms.AbstractStorageListener;
import com.gratex.bl.interfaces.persistence.dms.FileInfo;
import com.gratex.bl.interfaces.persistence.dms.FileStorageListener;
import com.gratex.bl.interfaces.persistence.dms.FileStorageService;
import com.gratex.bl.interfaces.persistence.dms.FileStorageServiceTransaction;
import com.gratex.bl.interfaces.persistence.dms.FileTransactionListener;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Transaction bridge between the document store and the surrounding business transaction.
 *
 * <p>The class registers itself as a {@link FileStorageListener} on the store at construction time.
 * It forwards commit and purge events to any {@link FileTransactionListener}s and periodically purges
 * documents that were written but never committed by {@link #cleanUp(LocalDate, LocalDateTime)}.</p>
 */
@Slf4j
public class FsDmsTransaction extends AbstractStorageListener
        implements FileStorageServiceTransaction, FileStorageListener {

    /**
     * Additional listeners notified after commit and purge events; may be absent.
     */
    private final List<FileTransactionListener> listeners;

    /**
     * Creates the transaction bridge and registers it on the given store.
     *
     * @param s         store this transaction manages
     * @param listeners additional listeners notified after commit and purge events, may be empty
     */
    public FsDmsTransaction(FileStorageService s, List<FileTransactionListener> listeners) {
        super(s);
        this.listeners = List.copyOf(listeners);
        s.addFileStorageListener(this);
    }

    /**
     * No-op: the transaction does not need to react before a document is written.
     *
     * @param uuidId      document id being written
     * @param fileName    original file name
     * @param contentType declared content type
     */
    @Override
    public void beforeWrite(String uuidId, String fileName, String contentType) {
    }

    /**
     * No-op: committing is driven explicitly by {@link #commit(String)} rather than right after a
     * write.
     *
     * @param fi metadata of the written document
     */
    @Override
    public void afterWrite(FileInfo fi) {
    }

    /**
     * Commits a document and notifies the registered transaction listeners.
     *
     * @param fileId document id in {@code year-month-day-uuid} form
     * @return {@code true} when the commit marker was removed, {@code false} when the document does not
     *         exist or was already committed (its marker is already absent)
     */
    @Override
    public boolean commit(String fileId) {
        log.info("commit: {}", fileId);

        FileInfo fi = dms.readFileInfo(fileId);
        if (fi == null) {
            return false;
        }

        boolean ret = dms.commit(fi);

        for (FileTransactionListener l : listeners) {
            l.afterCommit(fi);
        }

        return ret;
    }

    /**
     * Forwards a purge event to the registered transaction listeners.
     *
     * @param fi metadata of the purged document
     */
    @Override
    public void afterPurge(FileInfo fi) {
        for (FileTransactionListener l : listeners) {
            l.afterPurge(fi);
        }
    }

    /**
     * Checks whether a document has been committed.
     *
     * @param fi document to check
     * @return {@code true} when the document is committed
     */
    @Override
    public boolean isCommitted(FileInfo fi) {
        return dms.isCommited(fi);
    }

    /**
     * Purges documents created before the given instant that were never committed.
     *
     * <p>When {@code date} is supplied only that day's documents are inspected, otherwise the whole
     * store is scanned. The matching ids are collected first and purged afterward so the traversal is
     * not disturbed by the removals.</p>
     *
     * @param date      day to scan, or {@code null} for the whole store
     * @param olderThan documents created strictly before this instant are candidates for removal
     */
    @Override
    public void cleanUp(LocalDate date, LocalDateTime olderThan) {
        Set<String> toRemove = new HashSet<>();

        dms.forEach(date, (FileInfo fi) -> {
            if (fi.fileId() != null && fi.created().isBefore(olderThan) && !dms.isCommited(fi)) {
                toRemove.add(fi.fileId());
            }
        });

        for (String fi : toRemove) {
            dms.purge(fi, null);
        }
    }

    /**
     * Returns the last clean-up watermark persisted by the store.
     *
     * @return last processed date, or {@code null} when the store has never been cleaned up
     */
    @Override
    public LocalDate getDate() {
        return dms.getDate();
    }

    /**
     * Persists the clean-up watermark.
     *
     * @param d last processed date
     */
    @Override
    public void setDate(LocalDate d) {
        dms.setDate(d);
    }
}
