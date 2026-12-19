package com.gratex.logbook.servlet;


import jakarta.annotation.Nullable;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.With;
import org.zalando.logbook.HttpRequest;
import org.zalando.logbook.Logbook;
import org.zalando.logbook.Strategy;
import org.zalando.logbook.servlet.FormRequestMode;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static lombok.AccessLevel.PRIVATE;

@AllArgsConstructor(access = PRIVATE)
public final class LogbookFilter implements HttpFilter {

    /**
     * Unique per instance so we don't accidentally share stages between filter
     * instances in the same chain.
     */
    protected final String responseProcessingStageName = Logbook.ResponseProcessingStage.class.getName() + "-" + UUID.randomUUID();
    protected final String responseWritingStageName = Logbook.ResponseWritingStage.class.getName() + "-" + UUID.randomUUID();
    protected final String responseWritingStageSynchronizationName = Logbook.ResponseWritingStage.class.getName() + "-Synchronization-" + UUID.randomUUID();

    private final Logbook logbook;
    private final Strategy strategy;

    @With
    private final FormRequestMode formRequestMode;

    public LogbookFilter() {
        this(Logbook.create());
    }

    public LogbookFilter(final Logbook logbook) {
        this(logbook, null);
    }

    public LogbookFilter(final Logbook logbook, @Nullable final Strategy strategy) {
        this(logbook, strategy, FormRequestMode.fromProperties());
    }

    @Override
    public void doFilter(final HttpServletRequest httpRequest, final HttpServletResponse httpResponse, final FilterChain chain) throws ServletException, IOException {
        final RemoteRequest request = new RemoteRequest(httpRequest, formRequestMode);
        final LocalResponse response = new LocalResponse(httpResponse, request.getProtocolVersion());

        chain.doFilter(request, response);

        final Logbook.ResponseWritingStage writing = (Logbook.ResponseWritingStage) request.getAttribute(responseWritingStageName);

        if (request.isAsyncStarted()) {
            return;
        }

        write(request, response, writing);
    }

    protected void write(RemoteRequest request, LocalResponse response, Logbook.ResponseWritingStage writing) throws IOException {
        final AtomicBoolean attribute = (AtomicBoolean) request.getAttribute(responseWritingStageSynchronizationName);
        if (attribute != null) {
            if (!attribute.getAndSet(true)) {
                try {
                    response.flushBuffer();
                } catch (IOException e) {
                    // ignore and try to log the response anyway
                }
                writing.write();
            }
        }
    }

    protected Logbook.RequestWritingStage process(final HttpRequest request) throws IOException {
        return strategy == null ?
                logbook.process(request) :
                logbook.process(request, strategy);
    }
}
