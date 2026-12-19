package com.gratex.bl.dms.fs

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

import com.gratex.bl.interfaces.persistence.dms.FileStorageServiceTransaction
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.*
import static org.mockito.ArgumentMatchers.any
import static org.mockito.Mockito.*

/**
 * Behavior-pinning tests for {@link DmsDocumentCommitHandler}.
 */
@CompileStatic
class DmsDocumentCommitHandlerTest {

    @Test
    void commitsEveryIdInTheEvent() {
        def transaction = mock(FileStorageServiceTransaction)
        def handler = handlerOn(transaction)
        MapExt event = new MapExt(null)
        event.put('parameters', [commitDmsIds: ['id-1', 'id-2']])

        handler.eval(event, null)

        verify(transaction).commit('id-1')
        verify(transaction).commit('id-2')
    }

    @Test
    void commitsNothingForAnEmptyIdList() {
        def transaction = mock(FileStorageServiceTransaction)
        def handler = handlerOn(transaction)
        MapExt event = new MapExt(null)
        event.put('parameters', [commitDmsIds: []])

        handler.eval(event, null)

        verify(transaction, never()).commit(any())
    }

    @Test
    void isNeitherEagerNorOrdered() {
        def handler = new DmsDocumentCommitHandler(mock(FileStorageServiceTransaction))

        assertFalse(handler.isEager())
        assertFalse(handler.isOrdered())
    }

    private static DmsDocumentCommitHandler handlerOn(FileStorageServiceTransaction transaction) {
        new DmsDocumentCommitHandler(transaction)
    }
}
