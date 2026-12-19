// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
package com.gratex.bl.observability;

import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;

import java.util.Map;
import java.util.concurrent.TimeUnit;

public interface ObservabilityProvider {

    /**
     * Default bucket upper bounds for samples whose range is not otherwise specified.
     * Covers 1..10,000,000 on a roughly logarithmic scale. Callers with a narrower or wider
     * range should pass explicit service level objectives.
     */
    double[] DEFAULT_HISTOGRAM_BOUNDARIES = {
            1, 2, 5, 10, 20, 50, 100, 200, 500,
            1_000, 2_000, 5_000, 10_000, 20_000, 50_000,
            100_000, 200_000, 500_000, 1_000_000, 5_000_000, 10_000_000
    };

    void intHistogram(String name, Map<String, ?> tags, long value);

    void floatHistogram(String name, Map<String, ?> tags, double value);

    /**
     * Records a long-value histogram sample with explicit bucket upper bounds.
     *
     * <p>The default implementation ignores the boundaries and delegates to
     * {@link #intHistogram(String, Map, long)}, keeping older providers source compatible.
     * Providers that support bucketed histograms should override this method.</p>
     *
     * @param name                   metric name
     * @param tags                   metric tags
     * @param value                  sample value
     * @param serviceLevelObjectives bucket upper bounds; ignored by the default implementation
     */
    default void intHistogram(String name, Map<String, ?> tags, long value,
                              double[] serviceLevelObjectives) {
        intHistogram(name, tags, value);
    }

    /**
     * Records a double-value histogram sample with explicit bucket upper bounds.
     *
     * <p>The default implementation ignores the boundaries and delegates to
     * {@link #floatHistogram(String, Map, double)}.</p>
     *
     * @param name                   metric name
     * @param tags                   metric tags
     * @param value                  sample value
     * @param serviceLevelObjectives bucket upper bounds; ignored by the default implementation
     */
    default void floatHistogram(String name, Map<String, ?> tags, double value,
                                double[] serviceLevelObjectives) {
        floatHistogram(name, tags, value);
    }

    void  gauge(String name, Map<String, ?> tags, long value);

    void  intCounter(String name, Map<String, ?> tags, long increment);

    void  timer(String name, Map<String, ?> tags, long duration, TimeUnit unit);

    /**
     * Records a timer sample with explicit bucket upper bounds in <strong>seconds</strong>.
     *
     * <p>Buckets are published alongside {@code _count}/{@code _sum} so
     * {@code histogram_quantile()} can compute medians and percentiles. The default implementation
     * ignores the boundaries and delegates to {@link #timer(String, Map, long, TimeUnit)}, keeping
     * older providers source compatible.</p>
     *
     * @param name                   timer name
     * @param tags                   timer tags
     * @param duration               measured duration
     * @param unit                   duration unit
     * @param serviceLevelObjectives bucket upper bounds in seconds; ignored by the default
     *                               implementation
     */
    default void timer(String name, Map<String, ?> tags, long duration, TimeUnit unit,
                       double[] serviceLevelObjectives) {
        timer(name, tags, duration, unit);
    }

    Tracer tracer();

    void injectContextToEventMap(Map<String, ?> eventMap);

    Context extractContextFromEventMap(Map<String, ?> eventMap);

    String getTraceId();

    String getSpanId();
}
