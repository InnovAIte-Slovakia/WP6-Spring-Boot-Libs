// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
package com.gratex.bl.observability;

import com.gratex.bl.application.ApplicationEnvironmentStatic;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Static facade over the optional {@link ObservabilityProvider}.
 *
 * <p>Spring injects the provider (when one is available) into the singleton instance and the
 * {@link #init()} callback copies it into the static {@link #provider} field, so the static metric
 * methods can be called from any module without wiring. When no provider is installed every metric
 * call is a silent no-op, and {@link #getTraceId()} / {@link #getSpanId()} fall back to a random
 * UUID. Provider exceptions are not caught and propagate to the caller.</p>
 *
 * <p>The histogram methods produce bucketed histograms through the provider (the service level
 * objectives overloads accept explicit bucket upper bounds); they are not summaries.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model
 * gti-litellm/deepseek-v4.1-flash</p>
 */
@Component
public class ObservabilityUtils {

    /**
     * Installed provider, {@code null} when telemetry is disabled; volatile for cross-thread visibility.
     */
    volatile static ObservabilityProvider provider;

    /**
     * Optional provider bean injected by Spring; {@code null} when no implementation is present.
     */
    @Autowired(required = false)
    ObservabilityProvider providerBean;

    /**
     * Installs the injected provider, clearing the static state when no provider bean exists.
     */
    @PostConstruct
    public void init() {
        provider = providerBean;
    }

    /**
     * Records a long-value histogram sample using the provider's default bucket boundaries.
     *
     * @param name  metric name
     * @param tags  metric tags
     * @param value sample value
     */
    public static void intHistogram(String name, Map<String, ?> tags, long value) {
        if (provider != null) {
            provider.intHistogram(name, tags, value);
        }
    }

    /**
     * Records a long-value histogram sample with explicit bucket upper bounds.
     *
     * <p>Boundaries are applied only on first registration of the meter for a given name + tags
     * combination; later calls reuse the already configured histogram.</p>
     *
     * @param name                   metric name
     * @param tags                   metric tags
     * @param value                  sample value
     * @param serviceLevelObjectives bucket upper bounds
     */
    public static void intHistogram(String name, Map<String, ?> tags, long value,
                                    double... serviceLevelObjectives) {
        if (provider != null) {
            provider.intHistogram(name, tags, value, serviceLevelObjectives);
        }
    }

    /**
     * Records a double-value histogram sample using the provider's default bucket boundaries.
     *
     * @param name  metric name
     * @param tags  metric tags
     * @param value sample value
     */
    public static void floatHistogram(String name, Map<String, ?> tags, double value) {
        if (provider != null) {
            provider.floatHistogram(name, tags, value);
        }
    }

    /**
     * Records a double-value histogram sample with explicit bucket upper bounds.
     *
     * @param name                   metric name
     * @param tags                   metric tags
     * @param value                  sample value
     * @param serviceLevelObjectives bucket upper bounds
     */
    public static void floatHistogram(String name, Map<String, ?> tags, double value,
                                      double... serviceLevelObjectives) {
        if (provider != null) {
            provider.floatHistogram(name, tags, value, serviceLevelObjectives);
        }
    }

    /**
     * Increments a counter.
     *
     * @param name      counter name
     * @param tags      metric tags
     * @param increment amount to add
     */
    public static void intCounter(String name, Map<String, ?> tags, long increment) {
        if (provider != null) {
            provider.intCounter(name, tags, increment);
        }
    }

    /**
     * Prefixes a metric name with the application group configured in the environment.
     *
     * @param nm metric name
     * @return application group concatenated with the name
     */
    public static String name(String nm) {
        return ApplicationEnvironmentStatic.getApplicationGroup() + nm;
    }

    /**
     * Sets a gauge value.
     *
     * @param name  gauge name
     * @param tags  metric tags
     * @param value gauge value
     */
    public static void intGauge(String name, Map<String, ?> tags, long value) {
        if (provider != null) {
            provider.gauge(name, tags, value);
        }
    }

    /**
     * Records a duration sample.
     *
     * @param name     timer name
     * @param tags     metric tags
     * @param duration measured duration
     * @param unit     duration unit
     */
    public static void timer(String name, Map<String, ?> tags, long duration, TimeUnit unit) {
        if (provider != null) {
            provider.timer(name, tags, duration, unit);
        }
    }

    /**
     * Records a duration sample with explicit bucket upper bounds in seconds.
     *
     * <p>The provider publishes {@code _bucket} series next to {@code _count}/{@code _sum} so
     * {@code histogram_quantile()} can compute medians and percentiles. Boundaries are applied
     * only on first registration of the timer for a given name + tags combination; later calls
     * reuse the already configured timer.</p>
     *
     * @param name                   timer name
     * @param tags                   metric tags
     * @param duration               measured duration
     * @param unit                   duration unit
     * @param serviceLevelObjectives bucket upper bounds in seconds
     */
    public static void timer(String name, Map<String, ?> tags, long duration, TimeUnit unit,
                             double... serviceLevelObjectives) {
        if (provider != null) {
            provider.timer(name, tags, duration, unit, serviceLevelObjectives);
        }
    }

    /**
     * Returns the current trace id.
     *
     * <p>A non-blank provider id is returned verbatim, including any surrounding whitespace. When
     * no provider is installed or the provider returns a blank id, a new random UUID is returned
     * on every call.</p>
     *
     * @return trace id
     */
    public static String getTraceId() {
        if (provider != null) {
            String tid = provider.getTraceId();
            if (tid == null || tid.trim().isEmpty()) {
                return UUID.randomUUID().toString();
            }
            return tid;
        }

        return UUID.randomUUID().toString();
    }

    /**
     * Returns the current span id.
     *
     * <p>A non-blank provider id is returned verbatim, including any surrounding whitespace. When
     * no provider is installed or the provider returns a blank id, a new random UUID is returned
     * on every call.</p>
     *
     * @return span id
     */
    public static String getSpanId() {
        if (provider != null) {
            String tid = provider.getSpanId();
            if (tid == null || tid.trim().isEmpty()) {
                return UUID.randomUUID().toString();
            }
            return tid;
        }

        return UUID.randomUUID().toString();
    }
}
