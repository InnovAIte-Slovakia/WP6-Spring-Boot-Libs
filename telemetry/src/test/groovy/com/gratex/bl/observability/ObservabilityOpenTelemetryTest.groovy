// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
package com.gratex.bl.observability

import groovy.transform.CompileStatic
import io.micrometer.core.instrument.MockClock
import io.micrometer.core.instrument.Timer
import io.micrometer.core.instrument.distribution.CountAtBucket
import io.micrometer.core.instrument.simple.SimpleConfig
import io.micrometer.core.instrument.simple.SimpleMeterRegistry
import org.junit.jupiter.api.Test

import java.lang.reflect.Field
import java.time.Duration
import java.util.concurrent.TimeUnit

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull

/**
 * Pins the timer wiring in {@link ObservabilityOpenTelemetry}: histogram buckets are published in
 * seconds under every tag, and {@code _max} is a monotonic maximum instead of a decaying value.
 *
 * <p>Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model
 * gti-litellm/deepseek-v4.1-flash</p>
 */
@CompileStatic
class ObservabilityOpenTelemetryTest {

    private static ObservabilityOpenTelemetry providerWith(SimpleMeterRegistry registry) {
        ObservabilityOpenTelemetry provider = new ObservabilityOpenTelemetry()
        Field meterField = ObservabilityOpenTelemetry.getDeclaredField('meter')
        meterField.accessible = true
        meterField.set(provider, registry)
        return provider
    }

    @Test
    void timerPublishesSecondsBucketsWithAllTags() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry()
        ObservabilityOpenTelemetry provider = providerWith(registry)

        Map<String, Object> tags = [
                document_type: 'pdf',
                mime_type    : 'application/pdf',
                product      : 'prod',
                status       : 'success'
        ] as Map<String, Object>
        double[] slos = [1d, 5d, 10d, 20d, 30d, 60d, 120d, 300d] as double[]

        provider.timer('svc_document_extraction_duration', tags, 2_500L, TimeUnit.MILLISECONDS, slos)

        Timer timer = registry.find('svc_document_extraction_duration')
                .tags('document_type', 'pdf', 'mime_type', 'application/pdf', 'product', 'prod', 'status', 'success')
                .timer()
        assertNotNull(timer)
        def snapshot = timer.takeSnapshot()
        assertEquals(1L, snapshot.count())

        CountAtBucket leOne = snapshot.histogramCounts().find {
            it.bucket(TimeUnit.SECONDS) == 1d
        } as CountAtBucket
        CountAtBucket leFive = snapshot.histogramCounts().find {
            it.bucket(TimeUnit.SECONDS) == 5d
        } as CountAtBucket
        CountAtBucket leThreeHundred = snapshot.histogramCounts().find {
            it.bucket(TimeUnit.SECONDS) == 300d
        } as CountAtBucket
        assertNotNull(leOne)
        assertNotNull(leFive)
        assertNotNull(leThreeHundred)
        assertEquals(0d, leOne.count())
        assertEquals(1d, leFive.count())
        assertEquals(1d, leThreeHundred.count())
    }

    @Test
    void timerUsesExplicitServiceLevelObjectives() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry()
        ObservabilityOpenTelemetry provider = providerWith(registry)

        provider.timer('svc_custom_timer', [:], 2_500L, TimeUnit.MILLISECONDS, [7d, 42d] as double[])

        Timer timer = registry.find('svc_custom_timer').timer()
        assertNotNull(timer)
        def buckets = timer.takeSnapshot().histogramCounts()

        CountAtBucket leSeven = buckets.find { it.bucket(TimeUnit.SECONDS) == 7d } as CountAtBucket
        CountAtBucket leFortyTwo = buckets.find { it.bucket(TimeUnit.SECONDS) == 42d } as CountAtBucket
        assertNotNull(leSeven)
        assertNotNull(leFortyTwo)
        assertEquals(1d, leSeven.count())
        assertEquals(1d, leFortyTwo.count())
    }

    @Test
    void timerMaxIsMonotonicAcrossIdleTime() {
        MockClock clock = new MockClock()
        SimpleMeterRegistry registry = new SimpleMeterRegistry(SimpleConfig.DEFAULT, clock)
        ObservabilityOpenTelemetry provider = providerWith(registry)

        provider.timer('svc_monotonic_timer', [:], 10_000L, TimeUnit.MILLISECONDS)
        provider.timer('svc_monotonic_timer', [:], 1_000L, TimeUnit.MILLISECONDS)

        clock.add(Duration.ofHours(1))

        Timer timer = registry.find('svc_monotonic_timer').timer()
        assertNotNull(timer)
        assertEquals(10d, timer.max(TimeUnit.SECONDS), 0.001d)
    }
}
