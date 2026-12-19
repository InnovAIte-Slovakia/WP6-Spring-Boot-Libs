package com.gratex.logbook.strategy;

import org.zalando.logbook.*;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.util.List;

public class RuleListStrategy extends DefaultStrategy {

    private final List<RuleStrategy> ruleList;

    public RuleListStrategy(List<RuleStrategy> ruleList) {
        this.ruleList = ruleList;
    }

    @Override
    public HttpRequest process(final HttpRequest request) throws IOException {
        for (RuleStrategy rs : ruleList) {
            if (rs.isApplicable(request)) {
                return rs.process(request);
            }
        }
        return super.process(request);
    }

    @Override
    public HttpResponse process(final HttpRequest request, final HttpResponse response) throws IOException {
        for (RuleStrategy rs : ruleList) {
            if (rs.isApplicable(request)) {
                return rs.process(request, response);
            }
        }
        return super.process(request, response);
    }

    @Override
    public void write(@Nonnull Precorrelation precorrelation, @Nonnull HttpRequest request, @Nonnull Sink sink) throws IOException {
        for (RuleStrategy rs : ruleList) {
            if (rs.isApplicable(request)) {
                rs.write(precorrelation, request, sink);
                return;
            }
        }

        super.write(precorrelation, request, sink);
    }

    @Override
    public void write(@Nonnull Correlation correlation, @Nonnull HttpRequest request, @Nonnull HttpResponse response, @Nonnull Sink sink) throws IOException {
        for (RuleStrategy rs : ruleList) {
            if (rs.isApplicable(request)) {
                rs.write(correlation, request, response, sink);
                return;
            }
        }

        super.write(correlation, request, response, sink);
    }
}
