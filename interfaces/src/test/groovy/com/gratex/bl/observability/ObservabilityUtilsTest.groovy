// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
package com.gratex.bl.observability

import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.application.ApplicationEnvironmentTestSupport
import groovy.transform.CompileStatic
import io.opentelemetry.api.trace.Tracer
import io.opentelemetry.context.Context
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

import java.util.concurrent.TimeUnit

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotEquals
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link ObservabilityUtils}: the static delegate methods that forward
 * to the installed {@link ObservabilityProvider}, the silent no-op guard when no provider is
 * installed, the configured name prefix, and the trace/span id fallback to a random UUID.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * Organized in member order. {@code ObservabilityUtils.provider} is a package-private static
 * field, so each test installs its own recording provider here and the field is reset afterwards;
 * the recording provider is local because only this suite needs it.
 */
@CompileStatic
class ObservabilityUtilsTest {

    private String savedApplicationGroup

    @BeforeEach
    void installEmptyState() {
        savedApplicationGroup = ApplicationEnvironmentStatic.applicationGroup
        ApplicationEnvironmentTestSupport.setApplicationGroup('svc-')
        ObservabilityUtils.provider = null
    }

    @AfterEach
    void restoreGlobalState() {
        ObservabilityUtils.provider = null
        ApplicationEnvironmentTestSupport.setApplicationGroup(savedApplicationGroup)
    }

    // =====================================================================
    // init
    // =====================================================================

    @Test
    void initInstallsTheAutowiredProvider() {
        RecordingProvider provider = new RecordingProvider()
        ObservabilityUtils utils = new ObservabilityUtils()
        utils.providerBean = provider

        utils.init()

        assertSame(provider, ObservabilityUtils.provider)
    }

    @Test
    void initWithNoProviderBeanClearsTheProvider() {
        ObservabilityUtils.provider = new RecordingProvider()
        ObservabilityUtils utils = new ObservabilityUtils()
        utils.providerBean = null

        utils.init()

        assertNull(ObservabilityUtils.provider)
    }

    // =====================================================================
    // intHistogram
    // =====================================================================

    @Test
    void intHistogramDelegatesToTheProvider() {
        RecordingProvider provider = new RecordingProvider()
        ObservabilityUtils.provider = provider
        Map<String, Object> tags = [entity: 'project'] as Map<String, Object>

        ObservabilityUtils.intHistogram('requests', tags, 42L)

        assertEquals(['intHistogram'], provider.calls)
        assertEquals('requests', provider.lastName)
        assertSame(tags, provider.lastTags)
        assertEquals(42L, provider.lastLong)
    }

    @Test
    void intHistogramWithoutAProviderIsASilentNoOp() {
        RecordingProvider provider = new RecordingProvider()

        ObservabilityUtils.intHistogram('requests', [entity: 'project'], 42L)

        assertTrue(provider.calls.isEmpty())
    }

    @Test
    void intHistogramWithServiceLevelObjectivesDelegatesToTheProvider() {
        RecordingProvider provider = new RecordingProvider()
        ObservabilityUtils.provider = provider
        Map<String, Object> tags = [entity: 'project'] as Map<String, Object>
        double[] slos = [1d, 5d, 10d] as double[]

        ObservabilityUtils.intHistogram('requests', tags, 42L, slos)

        assertEquals(['intHistogramSlo'], provider.calls)
        assertEquals('requests', provider.lastName)
        assertSame(tags, provider.lastTags)
        assertEquals(42L, provider.lastLong)
        assertSame(slos, provider.lastSlos)
    }

    // =====================================================================
    // floatHistogram
    // =====================================================================

    @Test
    void floatHistogramDelegatesToTheProvider() {
        RecordingProvider provider = new RecordingProvider()
        ObservabilityUtils.provider = provider
        Map<String, Object> tags = [entity: 'project'] as Map<String, Object>

        ObservabilityUtils.floatHistogram('latency', tags, 1.5d)

        assertEquals(['floatHistogram'], provider.calls)
        assertEquals('latency', provider.lastName)
        assertSame(tags, provider.lastTags)
        assertEquals(1.5d, provider.lastDouble)
    }

    @Test
    void floatHistogramWithoutAProviderIsASilentNoOp() {
        RecordingProvider provider = new RecordingProvider()

        ObservabilityUtils.floatHistogram('latency', [entity: 'project'], 1.5d)

        assertTrue(provider.calls.isEmpty())
    }

    // =====================================================================
    // intCounter
    // =====================================================================

    @Test
    void intCounterDelegatesToTheProvider() {
        RecordingProvider provider = new RecordingProvider()
        ObservabilityUtils.provider = provider
        Map<String, Object> tags = [entity: 'project'] as Map<String, Object>

        ObservabilityUtils.intCounter('created', tags, 3L)

        assertEquals(['intCounter'], provider.calls)
        assertEquals('created', provider.lastName)
        assertSame(tags, provider.lastTags)
        assertEquals(3L, provider.lastLong)
    }

    @Test
    void intCounterWithoutAProviderIsASilentNoOp() {
        RecordingProvider provider = new RecordingProvider()

        ObservabilityUtils.intCounter('created', [entity: 'project'], 3L)

        assertTrue(provider.calls.isEmpty())
    }

    @Test
    void intCounterPropagatesAProviderFailure() {
        IllegalStateException failure = new IllegalStateException('provider down')
        RecordingProvider provider = new RecordingProvider(failure: failure)
        ObservabilityUtils.provider = provider

        IllegalStateException thrown = assertThrows(IllegalStateException) {
            ObservabilityUtils.intCounter('created', [entity: 'project'], 3L)
        }

        assertSame(failure, thrown)
    }

    // =====================================================================
    // name
    // =====================================================================

    @Test
    void namePrefixesTheApplicationGroup() {
        ApplicationEnvironmentTestSupport.setApplicationGroup('gko.')

        assertEquals('gko.requests', ObservabilityUtils.name('requests'))
    }

    @Test
    void nameOfANullNameAppendsTheTextNull() {
        ApplicationEnvironmentTestSupport.setApplicationGroup('gko.')

        assertEquals('gko.null', ObservabilityUtils.name(null))
    }

    /**
     * QUIRK: an unset application group is not rejected; string concatenation silently yields the
     * literal "null" prefix (for example "nullrequests").
     */
    @Test
    void nameWithoutAnApplicationGroupPrefixesTheTextNull() {
        ApplicationEnvironmentTestSupport.setApplicationGroup(null)

        assertEquals('nullrequests', ObservabilityUtils.name('requests'))
    }

    // =====================================================================
    // intGauge
    // =====================================================================

    @Test
    void intGaugeDelegatesToTheGaugeMethod() {
        RecordingProvider provider = new RecordingProvider()
        ObservabilityUtils.provider = provider
        Map<String, Object> tags = [entity: 'project'] as Map<String, Object>

        ObservabilityUtils.intGauge('open', tags, 7L)

        assertEquals(['gauge'], provider.calls)
        assertEquals('open', provider.lastName)
        assertSame(tags, provider.lastTags)
        assertEquals(7L, provider.lastLong)
    }

    @Test
    void intGaugeWithoutAProviderIsASilentNoOp() {
        RecordingProvider provider = new RecordingProvider()

        ObservabilityUtils.intGauge('open', [entity: 'project'], 7L)

        assertTrue(provider.calls.isEmpty())
    }

    // =====================================================================
    // timer
    // =====================================================================

    @Test
    void timerDelegatesToTheProvider() {
        RecordingProvider provider = new RecordingProvider()
        ObservabilityUtils.provider = provider
        Map<String, Object> tags = [entity: 'project'] as Map<String, Object>

        ObservabilityUtils.timer('processing', tags, 250L, TimeUnit.MILLISECONDS)

        assertEquals(['timer'], provider.calls)
        assertEquals('processing', provider.lastName)
        assertSame(tags, provider.lastTags)
        assertEquals(250L, provider.lastDuration)
        assertEquals(TimeUnit.MILLISECONDS, provider.lastUnit)
    }

    @Test
    void timerWithoutAProviderIsASilentNoOp() {
        RecordingProvider provider = new RecordingProvider()

        ObservabilityUtils.timer('processing', [entity: 'project'], 250L, TimeUnit.MILLISECONDS)

        assertTrue(provider.calls.isEmpty())
    }

    @Test
    void timerWithServiceLevelObjectivesDelegatesToTheProvider() {
        RecordingProvider provider = new RecordingProvider()
        ObservabilityUtils.provider = provider
        Map<String, Object> tags = [entity: 'project'] as Map<String, Object>
        double[] slos = [1d, 5d, 10d] as double[]

        ObservabilityUtils.timer('processing', tags, 250L, TimeUnit.MILLISECONDS, slos)

        assertEquals(['timerSlo'], provider.calls)
        assertEquals('processing', provider.lastName)
        assertSame(tags, provider.lastTags)
        assertEquals(250L, provider.lastDuration)
        assertEquals(TimeUnit.MILLISECONDS, provider.lastUnit)
        assertSame(slos, provider.lastSlos)
    }

    @Test
    void timerWithServiceLevelObjectivesWithoutAProviderIsASilentNoOp() {
        RecordingProvider provider = new RecordingProvider()

        ObservabilityUtils.timer('processing', [entity: 'project'], 250L, TimeUnit.MILLISECONDS,
                [1d, 5d, 10d] as double[])

        assertTrue(provider.calls.isEmpty())
    }

    // =====================================================================
    // getTraceId
    // =====================================================================

    @Test
    void getTraceIdDelegatesToTheProvider() {
        ObservabilityUtils.provider = new RecordingProvider(traceId: 'trace-1')

        assertEquals('trace-1', ObservabilityUtils.getTraceId())
    }

    @Test
    void getTraceIdFallsBackToAUuidWhenTheProviderIsAbsent() {
        String traceId = ObservabilityUtils.getTraceId()

        assertEquals(traceId, UUID.fromString(traceId).toString())
    }

    /**
     * QUIRK: whitespace is only used for the emptiness check; a non-blank provider id is returned
     * verbatim, including its surrounding whitespace.
     */
    @Test
    void getTraceIdReturnsTheUntrimmedProviderId() {
        ObservabilityUtils.provider = new RecordingProvider(traceId: ' trace-1 ')

        assertEquals(' trace-1 ', ObservabilityUtils.getTraceId())
    }

    @Test
    void getTraceIdFallsBackToAUuidWhenTheProviderReturnsNull() {
        ObservabilityUtils.provider = new RecordingProvider(traceId: null)

        String traceId = ObservabilityUtils.getTraceId()

        assertNotNull(traceId)
        assertEquals(traceId, UUID.fromString(traceId).toString())
    }

    @Test
    void getTraceIdFallsBackToAUuidWhenTheProviderReturnsAnEmptyId() {
        ObservabilityUtils.provider = new RecordingProvider(traceId: '')

        String traceId = ObservabilityUtils.getTraceId()

        assertNotEquals('', traceId)
        assertEquals(traceId, UUID.fromString(traceId).toString())
    }

    @Test
    void getTraceIdFallsBackToAUuidWhenTheProviderReturnsOnlyWhitespace() {
        ObservabilityUtils.provider = new RecordingProvider(traceId: '   ')

        String traceId = ObservabilityUtils.getTraceId()

        assertNotEquals('   ', traceId)
        assertEquals(traceId, UUID.fromString(traceId).toString())
    }

    // =====================================================================
    // getSpanId
    // =====================================================================

    @Test
    void getSpanIdDelegatesToTheProvider() {
        ObservabilityUtils.provider = new RecordingProvider(spanId: 'span-1')

        assertEquals('span-1', ObservabilityUtils.getSpanId())
    }

    @Test
    void getSpanIdFallsBackToAUuidWhenTheProviderIsAbsent() {
        String spanId = ObservabilityUtils.getSpanId()

        assertEquals(spanId, UUID.fromString(spanId).toString())
    }

    @Test
    void getSpanIdFallsBackToAUuidWhenTheProviderReturnsNull() {
        ObservabilityUtils.provider = new RecordingProvider(spanId: null)

        String spanId = ObservabilityUtils.getSpanId()

        assertNotNull(spanId)
        assertEquals(spanId, UUID.fromString(spanId).toString())
    }

    @Test
    void getSpanIdFallsBackToAUuidWhenTheProviderReturnsAnEmptyId() {
        ObservabilityUtils.provider = new RecordingProvider(spanId: '')

        String spanId = ObservabilityUtils.getSpanId()

        assertNotEquals('', spanId)
        assertEquals(spanId, UUID.fromString(spanId).toString())
    }

    @Test
    void getSpanIdFallsBackToAUuidWhenTheProviderReturnsOnlyWhitespace() {
        ObservabilityUtils.provider = new RecordingProvider(spanId: '   ')

        String spanId = ObservabilityUtils.getSpanId()

        assertNotEquals('   ', spanId)
        assertTrue(UUID.fromString(spanId) != null)
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    @CompileStatic
    private static class RecordingProvider implements ObservabilityProvider {

        final List<String> calls = new ArrayList<>()

        String lastName
        Map<String, ?> lastTags
        long lastLong
        double lastDouble
        long lastDuration
        TimeUnit lastUnit
        double[] lastSlos

        String traceId
        String spanId
        RuntimeException failure

        private void record(String call, String name, Map<String, ?> tags) {
            calls.add(call)
            lastName = name
            lastTags = tags
            if (failure != null) {
                throw failure
            }
        }

        @Override
        void intHistogram(String name, Map<String, ?> tags, long value) {
            record('intHistogram', name, tags)
            lastLong = value
        }

        @Override
        void intHistogram(String name, Map<String, ?> tags, long value,
                          double[] serviceLevelObjectives) {
            record('intHistogramSlo', name, tags)
            lastLong = value
            lastSlos = serviceLevelObjectives
        }

        @Override
        void floatHistogram(String name, Map<String, ?> tags, double value) {
            record('floatHistogram', name, tags)
            lastDouble = value
        }

        @Override
        void gauge(String name, Map<String, ?> tags, long value) {
            record('gauge', name, tags)
            lastLong = value
        }

        @Override
        void intCounter(String name, Map<String, ?> tags, long increment) {
            record('intCounter', name, tags)
            lastLong = increment
        }

        @Override
        void timer(String name, Map<String, ?> tags, long duration, TimeUnit unit) {
            record('timer', name, tags)
            lastDuration = duration
            lastUnit = unit
        }

        @Override
        void timer(String name, Map<String, ?> tags, long duration, TimeUnit unit,
                   double[] serviceLevelObjectives) {
            record('timerSlo', name, tags)
            lastDuration = duration
            lastUnit = unit
            lastSlos = serviceLevelObjectives
        }

        @Override
        Tracer tracer() {
            return null
        }

        @Override
        void injectContextToEventMap(Map<String, ?> eventMap) {
            throw new UnsupportedOperationException('not used by ObservabilityUtils')
        }

        @Override
        Context extractContextFromEventMap(Map<String, ?> eventMap) {
            throw new UnsupportedOperationException('not used by ObservabilityUtils')
        }

        @Override
        String getTraceId() {
            return traceId
        }

        @Override
        String getSpanId() {
            return spanId
        }
    }
}
