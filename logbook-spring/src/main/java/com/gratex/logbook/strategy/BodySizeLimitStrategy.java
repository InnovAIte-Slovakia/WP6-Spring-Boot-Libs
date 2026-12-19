package com.gratex.logbook.strategy;

import com.gratex.logbook.FilteredHttpRequest;
import com.gratex.logbook.FilteredHttpResponse;
import org.springframework.util.unit.DataSize;
import org.zalando.logbook.HeaderFilter;
import org.zalando.logbook.HttpRequest;
import org.zalando.logbook.HttpResponse;
import org.zalando.logbook.Strategy;
import org.zalando.logbook.core.BodyFilters;

import javax.annotation.Nonnull;
import java.io.IOException;

public class BodySizeLimitStrategy extends DefaultStrategy {

    private final Mode mode;
    private final long limit;

    private final HeaderFilter headerFilter;

    public enum Mode {request, response}

    public BodySizeLimitStrategy(Mode mode, String limit, HeaderFilter headerFilter) {
        this(mode, DataSize.parse(limit.trim().toUpperCase()).toBytes(), headerFilter);
    }

    public BodySizeLimitStrategy(Mode mode, long limit, HeaderFilter headerFilter) {
        this.mode = mode;
        this.limit = limit;
        this.headerFilter = headerFilter;
    }

    @Override
    public HttpRequest process(@Nonnull final HttpRequest request) throws IOException {
        if ((mode == null || mode == Mode.request)) {
            FilteredHttpRequest filteredHttpRequest = new FilteredHttpRequest(request.withBody(), request.getQuery(), request.getPath(), BodyFilters.truncate((int) limit), request.getHeaders());
            return filteredHttpRequest.withBody();
        }
        return super.process(request);
    }

    @Override
    public HttpResponse process(@Nonnull final HttpRequest request, @Nonnull final HttpResponse response) throws IOException {
        if ((mode == null || mode == Mode.response)) {
            FilteredHttpResponse filteredHttpResponse = new FilteredHttpResponse(response.withBody(), headerFilter, BodyFilters.truncate((int) limit));
            return filteredHttpResponse.withBody();
        }
        return super.process(request, response);
    }

}
