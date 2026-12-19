/**
 * OpenTelemetry Java agent extension for customizing HTTP server span names.
 * 
 * <p>This extension enables route-based naming for HTTP server spans, which means
 * span names will use the route template (e.g., "GET /api/users/{id}") instead of
 * the actual path (e.g., "GET /api/users/123").</p>
 * 
 * <p>The extension is loaded automatically by the OpenTelemetry Java agent via
 * the Service Provider Interface (SPI) mechanism.</p>
 * 
 * <h2>Configuration</h2>
 * <p>The extension behavior can be controlled via environment variables:</p>
 * <ul>
 *   <li><code>OTEL_INSTRUMENTATION_HTTP_SERVER_ROUTE_BASED_NAMING=true</code> - 
 *       Enables route-based naming (set by this extension)</li>
 *   <li><code>OTEL_JAVAAGENT_EXTENSIONS=/path/to/extension.jar</code> - 
 *       Path to this extension JAR</li>
 * </ul>
 * 
 * <h2>Usage</h2>
 * <p>To use this extension:</p>
 * <ol>
 *   <li>Build the extension JAR: <code>./gradlew :otel-extension:jar</code></li>
 *   <li>Include it in your Docker image</li>
 *   <li>Set the OTEL_JAVAAGENT_EXTENSIONS environment variable</li>
 *   <li>Start your application with the OpenTelemetry Java agent</li>
 * </ol>
 * 
 * @see com.gratex.otel.extension.HttpServerSpanCustomizer
 */
package com.gratex.otel.extension;
