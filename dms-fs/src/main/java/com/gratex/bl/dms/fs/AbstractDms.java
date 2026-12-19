// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.dms.fs;

import com.gratex.bl.interfaces.persistence.dms.FileInfo;
import com.gratex.bl.interfaces.persistence.dms.FileStorageListener;
import com.gratex.bl.interfaces.persistence.dms.FileStorageService;
import com.gratex.bl.interfaces.persistence.dms.FileStorageServiceTransaction;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.zip.ZipFile;

/**
 * Base implementation of {@link FileStorageService} shared by the file-system document stores.
 *
 * <p>It provides the parts of the contract that do not depend on the physical storage layout:
 * listener registration and transaction discovery, the convenience {@code write} overloads, content
 * type probing heuristics (including Office and OpenXML detection) and the {@code .properties}
 * metadata serialization helpers. Concrete stores such as {@link FsDms} implement the remaining
 * methods and decide where the bytes actually live.</p>
 */
@Getter
@Slf4j
public abstract class AbstractDms implements FileStorageService {

    /** File extensions mapped to their legacy Microsoft Office content type. */
    private static final Map<String, String> MS_OFFICE_TYPES = Map.of(
            ".doc", "application/msword",
            ".xls", "application/vnd.ms-excel",
            ".ppt", "application/vnd.ms-powerpoint",
            ".msg", "application/vnd.ms-outlook");

    /** Transaction bridge registered as a storage listener, or {@code null} before one is added. */
    private FileStorageServiceTransaction transaction;
    /** Listeners notified around write and purge operations. */
    private final List<FileStorageListener> storageListener = new ArrayList<>();

    /**
     * Registers a storage listener.
     *
     * <p>When the listener also implements {@link FileStorageServiceTransaction} it additionally becomes
     * the transaction bridge returned by {@link #getTransaction()}.</p>
     *
     * @param l listener to register
     */
    @Override
    public void addFileStorageListener(FileStorageListener l) {
        storageListener.add(l);
        if (l instanceof FileStorageServiceTransaction) {
            transaction = (FileStorageServiceTransaction) l;
        }
    }

    /**
     * Writes a document with an undetermined content type.
     *
     * @param fileName original file name
     * @param stream   stream producing the document bytes; it is closed by this method
     * @return metadata of the written document
     */
    @Override
    public FileInfo write(String fileName, InputStream stream) {
        return write(fileName, null, stream);
    }

    /**
     * Writes a document from an input stream.
     *
     * @param fileName    original file name
     * @param contentType declared content type, may be {@code null}
     * @param stream      stream producing the document bytes; it is closed by this method
     * @return metadata of the written document
     */
    @Override
    public FileInfo write(String fileName, String contentType, InputStream stream) {
        return write(fileName, contentType, outputStream -> {
            try (InputStream s = stream) {
                s.transferTo(outputStream);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    /**
     * Writes a document with an undetermined content type.
     *
     * @param fileName original file name
     * @param data     callback that writes the document bytes to the supplied stream
     * @return metadata of the written document
     */
    @Override
    public FileInfo write(String fileName, Consumer<OutputStream> data) {
        return write(fileName, null, data);
    }

    /**
     * Writes a document whose bytes are produced by the supplied callback.
     *
     * @param fileName    original file name
     * @param contentType declared content type, may be {@code null}
     * @param data        callback that writes the document bytes to the supplied stream
     * @return metadata of the written document
     */
    @Override
    public FileInfo write(String fileName, String contentType, Consumer<OutputStream> data) {
        return write(null, fileName, contentType, data);
    }

    // https://en.wikipedia.org/wiki/List_of_file_signatures
    /**
     * Checks whether a file starts with the legacy Microsoft Office compound document signature
     * {@code D0 CF 11 E0 A1 B1 1A E1}.
     *
     * @param path file to inspect
     * @return {@code true} when the file carries the OLE2 compound document header
     */
    public boolean checkMsOffice(Path path) {
        // D0 CF 11 E0 A1 B1 1A E1
        byte[] data = new byte[8];
        try (FileInputStream is = new FileInputStream(path.toFile())) {
            int off = is.read(data);
            if (off == -1) {
                return false;
            }
            while (off < 8) {
                int r = is.read(data, off, 8 - off);
                if (r == -1) {
                    return false;
                }
                off += r;
            }

            String[] hex = "D0 CF 11 E0 A1 B1 1A E1".split(" ");
            for (int i = 0; i < hex.length; i++) {
                int j = Integer.parseInt(hex[i], 16);
                int k = Byte.toUnsignedInt(data[i]);
                if (j != k) {
                    return false;
                }
            }

            return true;
        } catch (Exception exc) {
            return false;
        }
    }

    /**
     * Chooses the content type to persist for a written document.
     *
     * <p>The resolution order is: ZIP based Office formats detected by inspecting the archive entries
     * (only when the probed type is {@code application/zip}), then legacy Office formats detected by
     * file name plus binary signature, and finally the caller supplied value unless it is missing or the
     * generic {@code application/octet-stream}.</p>
     *
     * @param original content type supplied by the caller, may be {@code null}
     * @param probed   content type obtained from platform probing
     * @param path     path of the written content file
     * @param filename original file name
     * @return the resolved content type: a detected Office type, the supplied {@code original}, or the
     *         {@code probed} value; {@code null} only when both {@code original} and {@code probed} are
     *         {@code null}
     */
    public String handleContentType(String original, String probed, Path path, String filename) {
        if ("application/zip".equals(probed)) {
            String zipType = probeZipContentType(path);
            if (zipType != null) {
                return zipType;
            }
        }

        String officeType = probeMsOfficeType(filename, path);
        if (officeType != null) {
            return officeType;
        }

        if (original == null || "application/octet-stream".equalsIgnoreCase(original.trim())) {
            return probed;
        }
        return original;
    }

    /**
     * Inspects a ZIP archive to recognize the supported OpenXML Office document types (Word and Excel).
     *
     * @param path archive to inspect
     * @return the OpenXML content type when recognized, otherwise {@code null}
     */
    @SuppressWarnings("PMD.EmptyCatchBlock")
    private String probeZipContentType(Path path) {
        try (ZipFile zf = new ZipFile(path.toFile())) {
            if (zf.getEntry("word/document.xml") != null) {
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            }
            if (zf.getEntry("xl/workbook.xml") != null) {
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            }
        } catch (Exception exc) {
            // zip probing is best effort; unreadable archives fall through
        }
        return null;
    }

    /**
     * Recognizes legacy Office documents by file extension and binary signature.
     *
     * @param filename original file name, may be {@code null}
     * @param path     path of the written content file
     * @return the legacy Office content type when recognized, otherwise {@code null}
     */
    private String probeMsOfficeType(String filename, Path path) {
        if (filename == null) {
            return null;
        }
        String fn = filename.toLowerCase();
        for (Map.Entry<String, String> office : MS_OFFICE_TYPES.entrySet()) {
            if (fn.endsWith(office.getKey()) && checkMsOffice(path)) {
                return office.getValue();
            }
        }
        return null;
    }

    /**
     * Probes the content type of a file using the platform file type detection.
     *
     * <p>The file is copied to a temporary file that preserves the original extension, because most
     * platform probers only look at the file name suffix.</p>
     *
     * @param path     file to probe
     * @param fileName original file name used to derive the suffix
     * @return the detected content type, or {@code application/octet-stream} when detection fails
     */
    public String probeContentType(Path path, String fileName) {
        try {
            int i = fileName.lastIndexOf('.');
            if (i > 0) {
                Path tmp = Files.createTempFile(fileName.substring(0, i).replace('/', '_'), fileName.substring(i));
                try {
                    Files.copy(path, tmp, StandardCopyOption.REPLACE_EXISTING);
                    return Files.probeContentType(tmp);
                } finally {
                    Files.delete(tmp);
                }
            }
            return Files.probeContentType(path);
        } catch (Exception ex) {
            log.warn("Content type could not be detected", ex);
            return "application/octet-stream";
        }
    }

    /**
     * Loads a UTF-8 {@code .properties} file.
     *
     * @param f properties file to read
     * @return the loaded properties
     */
    protected static Properties loadProperties(File f) {
        Properties prop = new Properties();
        try (InputStreamReader in = new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8)) {
            prop.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return prop;
    }

    /**
     * Stores a {@code .properties} file using UTF-8 encoding.
     *
     * @param f    target properties file
     * @param prop properties to persist
     */
    protected static void storeProperties(File f, Properties prop) {
        try (PrintWriter w = new PrintWriter(f, StandardCharsets.UTF_8)) {
            prop.store(w, "");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Serializes a {@link FileInfo} into the {@code fileInfo.properties} file of a document directory.
     *
     * @param fileId resolved document directory
     * @param fi     metadata to persist
     */
    public void writeFileInfo(Path fileId, FileInfo fi) {
        File f = fileId.resolve("fileInfo.properties").toFile();
        Properties prop = new Properties();
        prop.setProperty("fileId", fi.fileId());
        prop.setProperty("fileSize", String.valueOf(fi.fileSize()));
        prop.setProperty("fileName", fi.fileName());
        prop.setProperty("contentType", fi.contentType());
        prop.setProperty("thumbnailContentType", fi.thumbnailContentType() == null ? "" : fi.thumbnailContentType());
        prop.setProperty("created", fi.created().toString());
        prop.setProperty("createdBy", fi.createdBy() == null ? "" : fi.createdBy());
        prop.setProperty("delete", fi.getDelete() == null ? "" : fi.getDelete());
        prop.setProperty("hash", fi.hash() == null ? "" : fi.hash());

        storeProperties(f, prop);
    }
}
