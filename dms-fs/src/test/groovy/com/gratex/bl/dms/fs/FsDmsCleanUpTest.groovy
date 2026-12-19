package com.gratex.bl.dms.fs

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

import com.gratex.bl.interfaces.persistence.dms.FileStorageServiceTransaction
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.time.LocalDate

import static org.junit.jupiter.api.Assertions.*
import static org.mockito.ArgumentMatchers.any
import static org.mockito.ArgumentMatchers.eq
import static org.mockito.ArgumentMatchers.isNull
import static org.mockito.Mockito.*

/**
 * Behavior-pinning tests for the cleanup window of {@link FsDmsCleanUp}.
 *
 * The production code reads {@link LocalDate#now()}, so the expected dates are derived from the
 * same clock in each test.
 */
@CompileStatic
class FsDmsCleanUpTest {

    @Test
    void firstRunCleansEverythingFromScratch() {
        def transaction = mock(FileStorageServiceTransaction)
        when(transaction.getDate()).thenReturn(null)
        def job = jobOn(transaction)
        LocalDate expectedTo = LocalDate.now().minusDays(1)

        job.run()

        verify(transaction).cleanUp(isNull(), eq(expectedTo.atStartOfDay()))
        verify(transaction).setDate(expectedTo)
    }

    @Test
    void catchUpRunsOneCleanupPerUnprocessedDay() {
        LocalDate today = LocalDate.now()
        LocalDate from = today.minusDays(4)
        def transaction = mock(FileStorageServiceTransaction)
        when(transaction.getDate()).thenReturn(from)
        def job = jobOn(transaction)

        job.run()

        verify(transaction).cleanUp(eq(from), eq(today.minusDays(1).atStartOfDay()))
        verify(transaction).cleanUp(eq(today.minusDays(3)), eq(today.minusDays(1).atStartOfDay()))
        verify(transaction).cleanUp(eq(today.minusDays(2)), eq(today.minusDays(1).atStartOfDay()))
        verify(transaction, times(3)).cleanUp(any(), any())
        verify(transaction).setDate(today.minusDays(1))
    }

    @Test
    void doesNotCleanWhenAlreadyProcessedUpToYesterday() {
        LocalDate today = LocalDate.now()
        def transaction = mock(FileStorageServiceTransaction)
        when(transaction.getDate()).thenReturn(today.minusDays(1))
        def job = jobOn(transaction)

        job.run()

        verify(transaction, never()).cleanUp(any(), any())
        verify(transaction).setDate(today.minusDays(1))
    }

    @Test
    void cronContractIsStable() {
        def job = new FsDmsCleanUp(mock(FileStorageServiceTransaction))

        assertEquals('fsDmsCleanUp', job.cronId())
        assertEquals('0 0 1 * * ?', job.cron())
    }

    private static FsDmsCleanUp jobOn(FileStorageServiceTransaction transaction) {
        def job = new FsDmsCleanUp(transaction)
        job
    }
}
