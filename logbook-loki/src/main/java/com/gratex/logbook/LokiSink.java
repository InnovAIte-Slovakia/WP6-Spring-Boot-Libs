package com.gratex.logbook;

import com.gratex.logbook.servlet.LogbookHandlerInterceptor;
import com.gratex.tinyloki.JsonLogCollector;
import com.gratex.tinyloki.LoggingLogMonitor;
import io.opentelemetry.api.trace.Span;
import jakarta.annotation.PreDestroy;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.zalando.logbook.*;
import org.zalando.logbook.json.JsonHttpLogFormatter;
import pl.mjaron.tinyloki.*;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Slf4j
@Component
public class LokiSink implements Sink, AutoCloseable {

    private final TinyLoki logController;
    private final JsonHttpLogFormatter logFormatter;
    private final Map<String, String> commonLabels;

    private final Duration shutdownTimeout = Duration.of(2, ChronoUnit.SECONDS);

    public LokiSink(String lokiApiUrl, String labels) {
        this(lokiApiUrl, labelStringToMap(labels));
    }

    public LokiSink(String lokiApiUrl, Map<String, String> commonLabels) {
        this.commonLabels = commonLabels;
        logFormatter = new JsonHttpLogFormatter();
        logController = TinyLoki
                .withUrl(lokiApiUrl + "/push")
                .withLogCollector(new JsonLogCollector())
                .withGzipLogEncoder()
                .withLogMonitor(new LoggingLogMonitor(false))
                //.withVerboseLogMonitor()
                .withThreadExecutor()
                .open();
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

    @PreDestroy
    @Override
    public void close()  {
        try {
            logController.sync((int)shutdownTimeout.toMillis());
        } catch (InterruptedException e) {
            log.error("Unable to sync loki log controller after %s seconds");
        }
        logController.close();

//        try {
//            logController.closeSync((int) Duration.of(10, ChronoUnit.SECONDS).toMillis());
//        } catch (InterruptedException e) {
//            throw new RuntimeException("Unable to close loki log controller after %s seconds".formatted(shutdownTimeout), e);
//        }
    }

    @Override
    public void write(Precorrelation precorrelation, @Nonnull HttpRequest request) throws IOException {
        final String correlationId = precorrelation.getId();
        Optional<Span> span = Optional.ofNullable(Span.current());

        Map<String, Object> dataMap = logFormatter.prepare(precorrelation, request);
        Map<String, String> labels = new HashMap<>();
        labels.put("log_type", LabelHelper.LogType.AUDIT);
        labels.put("transport", LabelHelper.Protocol.HTTP);
        labels.put("origin", LabelHelper.requestOrigin(request.getOrigin()));
        labels.put("type", "request");

        labels.put("protocol", request.getProtocolVersion());
        labels.put("method", request.getMethod());
        labels.put("host", request.getHost());
        labels.put("scheme", request.getScheme());

        preparePort(request).ifPresent(port -> labels.put("port", port));

        dataMap.put("origin", LabelHelper.requestOrigin(request.getOrigin())); // replace terminology
        dataMap.put("path", request.getPath());
        dataMap.put("uri", request.getRequestUri());
        dataMap.put("remote", request.getRemote());
        dataMap.put("correlation", correlationId);

        HttpRequest origRequest = unwrapRequest(request);
        if (origRequest instanceof HttpServletRequest httpServletRequest) {
            String route = (String) httpServletRequest.getAttribute(LogbookHandlerInterceptor.HTTP_ROUTE_ATTRIBUTE);
            if (route != null) {
                labels.put("route", route);
            }
        }

        span.ifPresent(s -> {
            dataMap.put("spanId", s.getSpanContext().getSpanId());
            dataMap.put("traceId", s.getSpanContext().getTraceId());
        });

        String data = logFormatter.format(dataMap);

        // remove nulls and empty labels ...
        labels.entrySet().removeIf(LabelHelper::removeEmptyEntry);

        ILogStream ls = logController.stream()
                .info()
                .l(commonLabels)
                .l(labels)
                .open();

        log(ls, precorrelation.getStart().toEpochMilli() * Utils.Nanoseconds.MILLISECOND, data);
    }

    private static HttpRequest unwrapRequest(HttpRequest request) {
        HttpRequest req = request;
        while (req instanceof ForwardingHttpRequest fwdRequest) {
            req = fwdRequest.delegate();
        }
        return req;
    }

    @Override
    public void write(@Nonnull Correlation correlation, HttpRequest request, @Nonnull HttpResponse response) throws IOException {
        Optional<Span> span = Optional.ofNullable(Span.current());
        Map<String, String> labels = new HashMap<>();
        Map<String, Object> dataMap = logFormatter.prepare(correlation, response);

        labels.put("log_type", LabelHelper.LogType.AUDIT);
        labels.put("origin", LabelHelper.responseOrigin(response.getOrigin()));
        labels.put("type", "response");

        labels.put("protocol", response.getProtocolVersion());
        labels.put("method", request.getMethod());
        labels.put("host", request.getHost());
        labels.put("scheme", request.getScheme());

        dataMap.put("origin", LabelHelper.responseOrigin(response.getOrigin())); // replace terminology
        dataMap.put("duration", Long.toString(correlation.getDuration().toMillis()));
        dataMap.put("uri", request.getRequestUri());
        dataMap.put("path", request.getPath());
        dataMap.put("remote", request.getRemote());
        dataMap.put("correlation", correlation.getId());

        HttpRequest origRequest = unwrapRequest(request);
        if (origRequest instanceof HttpServletRequest httpServletRequest) {
            String route = (String) httpServletRequest.getAttribute(LogbookHandlerInterceptor.HTTP_ROUTE_ATTRIBUTE);
            if (route != null) {
                labels.put("route", route);
            }
        }

        labels.put("scheme", request.getScheme());
        labels.put("status", Integer.toString(response.getStatus()));

        span.ifPresent(s -> {
            dataMap.put("spanId", s.getSpanContext().getSpanId());
            dataMap.put("traceId", s.getSpanContext().getTraceId());
        });

        String data = logFormatter.format(dataMap);

        int status = response.getStatus();
        StreamBuilder sb = logController.stream()
                .l(commonLabels)
                .l(labels);
        if (status >= 400 && status < 500) {
            sb.l(Labels.LEVEL, LabelHelper.Level.ERROR);
        } else if (status >= 500) {
            sb.l(Labels.LEVEL, LabelHelper.Level.ERROR);
        } else {
            sb.l(Labels.LEVEL, LabelHelper.Level.INFO);
        }

        ILogStream ls = sb.open();
        log(ls, correlation.getEnd().toEpochMilli() * Utils.Nanoseconds.MILLISECOND, data);
    }

    private void log(ILogStream ls, long time, String data) {
        try {
            ls.log(time, data);
            ls.release();
        } catch (Exception e) {
            log.warn("Unable to send data to Loki", e);
        } finally {
            if (ls != null)
                ls.release();
        }
    }

    private Optional<String> preparePort(final HttpRequest request) {
        if (request.getPort().isEmpty())
            return Optional.empty();
        int port = request.getPort().get();
        if (isNotStandardPort(request.getScheme(), port)) {
            return Optional.of(Integer.toString(port));
        }
        return Optional.empty();
    }

    private static boolean isNotStandardPort(final String scheme, final int port) {
        return ("http".equals(scheme) && port != 80) ||
                ("https".equals(scheme) && port != 443);
    }

    private Optional<Map<String, List<String>>> prepareHeaders(final HttpMessage message) {
        final Map<String, List<String>> headers = message.getHeaders();
        return Optional.ofNullable(headers.isEmpty() ? null : headers);
    }
}
