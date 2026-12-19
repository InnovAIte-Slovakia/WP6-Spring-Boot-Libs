package com.gratex.logbook.jms;

import com.gratex.logbook.LabelHelper;
import com.gratex.logbook.jms.json.JsonJmsLogFormatter;
import com.gratex.tinyloki.JsonLogCollector;
import com.gratex.tinyloki.LoggingLogMonitor;
import io.opentelemetry.api.trace.Span;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import pl.mjaron.tinyloki.*;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Slf4j
public class LokiJmsSink implements JmsSink, AutoCloseable {

    private final TinyLoki logController;
    private final JsonJmsLogFormatter logFormatter;
    private final Map<String, String> commonLabels;

    private final Duration shutdownTimeout = Duration.of(2, ChronoUnit.SECONDS);

    public LokiJmsSink(String lokiApiUrl, String labels) {
        this(lokiApiUrl, labelStringToMap(labels));
    }

    public LokiJmsSink(String lokiApiUrl, Map<String, String> commonLabels) {
        this.commonLabels = commonLabels;
        logFormatter = new JsonJmsLogFormatter();
        logController = TinyLoki
                .withUrl(lokiApiUrl + "/push")
                .withLogCollector(new JsonLogCollector())
                .withGzipLogEncoder()
                .withLogMonitor(new LoggingLogMonitor(false))
                .withThreadExecutor()
                .open();
    }

    @PreDestroy
    @Override
    public void close() {
        try {
            logController.sync((int) shutdownTimeout.toMillis());
        } catch (InterruptedException e) {
            log.error("Unable to sync loki log controller after %s seconds");
        }
        logController.close();
//        try {
//            logController.closeSync((int) shutdownTimeout.toMillis());
//        } catch (InterruptedException e) {
//            throw new RuntimeException("Unable to close loki log controller after %s seconds".formatted(shutdownTimeout), e);
//        }
    }

    private static Map<String, String> labelStringToMap(String labelsString) {
        Map<String, String> labels = new HashMap<>();
        Arrays.stream(labelsString.split(",")).forEach(v -> {
            String[] kv = v.split("=");
            if (kv.length != 2)
                return;
            labels.put(kv[0].trim(), kv[1].trim());
        });
        return labels;
    }

    private final Set<String> COPY_KEY_SET = Set.of("origin", "type", "jmsType", "destination",
            "destinationName", "replyToDestination", "replyToDestinationName", "redelivered", "deliveryMode");


    @Override
    public void write(JmsMessage message) throws Exception {
        Optional<Span> span = Optional.ofNullable(Span.current());
        Map<String, String> labels = new HashMap<>();
        Map<String, Object> dataMap = logFormatter.prepare(message);

        labels.put("log_type", LabelHelper.LogType.AUDIT);
        labels.put("transport", LabelHelper.Protocol.JMS);

        dataMap.entrySet().stream().filter(e -> COPY_KEY_SET.contains(e.getKey()) && e.getValue() != null)
                .forEach(e -> labels.put(e.getKey(), e.getValue().toString()));

        span.ifPresent(s -> {
            dataMap.put("spanId", s.getSpanContext().getSpanId());
            dataMap.put("traceId", s.getSpanContext().getTraceId());
        });

        String data = logFormatter.format(dataMap);

        // remove nulls and empty labels ...
        labels.entrySet().removeIf(LabelHelper::removeEmptyEntry);

        StreamBuilder sb = logController.stream()
                .l(commonLabels)
                .l(labels)
                .l(Labels.LEVEL, LabelHelper.Level.INFO);

        ILogStream ls = sb.open();
        ls.log(Instant.now().toEpochMilli() * Utils.Nanoseconds.MILLISECOND, data);
        ls.release();
    }
}
