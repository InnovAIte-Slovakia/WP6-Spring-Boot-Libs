// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.dms.fs;

import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.persistence.dms.DmsThumbnail;
import com.gratex.bl.interfaces.persistence.dms.FileInfo;
import com.gratex.bl.interfaces.persistence.dms.FileStorageListener;
import com.gratex.bl.interfaces.persistence.dms.FileStorageService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.util.Assert;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.function.Consumer;

/**
 * File-system backed implementation of {@link FileStorageService}.
 *
 * <p>Every document is stored in its own directory below the configured {@code dms.root} using the
 * layout {@code <root>/<year>/<month>/<day>/<uuid>/}. A document directory contains:</p>
 * <ul>
 *   <li>{@code content.data} &mdash; the raw document bytes,</li>
 *   <li>{@code content.thumbnail} &mdash; an optional PNG thumbnail,</li>
 *   <li>{@code fileInfo.properties} &mdash; the serialized {@link FileInfo} metadata,</li>
 *   <li>{@code transaction.state} &mdash; present while the document has not been committed yet.</li>
 * </ul>
 *
 * <p>Document ids are composite strings of the form {@code year-month-day-uuid}, where {@code uuid}
 * is the bare 32 character hexadecimal identifier. Path segments derived from a document id are
 * validated by {@link #toFile(String...)} before they are resolved, which prevents path traversal
 * outside the root.</p>
 */
@Getter
@Slf4j
@RequiredArgsConstructor
public class FsDms extends AbstractDms {

    /**
     * Resolved root directory of the document store.
     */
    private final Path root;
    /**
     * Thumbnail providers considered when a document is written; the first non-null result wins.
     */
    private final List<DmsThumbnail> dmsThumbnails;
    /**
     * Maximum thumbnail edge length in pixels; {@code 0} disables thumbnail generation.
     */
    private final int thumbnail;
    /**
     * Resolves the current execution-scoped {@link TransactionContext} on demand.
     */
    private final ObjectProvider<TransactionContext> transactionContext;

    /**
     * Stores a new document by delegating the write workflow to {@link FsDmsWriter}.
     *
     * @param uuidId      optional existing document id to overwrite ({@code year-month-day-uuid}); when
     *                    {@code null} a new id is generated from the current transaction time
     * @param fileName    original file name recorded in the metadata
     * @param contentType declared content type, may be {@code null} to rely on content probing
     * @param data        callback that writes the document bytes to the supplied stream
     * @return metadata of the newly written document
     */
    @Override
    public FileInfo write(String uuidId, String fileName, String contentType, Consumer<OutputStream> data) {
        return new FsDmsWriter(this).write(uuidId, fileName, contentType, data);
    }

    /**
     * Streams the stored thumbnail of a document to the supplied consumer.
     *
     * @param fileId document id in {@code year-month-day-uuid} form
     * @param data   consumer receiving the thumbnail stream; it is invoked with {@code null} when no
     *               thumbnail exists
     */
    @Override
    public void thumbnail(String fileId, Consumer<InputStream> data) {
        Path fp = toFile(fileId.split("-"));
        File f = fp.resolve("content.thumbnail").toFile();

        if (!f.isFile()) {
            data.accept(null);
            return;
        }

        try (InputStream is = new FileInputStream(f)) {
            data.accept(is);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Opens the stored thumbnail of a document.
     *
     * @param fileId document id in {@code year-month-day-uuid} form
     * @return an open stream over the thumbnail, or {@code null} when the document has no thumbnail (in
     *         which case the document state is validated and a deleted document raises
     *         {@link FsException})
     */
    @Override
    public InputStream thumbnail(String fileId) {
        Path fp = toFile(fileId.split("-"));
        File f = fp.resolve("content.thumbnail").toFile();
        if (!f.isFile()) {
            checkState(fileId);
            return null;
        }
        return openFile(f);
    }

    /**
     * Variant of {@link #read(String, Consumer)} that works on an already resolved document
     * directory, used internally by {@link #purge(String, Consumer)}.
     *
     * @param fileId document id used only for error reporting and state validation
     * @param dir    resolved directory of the document
     * @param data   consumer receiving the content stream
     * @throws RuntimeException when the document directory holds no {@code content.data} file
     */
    public void read(String fileId, Path dir, Consumer<InputStream> data) {
        File f = dir.resolve("content.data").toFile();
        if (!f.isFile()) {
            checkState(fileId);
            throw new RuntimeException(dir + " is not file");
        }
        try (InputStream is = new FileInputStream(f)) {
            data.accept(is);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Opens the raw content of a document.
     *
     * @param fileId document id in {@code year-month-day-uuid} form
     * @return an open stream over {@code content.data}, or {@code null} when the content is missing (in
     *         which case the document state is validated and a deleted document raises
     *         {@link FsException})
     */
    @Override
    public InputStream read(String fileId) {
        Path fp = toFile(fileId.split("-"));
        File f = fp.resolve("content.data").toFile();
        if (!f.isFile()) {
            checkState(fileId);
            return null;
        }
        return openFile(f);
    }

    /**
     * Opens a file as a stream, converting checked I/O failures into {@link UncheckedIOException}.
     *
     * @param f file to open
     * @return an open {@link InputStream} over the file
     */
    private static InputStream openFile(File f) {
        try {
            return new FileInputStream(f);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Verifies that a document has not been marked as deleted.
     *
     * @param fileId document id in {@code year-month-day-uuid} form
     * @throws FsException when the stored metadata carries a non-empty {@code delete} reason
     */
    public void checkState(String fileId) {
        Path fp = toFile(fileId.split("-"));

        File f = fp.resolve("fileInfo.properties").toFile();
        if (f.isFile()) {
            Properties prop = loadProperties(f);

            String del = prop.getProperty("delete");
            if (del != null && !del.isEmpty()) {
                throw new FsException(fileId + " was deleted: " + del);
            }
        }
    }

    /**
     * Opens the document content as a {@link FileSystem}, which allows the caller to treat archives
     * such as ZIP or JAR files as a hierarchy of paths.
     *
     * @param fileId document id in {@code year-month-day-uuid} form
     * @return a new file system view over {@code content.data}
     */
    @Override
    public FileSystem getFileSystem(String fileId) {
        Path fp = toFile(fileId.split("-"));
        Path p = fp.resolve("content.data");
        try {
            return FileSystems.newFileSystem(p, (ClassLoader) null);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Streams the raw content of a document to the supplied consumer.
     *
     * @param fileId document id in {@code year-month-day-uuid} form
     * @param data   consumer receiving the content stream
     */
    @Override
    public void read(String fileId, Consumer<InputStream> data) {
        read(fileId, toFile(fileId.split("-")), data);
    }

    /**
     * Marks a document as deleted and removes its content file.
     *
     * <p>The deletion reason is persisted in {@code fileInfo.properties}; the metadata itself is kept
     * so that later reads can report why the document disappeared. The remaining metadata directory,
     * including {@code fileInfo.properties}, is only physically removed from disk later by
     * {@link #purge(String, Consumer)}.</p>
     *
     * @param fileId document id in {@code year-month-day-uuid} form
     * @param reason non-blank justification for the deletion
     * @return {@code true} when the content file was removed, {@code false} when it did not exist
     * @throws IllegalArgumentException when {@code reason} is null, empty or blank
     */
    @Override
    public boolean delete(String fileId, String reason) {
        Assert.hasText(reason, "reason is empty");

        Path fp = toFile(fileId.split("-"));

        File f = fp.resolve("fileInfo.properties").toFile();
        if (!f.isFile()) {
            return false;
        }

        Properties prop = loadProperties(f);
        prop.setProperty("delete", reason);
        storeProperties(f, prop);

        File data = fp.resolve("content.data").toFile();
        return data.delete();
    }

    /**
     * Physically removes a document, its thumbnail and its metadata directory.
     *
     * <p>Registered {@link FileStorageListener}s are notified through {@code afterPurge} once the
     * directory has been deleted, receiving the document metadata (which may be {@code null} when it
     * was missing). When a content consumer is supplied, the document content is streamed to it before
     * the files are removed.</p>
     *
     * @param fileId document id in {@code year-month-day-uuid} form
     * @param data   optional consumer receiving the content before deletion, may be {@code null}
     * @return {@code true} when the document directory was removed
     */
    @Override
    public boolean purge(String fileId, Consumer<InputStream> data) {
        log.info("purge: {}", fileId);

        Path p = toFile(fileId.split("-"));

        List<FileStorageListener> listeners = getStorageListener();
        FileInfo fi = listeners.isEmpty() ? null : readFileInfo(p);

        if (data != null) {
            read(fileId, p, data);
        }

        File f = p.toFile();
        File[] files = f.listFiles();
        if (files != null) {
            for (File i : files) {
                i.delete();
            }
        }
        boolean res = f.delete();

        for (FileStorageListener sl : listeners) {
            sl.afterPurge(fi);
        }

        return res;
    }

    /**
     * Changes the stored file name of a document without touching its content.
     *
     * @param fileId document id in {@code year-month-day-uuid} form
     * @param name   new file name to persist in the metadata
     * @throws RuntimeException when the document metadata cannot be found
     */
    @Override
    public void rename(String fileId, String name) {
        Path p = toFile(fileId.split("-"));

        File f = p.resolve("fileInfo.properties").toFile();
        if (!f.isFile()) {
            throw new RuntimeException("file " + fileId + " not found");
        }

        Properties prop = loadProperties(f);
        prop.setProperty("fileName", name);
        storeProperties(f, prop);
    }

    /**
     * Reads the metadata of a document.
     *
     * @param fileId document id in {@code year-month-day-uuid} form
     * @return the parsed metadata, or {@code null} when the document does not exist
     */
    @Override
    public FileInfo readFileInfo(String fileId) {
        return readFileInfo(toFile(fileId.split("-")));
    }

    /**
     * Reads the metadata of a document from an already resolved document directory.
     *
     * @param fileId resolved directory of the document
     * @return the parsed metadata, or {@code null} when {@code fileInfo.properties} is missing
     */
    public FileInfo readFileInfo(Path fileId) {
        File f = fileId.resolve("fileInfo.properties").toFile();
        if (!f.isFile()) {
            return null;
        }

        Properties properties = loadProperties(f);
        long fileSize = Long.parseLong(properties.getProperty("fileSize"));

        FileInfo fileInfo = new FileInfo(
                getTransaction(),
                properties.getProperty("fileId"),
                fileSize,
                properties.getProperty("fileName"),
                LocalDateTime.parse(properties.getProperty("created")),
                properties.getProperty("createdBy"),
                properties.getProperty("contentType"),
                properties.getProperty("delete"),
                properties.getProperty("hash")
        );

        return fileInfo.setThumbnailContentType(properties.getProperty("thumbnailContentType"));
    }

    /**
     * Commits a document by removing its {@code transaction.state} marker.
     *
     * @param fi document to commit
     * @return {@code true} when the marker file was removed
     */
    @Override
    public boolean commit(FileInfo fi) {
        Path p = toFile(fi.fileId().split("-"));
        return p.resolve("transaction.state").toFile().delete();
    }

    /**
     * Checks whether a document has already been committed.
     *
     * @param fi document to check
     * @return {@code true} when no {@code transaction.state} marker is present
     */
    @Override
    public boolean isCommited(FileInfo fi) {
        Path p = toFile(fi.fileId().split("-"));
        return !p.resolve("transaction.state").toFile().exists();
    }

    /**
     * Resolves path segments below the store root while enforcing a strictly alphanumeric whitelist.
     *
     * <p>The whitelist rejects separators, dots and any other non letter/digit character, which makes
     * {@code ..} based path traversal impossible. All segments are validated before resolving so a
     * partially valid request never touches the file system.</p>
     *
     * @param pth path segments (for example {@code year}, {@code month}, {@code day}, {@code uuid})
     * @return the resolved path below {@link #root}
     * @throws RuntimeException when any segment contains a non-alphanumeric character
     */
    public Path toFile(String... pth) {
        // 2026-10-23-89bc503eb3f44ed6b6a0bccf208dc757
        for (String s : pth) {
            for (char c : s.toCharArray()) {
                if (!Character.isLetterOrDigit(c)) {
                    throw new RuntimeException("illegal character " + c + " in " + Arrays.asList(pth));
                }
            }
        }

        Path p = root;
        for (String i : pth) {
            p = p.resolve(i);
        }
        return p;
    }

    /**
     * Resolves path segments below the store root and creates any missing directories along the way.
     *
     * <p>Unlike {@link #toFile(String...)} this method does not validate the segments; it is only meant
     * for segments produced internally by {@link FsDmsWriter} from dates and generated UUIDs.</p>
     *
     * @param pth path segments to resolve and create
     * @return the resolved directory path
     */
    public Path createDir(String... pth) {
        Path p = root;
        for (String i : pth) {
            p = p.resolve(i);
            File f = p.toFile();
            if (!f.exists()) {
                f.mkdir();
            }
        }
        return p;
    }

    /**
     * Visits every document created on the given day, or every document in the store when no date is
     * supplied.
     *
     * @param dt    day to visit, or {@code null} to traverse the whole store
     * @param block consumer invoked with the metadata of each matching document
     * @throws IllegalArgumentException when {@code block} is {@code null}
     */
    @Override
    public void forEach(LocalDate dt, Consumer<? super FileInfo> block) {
        Assert.notNull(block, "Consumer is null");
        if (dt == null) {
            traverse(0, root, block);
        } else {
            Path p = root.resolve(String.valueOf(dt.getYear()))
                    .resolve(String.valueOf(dt.getMonthValue()))
                    .resolve(String.valueOf(dt.getDayOfMonth()));
            traverse(3, p, block);
        }
    }

    /**
     * Visits every document in the store.
     *
     * @param block consumer invoked with the metadata of each document
     * @throws IllegalArgumentException when {@code block} is {@code null}
     */
    @Override
    public void forEach(Consumer<? super FileInfo> block) {
        Assert.notNull(block, "Consumer is null");
        traverse(0, root, block);
    }

    /**
     * Recursively walks the date based directory hierarchy and reports every leaf document.
     *
     * <p>The directory depth is encoded as: 0 - root, 1 - year, 2 - month, 3 - day, 4 - document.</p>
     *
     * @param n     current depth in the hierarchy
     * @param act   directory being traversed
     * @param block consumer invoked with the metadata of each document found at depth 4
     */
    public void traverse(int n, Path act, Consumer<? super FileInfo> block) {
        if (n == 4) {
            FileInfo fi = readFileInfo(act);
            if (fi != null) {
                block.accept(fi);
            }
            return;
        }

        File[] entries = act.toFile().listFiles();
        if (entries == null) {
            return;
        }
        for (File i : entries) {
            if (isTraversableDir(i, n)) {
                traverse(n + 1, act.resolve(i.getName()), block);
            }
        }
    }

    /**
     * Decides whether a directory should be descended into during traversal.
     *
     * <p>At the date levels (depth 0-2) only purely numeric directories are accepted, so unrelated files
     * such as {@code lastCleanUp.properties} are ignored; at the document level (depth 3) every
     * sub-directory is a candidate document.</p>
     *
     * @param file candidate directory entry
     * @param n    depth of the entry's parent
     * @return {@code true} when the entry is a directory that belongs to the date hierarchy
     */
    private boolean isTraversableDir(File file, int n) {
        return file.isDirectory() && (n == 3 || file.getName().matches("[0-9]+"));
    }

    /**
     * Returns the date up to which the clean-up job has already processed the store.
     *
     * @return the persisted clean-up date, or {@code null} when the store has never been cleaned up
     */
    @Override
    public LocalDate getDate() {
        LocalDate dt = null;
        File f = root.resolve("lastCleanUp.properties").toFile();

        if (f.isFile()) {
            try {
                Properties prop = new Properties();
                try (InputStream in = new FileInputStream(f)) {
                    prop.load(in);
                }
                dt = LocalDate.parse(prop.getProperty("run"));
            } catch (Exception exc) {
                log.warn(exc.getMessage(), exc);
            }
        }
        return dt;
    }

    /**
     * Persists the clean-up watermark so the next run can resume where this one stopped.
     *
     * @param to last date that has been cleaned up
     */
    @Override
    public void setDate(LocalDate to) {
        File f = root.resolve("lastCleanUp.properties").toFile();

        Properties prop = new Properties();
        prop.setProperty("run", to.toString());
        storeProperties(f, prop);
    }
}
