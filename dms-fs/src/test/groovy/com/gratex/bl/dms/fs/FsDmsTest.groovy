package com.gratex.bl.dms.fs

import com.gratex.bl.dms.fs.thumbnail.ImageThumbnail
import com.gratex.bl.interfaces.persistence.dms.DmsThumbnail
import com.gratex.bl.interfaces.persistence.dms.FileInfo
import com.gratex.bl.interfaces.persistence.dms.FileStorageListener
import groovy.transform.CompileStatic
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

import javax.imageio.ImageIO
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.function.Consumer

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for the storage operations of {@link FsDms}.
 *
 * Each test uses its own temporary root. Transactions are not registered by default, so writes
 * are immediately committed unless a test installs an {@link FsDmsTransaction}.
 */
@CompileStatic
class FsDmsTest {

    static final LocalDateTime CREATED = LocalDateTime.of(2020, 3, 4, 10, 52)

    Path root

    @BeforeEach
    void setUp(@TempDir Path dir) {
        root = dir
    }

    // =====================================================================
    // write
    // =====================================================================

    @Test
    void writeStoresContentUnderTheTransactionDateAndReturnsMetadata() {
        FsDms dms = dms()

        FileInfo fi = writeText(dms, 'note.txt', 'hello')

        String[] parts = fi.fileId().split('-')
        assertEquals(4, parts.length)
        assertEquals('2020', parts[0])
        assertEquals('3', parts[1])
        assertEquals('4', parts[2])
        assertTrue(parts[3] ==~ /[0-9a-f]{32}/)

        assertEquals(CREATED, fi.created())
        assertEquals('u1', fi.createdBy())
        assertEquals('note.txt', fi.fileName())
        assertEquals(5L, fi.fileSize())
        assertNotNull(fi.contentType())

        Path content = dirOf(dms, fi.fileId()).resolve('content.data')
        assertTrue(content.toFile().isFile())
        assertEquals('hello', content.toFile().getText('UTF-8'))
        assertEquals(HashUtils.compute(content.toFile()), fi.hash())
    }

    @Test
    void writeWithAFileIdReusesItsDateAndUuid() {
        FsDms dms = dms()
        String fileId = '2021-7-8-0123456789abcdef0123456789abcdef'

        FileInfo fi = dms.write(fileId, 'a.txt', null, { OutputStream os -> os.write('hi'.getBytes('UTF-8')) } as Consumer<OutputStream>)

        assertEquals(fileId, fi.fileId())
        assertEquals(LocalDateTime.of(2021, 7, 8, 10, 52), fi.created())
        assertEquals(root.resolve('2021').resolve('7').resolve('8').resolve('0123456789abcdef0123456789abcdef'), dirOf(dms, fileId))
        assertEquals('hi', dirOf(dms, fileId).resolve('content.data').toFile().getText('UTF-8'))
    }

    /**
     * QUIRK: write(uuidId) does not validate the uuid segment, so ".." escapes the per-file
     * directory and the content lands next to the day directory; verified at runtime; change only
     * with a deliberate production behavior change.
     */
    @Test
    void writeWithADotDotUuidEscapesThePerFileDirectory() {
        FsDms dms = dms()

        FileInfo fi = dms.write('2020-1-1-..', 'a.txt', null, { OutputStream os -> os.write('x'.getBytes('UTF-8')) } as Consumer<OutputStream>)

        assertEquals('2020-1-1-..', fi.fileId())
        assertTrue(root.resolve('2020').resolve('1').resolve('content.data').toFile().isFile())
    }

    @Test
    void writeCreatesAnUncommittedStateOnlyForATransactionService() {
        FsDms transactional = dms()
        new FsDmsTransaction(transactional, [])
        FileInfo withTransaction = writeText(transactional, 'a.txt', 'hi')
        assertTrue(dirOf(transactional, withTransaction.fileId()).resolve('transaction.state').toFile().isFile())

        FsDms plain = dms()
        FileInfo withoutTransaction = writeText(plain, 'b.txt', 'hi')
        assertFalse(dirOf(plain, withoutTransaction.fileId()).resolve('transaction.state').toFile().exists())
    }

    @Test
    void writeInvokesListenersBeforeAndAfterWriting() {
        FsDms dms = dms()
        def recorder = new RecordingStorageListener()
        dms.addFileStorageListener(recorder)

        writeText(dms, 'a.txt', 'hi')

        assertEquals(['beforeWrite', 'afterWrite'], recorder.events)
    }

    @Test
    void writeRollsBackTheFileWhenContentProductionFails() {
        FsDms dms = dms()
        IllegalStateException boom = new IllegalStateException('boom')

        Throwable thrown = assertThrows(IllegalStateException) {
            dms.write('a.txt', { OutputStream os -> throw boom } as Consumer<OutputStream>)
        }

        assertSame(boom, thrown)
        assertEquals([], contentDataFiles())
    }

    @Test
    void writeCallsAfterPurgeWhenFailureHappensAfterFileInfoIsCreated() {
        FsDms dms = DmsMock.fsDms(root, CREATED, [new ThrowingThumbnail()] as List<DmsThumbnail>, 32)
        def recorder = new RecordingStorageListener()
        dms.addFileStorageListener(recorder)

        assertThrows(IllegalStateException) {
            dms.write('a.png', new ByteArrayInputStream([1, 2, 3] as byte[]))
        }

        assertEquals(['beforeWrite', 'afterPurge'], recorder.events)
        assertEquals([], contentDataFiles())
    }

    @Test
    void writeStoresAThumbnailWhenThumbnailsAreEnabled() {
        FsDms dms = DmsMock.fsDms(root, CREATED, [new ImageThumbnail()] as List<DmsThumbnail>, 64)
        Path jpg = DmsTestFixtures.jpeg(root, 'hqdefault.jpg', 480, 360)

        FileInfo fi = dms.write('pic.jpg', Files.newInputStream(jpg))

        assertTrue(dirOf(dms, fi.fileId()).resolve('content.thumbnail').toFile().isFile())
        assertEquals('image/png', fi.thumbnailContentType())
        assertEquals('image/png', dms.readFileInfo(fi.fileId()).thumbnailContentType())
    }

    // =====================================================================
    // read / thumbnail
    // =====================================================================

    @Test
    void readReturnsTheStoredContentThroughBothOverloads() {
        FsDms dms = dms()
        FileInfo fi = writeText(dms, 'a.txt', 'hello')

        String viaStream = dms.read(fi.fileId()).withCloseable { it.getText('UTF-8') }
        String viaConsumer = null
        dms.read(fi.fileId()) { InputStream stream -> viaConsumer = stream.getText('UTF-8') }

        assertEquals('hello', viaStream)
        assertEquals('hello', viaConsumer)
    }

    @Test
    void readReturnsNullWhenContentIsMissingButTheFileIsNotDeleted() {
        FsDms dms = dms()
        FileInfo fi = writeText(dms, 'a.txt', 'hello')
        Files.delete(dirOf(dms, fi.fileId()).resolve('content.data'))

        assertNull(dms.read(fi.fileId()))
    }

    /**
     * QUIRK: the Consumer overload throws where the returning overload returns null for the same
     * missing content; verified at runtime; change only with a deliberate production change.
     */
    @Test
    void readConsumerThrowsWhenContentIsMissing() {
        FsDms dms = dms()
        FileInfo fi = writeText(dms, 'a.txt', 'hello')
        Files.delete(dirOf(dms, fi.fileId()).resolve('content.data'))

        RuntimeException thrown = assertThrows(RuntimeException) {
            dms.read(fi.fileId()) { InputStream stream -> }
        }

        assertTrue(thrown.message.contains('is not file'))
    }

    @Test
    void readThrowsFsExceptionForDeletedFile() {
        FsDms dms = dms()
        FileInfo fi = writeText(dms, 'a.txt', 'hello')
        dms.delete(fi.fileId(), 'gdpr')

        FsException thrown = assertThrows(FsException) {
            dms.read(fi.fileId())
        }

        assertTrue(thrown.message.contains('was deleted: gdpr'))
    }

    @Test
    void thumbnailIsNullWhenNoThumbnailWasStored() {
        FsDms dms = dms()
        FileInfo fi = writeText(dms, 'a.txt', 'hello')

        assertNull(dms.thumbnail(fi.fileId()))

        boolean nullPassed = false
        dms.thumbnail(fi.fileId()) { InputStream stream -> nullPassed = (stream == null) }

        assertTrue(nullPassed)
    }

    @Test
    void thumbnailReturnsTheStoredThumbnailThroughBothOverloads() {
        FsDms dms = DmsMock.fsDms(root, CREATED, [new ImageThumbnail()] as List<DmsThumbnail>, 64)
        Path jpg = DmsTestFixtures.jpeg(root, 'hqdefault.jpg', 480, 360)
        FileInfo fi = dms.write('pic.jpg', Files.newInputStream(jpg))

        def viaStream = dms.thumbnail(fi.fileId()).withCloseable { ImageIO.read(it) }

        byte[] viaConsumer = null
        dms.thumbnail(fi.fileId()) { InputStream stream -> viaConsumer = stream.readAllBytes() }
        def viaConsumerImage = ImageIO.read(new ByteArrayInputStream(viaConsumer))

        assertEquals(64, Math.max(viaStream.width, viaStream.height))
        assertEquals(64, Math.max(viaConsumerImage.width, viaConsumerImage.height))
    }

    // =====================================================================
    // readFileInfo
    // =====================================================================

    @Test
    void readFileInfoReturnsTheMetadataPersistedByWrite() {
        FsDms dms = dms()
        FileInfo written = writeText(dms, 'note.txt', 'hello')

        FileInfo read = dms.readFileInfo(written.fileId())

        assertNotNull(read)
        assertEquals(written.fileId(), read.fileId())
        assertEquals(written.fileSize(), read.fileSize())
        assertEquals(written.fileName(), read.fileName())
        assertEquals(written.created(), read.created())
        assertEquals(written.createdBy(), read.createdBy())
        assertEquals(written.contentType(), read.contentType())
        assertEquals(written.hash(), read.hash())
        assertEquals('', read.delete)
        assertNull(read.thumbnailContentType())
    }

    /**
     * QUIRK: readFileInfo throws on a properties file that lacks required keys instead of
     * returning null; verified at runtime; change only with a deliberate production change.
     */
    @Test
    void readFileInfoThrowsForPartialProperties() {
        String fileId = '2020-1-1-0123456789abcdef0123456789abcdef'
        Path dir = root.resolve('2020').resolve('1').resolve('1').resolve('0123456789abcdef0123456789abcdef')
        Files.createDirectories(dir)
        Files.write(dir.resolve('fileInfo.properties'), 'fileId=only\n'.getBytes('UTF-8'))

        assertThrows(RuntimeException) { dms().readFileInfo(fileId) }
    }

    // =====================================================================
    // delete
    // =====================================================================

    @Test
    void deleteRequiresANonBlankReason() {
        FsDms dms = dms()
        FileInfo fi = writeText(dms, 'a.txt', 'hello')

        assertThrows(IllegalArgumentException) { dms.delete(fi.fileId(), null) }
        assertThrows(IllegalArgumentException) { dms.delete(fi.fileId(), '   ') }
    }

    @Test
    void deleteMarksTheFileAndRemovesItsContent() {
        FsDms dms = dms()
        FileInfo fi = writeText(dms, 'a.txt', 'hello')

        assertTrue(dms.delete(fi.fileId(), 'gdpr'))

        assertEquals('gdpr', dms.readFileInfo(fi.fileId()).delete)
        assertFalse(dirOf(dms, fi.fileId()).resolve('content.data').toFile().exists())
        assertThrows(FsException) { dms.read(fi.fileId()) }
    }

    @Test
    void deleteReturnsFalseWhenTheFileInfoIsMissing() {
        assertFalse(dms().delete('2020-1-1-0123456789abcdef0123456789abcdef', 'gdpr'))
    }

    /**
     * QUIRK: a repeated delete reports false because the result is the deletion of the already
     * missing content file; verified at runtime; change only with a deliberate production change.
     */
    @Test
    void deleteReturnsFalseOnASecondCall() {
        FsDms dms = dms()
        FileInfo fi = writeText(dms, 'a.txt', 'hello')

        assertTrue(dms.delete(fi.fileId(), 'gdpr'))
        assertFalse(dms.delete(fi.fileId(), 'gdpr'))
    }

    // =====================================================================
    // rename
    // =====================================================================

    @Test
    void renameChangesOnlyTheFileName() {
        FsDms dms = dms()
        FileInfo fi = writeText(dms, 'a.txt', 'hello')
        long size = fi.fileSize()
        String hash = fi.hash()

        dms.rename(fi.fileId(), 'b.txt')

        FileInfo renamed = dms.readFileInfo(fi.fileId())
        assertEquals('b.txt', renamed.fileName())
        assertEquals(size, renamed.fileSize())
        assertEquals(hash, renamed.hash())
    }

    @Test
    void renameThrowsWhenTheFileInfoIsMissing() {
        def thrown = assertThrows(RuntimeException) {
            dms().rename('2020-1-1-0123456789abcdef0123456789abcdef', 'b.txt')
        }
        assertTrue(thrown.message.contains("not found"))
    }

    // =====================================================================
    // purge
    // =====================================================================

    @Test
    void purgeRemovesTheWholeFileAndReturnsTrue() {
        FsDms dms = dms()
        FileInfo fi = writeText(dms, 'a.txt', 'hello')

        assertTrue(dms.purge(fi.fileId(), null))

        assertNull(dms.readFileInfo(fi.fileId()))
        assertFalse(dirOf(dms, fi.fileId()).toFile().exists())
    }

    @Test
    void purgeStreamsTheContentBeforeRemovingIt() {
        FsDms dms = dms()
        FileInfo fi = writeText(dms, 'a.txt', 'payload')
        String captured = null

        assertTrue(dms.purge(fi.fileId(), { InputStream stream -> captured = stream.getText('UTF-8') } as Consumer<InputStream>))

        assertEquals('payload', captured)
        assertNull(dms.readFileInfo(fi.fileId()))
    }

    @Test
    void purgeOfAnUnknownFileReturnsFalse() {
        assertFalse(dms().purge('2020-1-1-0123456789abcdef0123456789abcdef', null))
    }

    // =====================================================================
    // commit
    // =====================================================================

    @Test
    void commitRemovesTheTransactionStateAndIsIdempotent() {
        FsDms dms = dms()
        new FsDmsTransaction(dms, [])
        FileInfo fi = writeText(dms, 'a.txt', 'hello')

        assertFalse(dms.isCommited(fi))
        assertTrue(dms.commit(fi))
        assertTrue(dms.isCommited(fi))
        assertFalse(dms.commit(fi))
    }

    // =====================================================================
    // toFile
    // =====================================================================

    @Test
    void toFileBuildsAPathUnderTheRoot() {
        assertEquals(root.resolve('2020').resolve('3').resolve('4').resolve('abcd'), dms().toFile('2020', '3', '4', 'abcd'))
    }

    @Test
    void toFileRejectsNonAlphanumericSegments() {
        FsDms dms = dms()
        ['..', 'a/b', 'a-b', 'a b'].each { String segment ->
            assertThrows(RuntimeException) { dms.toFile('2020', '3', '4', segment) }
        }
    }

    // =====================================================================
    // forEach
    // =====================================================================

    @Test
    void forEachOfADateVisitsFilesCreatedThatDay() {
        FsDms dms = dms()
        FileInfo a = writeText(dms, 'a.txt', 'a')
        FileInfo b = writeText(dms, 'b.txt', 'b')
        List<String> found = []

        dms.forEach(LocalDate.of(2020, 3, 4)) { FileInfo fi -> found << fi.fileId() }

        assertEquals([a.fileId(), b.fileId()] as Set, found as Set)
    }

    @Test
    void forEachVisitsEveryFile() {
        FsDms dms = dms()
        FileInfo a = writeText(dms, 'a.txt', 'a')
        FileInfo b = writeText(dms, 'b.txt', 'b')
        List<String> found = []

        dms.forEach { FileInfo fi -> found << fi.fileId() }

        assertEquals([a.fileId(), b.fileId()] as Set, found as Set)
    }

    @Test
    void forEachOfADateWithoutFilesVisitsNothing() {
        FsDms dms = dms()
        writeText(dms, 'a.txt', 'a')
        List<String> found = []

        dms.forEach(LocalDate.of(1999, 1, 1)) { FileInfo fi -> found << fi.fileId() }

        assertEquals([], found)
    }

    // =====================================================================
    // getDate / setDate
    // =====================================================================

    @Test
    void setDateThenGetDateRoundTrips() {
        FsDms dms = dms()
        LocalDate date = LocalDate.of(2020, 3, 4)

        dms.setDate(date)

        assertEquals(date, dms.getDate())
    }

    @Test
    void getDateReturnsNullWhenNeverSet() {
        assertNull(dms().getDate())
    }

    // =====================================================================
    // fixtures
    // =====================================================================

    private FsDms dms() {
        DmsMock.fsDms(root, CREATED)
    }

    private static FileInfo writeText(FsDms dms, String name, String text) {
        dms.write(name, new ByteArrayInputStream(text.getBytes('UTF-8')))
    }

    private static Path dirOf(FsDms dms, String fileId) {
        dms.toFile(fileId.split('-'))
    }

    private List<Path> contentDataFiles() {
        List<Path> found = []
        File rootFile = root.toFile()
        if (rootFile.exists()) {
            rootFile.eachFileRecurse { File file ->
                if (file.name == 'content.data') found << file.toPath()
            }
        }
        found
    }

    static class RecordingStorageListener implements FileStorageListener {
        List<String> events = []

        @Override
        void beforeWrite(String uuidId, String fileName, String contentType) { events << 'beforeWrite' }

        @Override
        void afterWrite(FileInfo fi) { events << 'afterWrite' }

        @Override
        void afterPurge(FileInfo fi) { events << 'afterPurge' }
    }

    static class ThrowingThumbnail implements DmsThumbnail {
        @Override
        InputStream create(FileInfo fi, int size, File data) {
            throw new IllegalStateException('thumbnail failure')
        }

        @Override
        String contentType() { 'image/png' }
    }
}
