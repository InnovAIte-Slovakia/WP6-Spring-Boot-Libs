package com.gratex.logbook.strategy;

import org.zalando.logbook.*;
import org.zalando.logbook.common.Glob;

import java.io.IOException;
import java.util.Map;
import java.util.function.Predicate;

import static java.util.Objects.requireNonNull;

public class RuleStrategy extends DefaultStrategy {
    private final String pattern;
    private final Predicate<String> predicate;
    private final HeaderFilter headerFilter;
    private final Strategy strategy;

    public RuleStrategy(String pattern, Map<String, String> data, HeaderFilter headerFilter) {
        this.pattern = requireNonNull(pattern, "pattern should not be null");
        this.predicate = Glob.compile(pattern);
        this.headerFilter = headerFilter;
        Map<String, String> strategyData = (Map<String, String>) requireNonNull(data, "strategy should not be null");
        String strategyName = requireNonNull(strategyData.get("name"), "strategy name should not be null");
        this.strategy = strategy(strategyName, strategyData);
    }

    public boolean isApplicable(final HttpRequest request) {
        String toMatch = pattern.startsWith("/") ? request.getPath() : request.getRequestUri();
        return predicate.test(toMatch);
    }

    private Strategy strategy(String name, Map<String, String> strategyData) {
        return switch (name) {
            case "drop" -> new DropStrategy(Integer.parseInt(strategyData.getOrDefault("status-less-than", "500")));
            case "without-body" -> new WithoutBodyStrategy(WithoutBodyStrategy.Mode.valueOf(strategyData.get("mode")));
            case "body-size-limit" -> new BodySizeLimitStrategy(BodySizeLimitStrategy.Mode.valueOf(strategyData.get("mode")),
                    requireNonNull(strategyData.get("max-body-size"), "max body size limit is required"),
                    headerFilter
            );
            default -> throw new IllegalArgumentException("Unsupported strategy " + name);
        };
    }

    public HttpRequest process(final HttpRequest request) throws IOException {
        return strategy.process(request);
    }

    public HttpResponse process(final HttpRequest request, final HttpResponse response) throws IOException {
        return strategy.process(request, response);
    }

    @Override
    public void write(Precorrelation precorrelation, HttpRequest request, Sink sink) throws IOException {
        strategy.write(precorrelation, request, sink);
    }

    @Override
    public void write(Correlation correlation, HttpRequest request, HttpResponse response, Sink sink) throws IOException {
        strategy.write(correlation, request, response, sink);
    }

    public static void main(String[] args) {
        var p = Glob.compile("**/services/DowntimeOfSupplyAndDeliveryPoints?wsdl");
        if (p.test("https://service.example.com/services/DowntimeOfSupplyAndDeliveryPoints?wsdl")) {
            System.out.println("matched");
        }
    }
}
