package com.gratex.otel.extension;

import com.google.auto.service.AutoService;
import io.opentelemetry.javaagent.extension.instrumentation.InstrumentationModule;
import io.opentelemetry.javaagent.extension.instrumentation.TypeInstrumentation;

import java.util.Collections;
import java.util.List;

/**
 * Instrumentation module that registers our custom HTTP server span name customization.
 * This is automatically discovered and loaded by the OpenTelemetry Java agent.
 */
@AutoService(InstrumentationModule.class)
public class CustomInstrumentationModule extends InstrumentationModule {

    public CustomInstrumentationModule() {
        super("http-server-span-customization", "http-server-span-customization-1.0");
    }
    
    @Override
    public List<TypeInstrumentation> typeInstrumentations() {
        return Collections.singletonList(new HttpServerSpanNameCustomizationInstrumentation());
    }
}
