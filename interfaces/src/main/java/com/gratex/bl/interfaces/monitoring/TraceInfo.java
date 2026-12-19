// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.monitoring;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory trace buffer keyed by an arbitrary id.
 *
 * <p>Used for diagnostics: callers append {@link Record} entries to a key and later retrieve or
 * clear them. The class is a Spring component whose singleton is set in {@link #init()}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Component
public class TraceInfo {

    /** the singleton set in {@link #init()}; may be {@code null} before startup */
    private static TraceInfo traceInfo;

    /** map of trace key to its list of records */
    private final ConcurrentHashMap<String, List<Record>> records = new ConcurrentHashMap<>();

    /**
     * Stores this instance as the singleton for static access.
     */
    @PostConstruct
    public void init() {
        traceInfo = this;
    }

    /**
     * Appends a record to the trace for the given id.
     *
     * @param id trace key
     * @param o  data object to append
     */
    public static void addInfo(String id, Object o) {
        traceInfo.add(id, o);
    }

    /**
     * Replaces all records for the given id with a single new record.
     *
     * @param id trace key
     * @param o  data object to store
     * @return previous list of records, or {@code null}
     */
    public static List<Record> putInfo(String id, Object o) {
        return traceInfo.put(id, o);
    }

    /**
     * Removes all records for the given id.
     *
     * @param id trace key
     * @return the removed records, or {@code null} if none
     */
    public static List<Record> clearInfo(String id) {
        return traceInfo.clear(id);
    }

    /**
     * A single trace entry: a timestamp and the associated data object.
     */
    @Getter
    public static class Record {
        final Instant time = Instant.now();
        final Object data;

        /**
         * @param data arbitrary data object to store
         */
        public Record(Object data) {
            this.data = data;
        }
    }

    /**
     * Returns a defensive copy of the records for the given id.
     *
     * @param id trace key
     * @return copy of the records, or {@code null} if none
     */
    public List<Record> get(String id) {
        List<Record> list = records.get(id);
        return list != null ? List.copyOf(list) : null;
    }

    /**
     * Appends a record to the trace for the given id.
     *
     * @param id trace key
     * @param o  data object to append
     */
    public void add(String id, Object o) {
        List<Record> r = records.computeIfAbsent(id, k -> Collections.synchronizedList(new ArrayList<>(1)));
        r.add(new Record(o));
    }

    /**
     * Replaces all records for the given id with a single new record.
     *
     * @param id trace key
     * @param o  data object to store
     * @return previous list of records, or {@code null}
     */
    public List<Record> put(String id, Object o) {
        ArrayList<Record> l = new ArrayList<>(1);
        l.add(new Record(o));
        return records.put(id, Collections.synchronizedList(l));
    }

    /**
     * Removes and returns all records for the given id.
     *
     * @param id trace key
     * @return the removed records, or {@code null}
     */
    public List<Record> clear(String id) {
        return records.remove(id);
    }
}
