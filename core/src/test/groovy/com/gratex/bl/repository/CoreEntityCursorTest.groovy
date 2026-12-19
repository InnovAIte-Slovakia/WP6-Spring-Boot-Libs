// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.repository

import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.application.ApplicationEnvironmentTestSupport
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.RepositoryManager
import com.gratex.bl.object.MapExt
import com.gratex.bl.observability.ObservabilityProvider
import com.gratex.bl.observability.ObservabilityUtils
import groovy.transform.CompileStatic
import io.opentelemetry.api.trace.Tracer
import io.opentelemetry.context.Context
import org.bson.Document
import org.junit.jupiter.api.Test

import java.lang.reflect.Field
import java.util.concurrent.TimeUnit
import java.util.function.Function

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.when

/**
 * Behavior-pinning tests for {@link CoreEntityCursor}: the delegation to the wrapped iterator, the
 * lazy read mapper, the row/first-read accounting and the close-time metrics and logging.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * Organized in member order.
 */
@CompileStatic
class CoreEntityCursorTest {

    // =====================================================================
    // constructor / defaults
    // =====================================================================

    @Test
    void constructorStoresItsArgumentsAndStartsWithZeroCounters() {
        RepositoryManager repositoryManager = mock(RepositoryManager)

        CoreEntityCursor cursor = new CoreEntityCursor(repositoryManager, 'select 1', true, 'qname')

        assertSame(repositoryManager, cursor.repositoryManager)
        assertEquals('select 1', cursor.queryStr)
        assertTrue(cursor.showMetrics)
        assertEquals('qname', cursor.name)
        assertNull(cursor.iterator)
        assertEquals(0L, cursor.firstRead)
        assertEquals(0L, cursor.rowsRead)
        assertTrue(cursor.startTime > 0L)
    }

    // =====================================================================
    // iterator
    // =====================================================================

    @Test
    void iteratorStoresTheWrappedIteratorAndReturnsItself() {
        CoreEntityCursor cursor = new CoreEntityCursor(null, null, false, '')
        StubIterator iterator = new StubIterator([])

        CoreEntityCursor returned = cursor.iterator(iterator)

        assertSame(cursor, returned)
        assertSame(iterator, cursor.iterator)
    }

    // =====================================================================
    // hasNext
    // =====================================================================

    @Test
    void hasNextDelegatesToTheIteratorAndStampsTheFirstReadOnce() {
        StubIterator iterator = new StubIterator([new MapExt(new DslObject())] as List<Object>)
        CoreEntityCursor cursor = new CoreEntityCursor(null, null, false, '').iterator(iterator)

        boolean first = cursor.hasNext()
        long firstReadStamp = cursor.firstRead
        boolean second = cursor.hasNext()

        assertTrue(first)
        assertTrue(second)
        assertTrue(firstReadStamp > 0L)
        assertEquals(firstReadStamp, cursor.firstRead)
    }

    @Test
    void hasNextOnAnEmptyIteratorStillStampsTheFirstRead() {
        CoreEntityCursor cursor = new CoreEntityCursor(null, null, false, '')

        boolean result = cursor.iterator(new StubIterator([])).hasNext()

        assertFalse(result)
        assertTrue(cursor.firstRead > 0L)
    }

    // =====================================================================
    // next
    // =====================================================================

    @Test
    void nextReturnsTheIteratorValueAndCountsTheRow() {
        MapExt doc = new MapExt(new DslObject())
        doc.put('a', 1)
        CoreEntityCursor cursor = new CoreEntityCursor(null, null, false, '')
                .iterator(new StubIterator([doc] as List<Object>))

        MapExt result = cursor.next()

        assertSame(doc, result)
        assertEquals(1L, cursor.rowsRead)
        assertTrue(cursor.firstRead > 0L)
    }

    @Test
    void nextAppliesTheReadMapperToANonMapExtDocument() {
        Document doc = new Document('a', 1)
        MapExt mapped = new MapExt(new DslObject())
        mapped.put('b', 2)
        Object[] seen = new Object[1]
        Function mapper = { Object value -> seen[0] = value; mapped } as Function
        CoreEntityCursor cursor = new CoreEntityCursor(null, null, false, '')
                .iterator(new StubIterator([doc] as List<Object>))
                .readMapper(mapper)

        MapExt result = cursor.next()

        assertSame(mapped, result)
        assertSame(doc, seen[0])
    }

    @Test
    void nextDoesNotApplyTheReadMapperToAMapExtDocument() {
        MapExt doc = new MapExt(new DslObject())
        MapExt mapped = new MapExt(new DslObject())
        boolean[] called = [false] as boolean[]
        Function mapper = { Object value -> called[0] = true; mapped } as Function
        CoreEntityCursor cursor = new CoreEntityCursor(null, null, false, '')
                .iterator(new StubIterator([doc] as List<Object>))
                .readMapper(mapper)

        MapExt result = cursor.next()

        assertSame(doc, result)
        assertFalse(called[0])
    }

    @Test
    void nextWithoutAMapperRejectsANonMapExtDocument() {
        CoreEntityCursor cursor = new CoreEntityCursor(null, null, false, '')
                .iterator(new StubIterator([new Document('a', 1)] as List<Object>))

        assertThrows(ClassCastException) { cursor.next() }
    }

    @Test
    void nextRejectsAMapperThatDoesNotReturnAMapExt() {
        Function mapper = { Object value -> 'not-a-map' } as Function
        CoreEntityCursor cursor = new CoreEntityCursor(null, null, false, '')
                .iterator(new StubIterator([new Document('a', 1)] as List<Object>))
                .readMapper(mapper)

        assertThrows(ClassCastException) { cursor.next() }
    }

    @Test
    void nextOnAnExhaustedIteratorThrowsNoSuchElement() {
        CoreEntityCursor cursor = new CoreEntityCursor(null, null, false, '')
                .iterator(new StubIterator([]))

        assertThrows(NoSuchElementException) { cursor.next() }
    }

    // =====================================================================
    // readMapper
    // =====================================================================

    @Test
    void readMapperStoresTheMapperAndReturnsItself() {
        CoreEntityCursor cursor = new CoreEntityCursor(null, null, false, '')
        Function mapper = { Object value -> value } as Function

        CoreEntityCursor returned = cursor.readMapper(mapper)

        assertSame(cursor, returned)
        assertSame(mapper, cursor.readMapper)
    }

    // =====================================================================
    // getCmdForLog
    // =====================================================================

    @Test
    void getCmdForLogDelegatesToQueryUtilsLog() {
        CoreEntityCursor cursor = new CoreEntityCursor(null, 'a\nb', false, '')

        assertEquals('a b', cursor.getCmdForLog())
    }

    @Test
    void getCmdForLogTruncatesLongQueries() {
        String query = 'x' * 5001
        CoreEntityCursor cursor = new CoreEntityCursor(null, query, false, '')

        String logged = cursor.getCmdForLog()

        assertEquals(5020, logged.length())
        assertTrue(logged.endsWith(' ... skipped content'))
    }

    @Test
    void getCmdForLogWithoutAQueryThrowsNullPointer() {
        CoreEntityCursor cursor = new CoreEntityCursor(null, null, false, '')

        assertThrows(NullPointerException) { cursor.getCmdForLog() }
    }

    // =====================================================================
    // close
    // =====================================================================

    @Test
    void closeClosesAnAutoCloseableIterator() {
        CloseableIterator iterator = new CloseableIterator([])
        CoreEntityCursor cursor = new CoreEntityCursor(null, null, false, '').iterator(iterator)

        cursor.close()

        assertTrue(iterator.closed)
    }

    @Test
    void closeAcceptsANonCloseableIterator() {
        StubIterator iterator = new StubIterator([])
        CoreEntityCursor cursor = new CoreEntityCursor(null, null, false, '').iterator(iterator)

        cursor.close()

        assertFalse(iterator.closed)
    }

    @Test
    void closeWithoutARepositoryManagerDoesNotPublishMetrics() {
        RecordingProvider provider = new RecordingProvider()
        withProvider(provider) {
            CoreEntityCursor cursor = new CoreEntityCursor(null, 'select 1', true, 'qname')

            cursor.close()

            assertTrue(provider.counterNames.isEmpty())
            assertTrue(provider.timerNames.isEmpty())
        }
    }

    @Test
    void closePublishesRowCountAndDurationsWhenMetricsAreEnabled() {
        RepositoryManager repositoryManager = repositoryManager('users')
        RecordingProvider provider = new RecordingProvider()
        String previousGroup = ApplicationEnvironmentStatic.applicationGroup
        try {
            ApplicationEnvironmentTestSupport.setApplicationGroup('app')
            withProvider(provider) {
                CoreEntityCursor cursor = new CoreEntityCursor(repositoryManager, 'select 1', true, 'qname')
                cursor.rowsRead = 2L
                cursor.firstRead = cursor.startTime

                cursor.close()
            }

            assertEquals(['app_query_rows'], provider.counterNames)
            assertEquals(2L, provider.counterValues[0])
            assertEquals(['app_query_duration', 'app_query_first_row_duration'], provider.timerNames)
            assertEquals([TimeUnit.MILLISECONDS, TimeUnit.MILLISECONDS], provider.timerUnits)
            assertEquals('users', provider.counterTags[0].get('collection'))
            assertEquals('qname', provider.counterTags[0].get('query-name'))
            assertEquals('select', provider.counterTags[0].get('operation'))
        } finally {
            ApplicationEnvironmentTestSupport.setApplicationGroup(previousGroup)
        }
    }

    @Test
    void closeUsesTheCollectionNameAsTheDefaultQueryName() {
        RepositoryManager repositoryManager = repositoryManager('users')
        RecordingProvider provider = new RecordingProvider()
        withProvider(provider) {
            CoreEntityCursor cursor = new CoreEntityCursor(repositoryManager, 'select 1', true, '')

            cursor.close()
        }

        assertEquals('users-select', provider.counterTags[0].get('query-name'))
        assertEquals('users-select', provider.timerTags[0].get('query-name'))
    }

    @Test
    void closeWithoutMetricsDoesNotPublishAnything() {
        RepositoryManager repositoryManager = repositoryManager('users')
        RecordingProvider provider = new RecordingProvider()
        withProvider(provider) {
            CoreEntityCursor cursor = new CoreEntityCursor(repositoryManager, 'select 1', false, 'qname')

            cursor.close()

            assertTrue(provider.counterNames.isEmpty())
            assertTrue(provider.timerNames.isEmpty())
        }
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static RepositoryManager repositoryManager(String collectionName) {
        RepositoryManager repositoryManager = mock(RepositoryManager)
        EntityRepository repository = mock(EntityRepository)
        when(repositoryManager.getRepository()).thenReturn(repository)
        when(repository.getCollectionName()).thenReturn(collectionName)
        repositoryManager
    }

    private static void withProvider(ObservabilityProvider provider, Closure block) {
        Field field = ObservabilityUtils.getDeclaredField('provider')
        field.setAccessible(true)
        Object previous = field.get(null)
        field.set(null, provider)
        try {
            block.call()
        } finally {
            field.set(null, previous)
        }
    }

    static class StubIterator implements Iterator<Object> {
        List<Object> items
        int index
        boolean closed

        StubIterator(List<Object> items) {
            this.items = items
        }

        @Override
        boolean hasNext() {
            index < items.size()
        }

        @Override
        Object next() {
            if (index >= items.size()) {
                throw new NoSuchElementException()
            }
            items[index++]
        }
    }

    static class CloseableIterator extends StubIterator implements AutoCloseable {
        CloseableIterator(List<Object> items) {
            super(items)
        }

        @Override
        void close() {
            closed = true
        }
    }

    /** Records the ObservabilityUtils calls so the metric names, tags and units can be asserted. */
    static class RecordingProvider implements ObservabilityProvider {
        List<String> counterNames = []
        List<Map<String, ?>> counterTags = []
        List<Long> counterValues = []
        List<String> timerNames = []
        List<Map<String, ?>> timerTags = []
        List<Long> timerDurations = []
        List<TimeUnit> timerUnits = []

        @Override
        void intHistogram(String name, Map<String, ?> tags, long value) {
        }

        @Override
        void floatHistogram(String name, Map<String, ?> tags, double value) {
        }

        @Override
        void gauge(String name, Map<String, ?> tags, long value) {
        }

        @Override
        void intCounter(String name, Map<String, ?> tags, long increment) {
            counterNames << name
            counterTags << tags
            counterValues << increment
        }

        @Override
        void timer(String name, Map<String, ?> tags, long duration, TimeUnit unit) {
            timerNames << name
            timerTags << tags
            timerDurations << duration
            timerUnits << unit
        }

        @Override
        Tracer tracer() {
            null
        }

        @Override
        void injectContextToEventMap(Map<String, ?> eventMap) {
        }

        @Override
        Context extractContextFromEventMap(Map<String, ?> eventMap) {
            null
        }

        @Override
        String getTraceId() {
            null
        }

        @Override
        String getSpanId() {
            null
        }
    }
}
