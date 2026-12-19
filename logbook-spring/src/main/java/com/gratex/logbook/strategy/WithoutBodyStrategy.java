package com.gratex.logbook.strategy;

import org.zalando.logbook.HttpRequest;
import org.zalando.logbook.HttpResponse;
import org.zalando.logbook.Strategy;

import javax.annotation.Nonnull;
import java.io.IOException;

public class WithoutBodyStrategy extends DefaultStrategy {

    private final Mode mode;

    public enum Mode {
        request,
        response
    }

    public WithoutBodyStrategy(Mode mode) {
        this.mode = mode;
    }

    @Override
    public HttpRequest process(@Nonnull final HttpRequest request) throws IOException {
        if (mode == null || mode == Mode.request) {
            return request.withoutBody();
        }
        return super.process(request);
    }

    @Override
    public HttpResponse process(@Nonnull final HttpRequest request, @Nonnull final HttpResponse response) throws IOException {
        if (mode == null || mode == Mode.response) {
            return response.withoutBody();
        }
        return super.process(request, response);
    }

}

