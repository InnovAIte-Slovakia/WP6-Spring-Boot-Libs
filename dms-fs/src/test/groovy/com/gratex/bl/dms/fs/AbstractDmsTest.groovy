package com.gratex.bl.dms.fs

import com.gratex.bl.interfaces.persistence.dms.FileInfo
import com.gratex.bl.interfaces.persistence.dms.FileStorageListener
import groovy.transform.CompileStatic
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDateTime
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link AbstractDms} content detection, exercised through the
 * concrete {@link FsDms}. The detection helpers do not touch the storage root.
 */
@CompileStatic
class AbstractDmsTest {

    static final String DOCX = 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
    static final String XLSX = 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    static final String OUTLOOK = 'application/vnd.ms-outlook'
    static final String MSWORD = 'application/msword'

    Path tmp
    Path msg
    Path docx
    Path xlsx
    Path jpg
    FsDms dms

    @BeforeEach
    void setUp(@TempDir Path dir) {
        tmp = dir
        dms = DmsMock.fsDms(tmp, LocalDateTime.now())
        msg = DmsTestFixtures.ole(tmp, 'sample.msg')
        docx = DmsTestFixtures.zipWithEntry(tmp, 'word.docx', 'word/document.xml')
        xlsx = DmsTestFixtures.zipWithEntry(tmp, 'book.xlsx', 'xl/workbook.xml')
        jpg = DmsTestFixtures.jpeg(tmp, 'hqdefault.jpg', 480, 360)
    }

    // =====================================================================
    // checkMsOffice
    // =====================================================================

    @Test
    void checkMsOfficeAcceptsAnOutlookMessage() {
        assertTrue(dms.checkMsOffice(msg))
    }

    @Test
    void checkMsOfficeRejectsANonOleFile() {
        assertFalse(dms.checkMsOffice(jpg))
    }

    @Test
    void checkMsOfficeRejectsAnEmptyFile() {
        assertFalse(dms.checkMsOffice(bytes('empty.bin', new byte[0])))
    }

    @Test
    void checkMsOfficeRejectsAFileShorterThanTheSignature() {
        assertFalse(dms.checkMsOffice(bytes('short.bin', [0xD0, 0xCF, 0x11] as byte[])))
    }

    @Test
    void checkMsOfficeAcceptsTheExactOleSignature() {
        Path file = bytes('ole.bin', [0xD0, 0xCF, 0x11, 0xE0, 0xA1, 0xB1, 0x1A, 0xE1] as byte[])

        assertTrue(dms.checkMsOffice(file))
    }

    @Test
    void checkMsOfficeReturnsFalseForAMissingFile() {
        assertFalse(dms.checkMsOffice(tmp.resolve('missing.bin')))
    }

    // =====================================================================
    // handleContentType
    // =====================================================================

    @Test
    void handleContentTypeDetectsWordFromAZipPackage() {
        assertEquals(DOCX, dms.handleContentType(null, 'application/zip', docx, 'x.docx'))
    }

    @Test
    void handleContentTypeDetectsExcelFromAZipPackage() {
        assertEquals(XLSX, dms.handleContentType(null, 'application/zip', xlsx, 'x.xlsx'))
    }

    @Test
    void handleContentTypeKeepsZipWhenNoOfficeEntryIsPresent() {
        Path zip = zip('plain.zip', 'readme.txt', 'hello'.getBytes('UTF-8'))

        assertEquals('application/zip', dms.handleContentType(null, 'application/zip', zip, 'x.zip'))
    }

    @Test
    void handleContentTypeDetectsOutlookFromAnOleMessage() {
        assertEquals(OUTLOOK, dms.handleContentType(null, 'application/octet-stream', msg, 'x.msg'))
    }

    @Test
    void handleContentTypeDetectsLegacyWordFromAnOleFile() {
        assertEquals(MSWORD, dms.handleContentType(null, 'application/octet-stream', msg, 'x.doc'))
    }

    @Test
    void handleContentTypePrefersTheProvidedContentType() {
        assertEquals('text/plain', dms.handleContentType('text/plain', 'image/jpeg', jpg, 'x.jpg'))
    }

    @Test
    void handleContentTypeFallsBackToTheProbedTypeForOctetStream() {
        assertEquals('image/jpeg', dms.handleContentType('application/octet-stream', 'image/jpeg', jpg, 'x.jpg'))
    }

    @Test
    void handleContentTypeReturnsNullWhenBothTypesAreNull() {
        assertNull(dms.handleContentType(null, null, jpg, 'x.jpg'))
    }

    /**
     * QUIRK: zip-based office detection wins over an explicitly provided content type; verified at
     * runtime; change only with a deliberate production behavior change.
     */
    @Test
    void handleContentTypePrefersZipOfficeDetectionOverTheProvidedType() {
        assertEquals(DOCX, dms.handleContentType('text/plain', 'application/zip', docx, 'x.docx'))
    }

    // =====================================================================
    // probeContentType
    // =====================================================================

    @Test
    void probeContentTypeFallsBackToOctetStreamWhenProbingFails() {
        assertEquals('application/octet-stream', dms.probeContentType(tmp.resolve('missing.bin'), 'missing.bin'))
    }

    @Test
    void probeContentTypeReturnsThePlatformTypeForAKnownExtension() {
        Path source = jpg

        assertEquals('image/jpeg', dms.probeContentType(source, 'pic.jpg'))
    }

    // =====================================================================
    // addFileStorageListener
    // =====================================================================

    @Test
    void addFileStorageListenerRegistersOnlyServiceTransactionsAsTransaction() {
        def plain = new NoopStorageListener()
        dms.addFileStorageListener(plain)

        assertNull(dms.transaction)

        def transaction = new FsDmsTransaction(dms, [])

        assertSame(transaction, dms.transaction)
    }

    // =====================================================================
    // fixtures
    // =====================================================================

    private Path bytes(String name, byte[] content) {
        Path path = tmp.resolve(name)
        Files.write(path, content)
        path
    }

    private Path zip(String name, String entryName, byte[] entryContent) {
        Path path = tmp.resolve(name)
        new ZipOutputStream(Files.newOutputStream(path)).withCloseable { ZipOutputStream out ->
            out.putNextEntry(new ZipEntry(entryName))
            out.write(entryContent)
            out.closeEntry()
        }
        path
    }

    static class NoopStorageListener implements FileStorageListener {
        @Override
        void beforeWrite(String uuidId, String fileName, String contentType) {}

        @Override
        void afterWrite(FileInfo fi) {}

        @Override
        void afterPurge(FileInfo fi) {}
    }
}
