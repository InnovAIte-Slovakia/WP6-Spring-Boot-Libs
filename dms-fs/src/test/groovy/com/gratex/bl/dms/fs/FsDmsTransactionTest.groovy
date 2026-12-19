package com.gratex.bl.dms.fs

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

import com.gratex.bl.interfaces.persistence.dms.FileInfo
import com.gratex.bl.interfaces.persistence.dms.FileTransactionListener
import groovy.transform.CompileStatic
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

import java.nio.file.Path
import java.time.LocalDateTime

import static org.junit.jupiter.api.Assertions.*

/**
 * Behavior-pinning tests for {@link FsDmsTransaction}.
 */
@CompileStatic
class FsDmsTransactionTest {

    static final LocalDateTime CREATED = LocalDateTime.of(2020, 3, 4, 10, 0)

    Path root
    FsDms dms
    FsDmsTransaction transaction
    RecordingTransactionListener listener = new RecordingTransactionListener()

    @BeforeEach
    void setUp(@TempDir Path dir) {
        root = dir
        dms = DmsMock.fsDms(root, CREATED)
        transaction = new FsDmsTransaction(dms, [listener] as List<FileTransactionListener>)
    }

    @Test
    void commitOfAnUnknownFileReturnsFalse() {
        assertFalse(transaction.commit('2020-1-1-0123456789abcdef0123456789abcdef'))
    }

    @Test
    void commitMarksTheFileAndNotifiesListeners() {
        FileInfo fi = writeText('a.txt', 'hello')

        assertFalse(dms.isCommited(fi))
        assertTrue(transaction.commit(fi.fileId()))
        assertTrue(dms.isCommited(fi))
        assertEquals([fi.fileId()], listener.committed*.fileId())
    }

    @Test
    void cleanUpPurgesUncommittedFilesOlderThanTheThreshold() {
        FileInfo stale = writeText('stale.txt', 'a')
        FileInfo committed = writeText('committed.txt', 'b')
        transaction.commit(committed.fileId())

        transaction.cleanUp(null, LocalDateTime.of(2020, 3, 5, 0, 0))

        assertNull(dms.readFileInfo(stale.fileId()))
        assertNotNull(dms.readFileInfo(committed.fileId()))
    }

    @Test
    void cleanUpKeepsUncommittedFilesNotOlderThanTheThreshold() {
        FileInfo fresh = writeText('fresh.txt', 'a')

        transaction.cleanUp(null, LocalDateTime.of(2020, 3, 4, 9, 0))

        assertNotNull(dms.readFileInfo(fresh.fileId()))
    }

    private FileInfo writeText(String name, String text) {
        dms.write(name, new ByteArrayInputStream(text.getBytes('UTF-8')))
    }

    static class RecordingTransactionListener implements FileTransactionListener {
        List<FileInfo> committed = []

        @Override
        void afterCommit(FileInfo fi) { committed << fi }

        @Override
        void afterPurge(FileInfo fi) {}
    }
}
