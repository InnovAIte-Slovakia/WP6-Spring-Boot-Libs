package com.gratex.otel.extension;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.context.Context;
import io.opentelemetry.javaagent.extension.instrumentation.TypeInstrumentation;
import io.opentelemetry.javaagent.extension.instrumentation.TypeTransformer;
import net.bytebuddy.asm.Advice;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;

import static net.bytebuddy.matcher.ElementMatchers.*;

/**
 * Instrumentation that customizes HTTP server span names by updating them
 * after the route has been determined.
 * 
 * This hooks into Spring MVC's DispatcherServlet to update span names
 * with a mix of templates and actual values based on configuration.
 */
public class HttpServerSpanNameCustomizationInstrumentation implements TypeInstrumentation {
    
    @Override
    public ElementMatcher<TypeDescription> typeMatcher() {
        // Match Spring MVC's DispatcherServlet
        return named("org.springframework.web.servlet.DispatcherServlet");
    }
    
    @Override
    public void transform(TypeTransformer transformer) {
        // Hook into the doDispatch method which is called after route matching
        transformer.applyAdviceToMethod(
            named("doDispatch")
                .and(takesArguments(2))
                .and(takesArgument(0, named("javax.servlet.http.HttpServletRequest")))
                .and(takesArgument(1, named("javax.servlet.http.HttpServletResponse"))),
            this.getClass().getName() + "$UpdateSpanNameAdvice"
        );
    }
    
    @SuppressWarnings("unused")
    public static class UpdateSpanNameAdvice {
        
        @Advice.OnMethodExit(onThrowable = Throwable.class, suppress = Throwable.class)
        public static void onExit(
            @Advice.Argument(0) Object request,
            @Advice.Thrown Throwable throwable
        ) {
            try {
                Span currentSpan = Span.current();
                if (currentSpan == null) {
                    return;
                }
                
                // Extract request details using reflection
                String method = getMethod(request);
                String requestURI = getRequestURI(request);
                
                if (method == null || requestURI == null) {
                    return;
                }
                
                // Try to get the matched pattern from Spring
                Object bestMatchingPattern = getAttribute(request, "org.springframework.web.servlet.HandlerMapping.bestMatchingPattern");
                
                if (bestMatchingPattern != null) {
                    String pattern = bestMatchingPattern.toString();
                    String customizedName = SpanNameCustomizer.customizeSpanName(method, pattern, requestURI);
                    currentSpan.updateName(customizedName);
                }
                
            } catch (Exception e) {
                // Silently ignore errors to avoid breaking the application
            }
        }
        
        private static String getMethod(Object request) {
            try {
                return (String) request.getClass().getMethod("getMethod").invoke(request);
            } catch (Exception e) {
                return null;
            }
        }
        
        private static String getRequestURI(Object request) {
            try {
                return (String) request.getClass().getMethod("getRequestURI").invoke(request);
            } catch (Exception e) {
                return null;
            }
        }
        
        private static String getServletPath(Object request) {
            try {
                return (String) request.getClass().getMethod("getServletPath").invoke(request);
            } catch (Exception e) {
                return null;
            }
        }
        
        private static Object getAttribute(Object request, String name) {
            try {
                return request.getClass().getMethod("getAttribute", String.class).invoke(request, name);
            } catch (Exception e) {
                return null;
            }
        }
    }
}
