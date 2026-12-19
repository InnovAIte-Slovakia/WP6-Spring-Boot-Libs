package com.gratex.bl.observability;

import com.google.common.collect.Lists;
import io.opentelemetry.context.propagation.TextMapGetter;
import io.opentelemetry.context.propagation.TextMapSetter;

import java.util.ArrayList;
import java.util.Map;

import static com.gratex.bl.observability.ObservabilityOpenTelemetry.W3C_TRACEPARENT;
import static com.gratex.bl.observability.ObservabilityOpenTelemetry.W3C_TRACESTATE;

public class EventMapCarrier implements TextMapGetter<Map<String, ?>>, TextMapSetter<Map<String, ?>> {

    public static final ArrayList<String> KEYS = Lists.newArrayList(W3C_TRACEPARENT, W3C_TRACESTATE);

    public Iterable<String> keys(Map<String, ?> eventMap) {
        return KEYS;
    }

    public String get(Map<String, ?> eventMap, String key) {
        if(eventMap == null){
            return null;
        }

        if (W3C_TRACEPARENT.equals(key)) {
            return (String)eventMap.get(W3C_TRACEPARENT);
        }
        if (W3C_TRACESTATE.equals(key)) {
            return (String)eventMap.get(W3C_TRACESTATE);
        }
        return null;
    }

    public void set(Map<String, ?> eventMap, String key, String value) {
        if(eventMap == null){
            return;
        }

        Map<String, Object> em = (Map)eventMap;

        if (W3C_TRACEPARENT.equals(key)) {
            em.put(W3C_TRACEPARENT, value);
        }

        if (W3C_TRACESTATE.equals(key)) {
            em.put(W3C_TRACESTATE, value);
        }
    }
}
