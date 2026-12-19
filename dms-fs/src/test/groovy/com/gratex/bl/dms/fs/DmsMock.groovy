package com.gratex.bl.dms.fs

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.dms.DmsThumbnail
import org.springframework.beans.factory.ObjectProvider

import java.nio.file.Path
import java.time.LocalDateTime

import static org.mockito.Mockito.mock
import static org.mockito.Mockito.when

class DmsMock {

    static FsDms fsDms(Path root, LocalDateTime transactionTime) {
        fsDms(root, transactionTime, [], 0)
    }

    static FsDms fsDms(Path root, LocalDateTime transactionTime, List<DmsThumbnail> thumbnails, int thumbnailSize) {
        def tc = mock(TransactionContext.class)
        when(tc.transactionTime).thenReturn(transactionTime)
        when(tc.currentUser).thenReturn('u1')

        def provider = mock(ObjectProvider)
        when(provider.getObject()).thenReturn(tc)

        new FsDms(root, thumbnails, thumbnailSize, provider)
    }
}
