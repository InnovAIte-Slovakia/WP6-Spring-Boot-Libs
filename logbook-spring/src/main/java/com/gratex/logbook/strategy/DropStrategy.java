package com.gratex.logbook.strategy;

import org.zalando.logbook.*;

import javax.annotation.Nonnull;
import java.io.IOException;

public class DropStrategy extends DefaultStrategy {
    private final int upperBoundStatus;

    public DropStrategy(int upperBoundStatus) {
        this.upperBoundStatus = upperBoundStatus;
    }

    @Override
    public void write(@Nonnull final Precorrelation precorrelation, @Nonnull final HttpRequest request, @Nonnull final Sink sink) {
        // defer decision until response is available
    }

    // drop < 100 200 300 400 > log 500
    @Override
    public void write(@Nonnull final Correlation correlation, @Nonnull final HttpRequest request, final HttpResponse response, @Nonnull final Sink sink) throws IOException {
        if (response.getStatus() < upperBoundStatus) {
            // drop
        } else {
            // log
            sink.writeBoth(correlation, request, response);
        }
    }
}
