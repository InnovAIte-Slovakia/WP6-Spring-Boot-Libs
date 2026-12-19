// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.application;

import com.gratex.bl.database.DbNameResolver;
import lombok.Getter;
import lombok.Setter;

import java.time.ZoneId;
import java.util.Locale;

/**
 * Holds process-wide application settings for non-Spring code.
 *
 * <p>Values are populated by {@link ApplicationEnvironment} during initialization. Application
 * code should read them through the generated getters; the owning bean and same-package tests write
 * them directly.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public class ApplicationEnvironmentStatic {

    /** Default application language; the JVM default locale when unset. */
    @Getter static Locale defaultLanguage;

    /** Fallback locale for transaction contexts that receive no locale; the JVM default when unset. */
    @Getter static Locale defaultLocale;

    /** Default application time zone; the system default when unset. */
    @Getter static ZoneId defaultTimeZone;

    /** Whether the Spring context and the static settings are initialized. */
    @Getter static boolean isSpringContext;

    /** Whether development mode is enabled. */
    @Getter static boolean modeDev;

    /** Whether the environment is not {@code prod}. */
    @Getter static boolean modeDebug;

    /** Whether object-creation tracing is enabled. */
    @Getter static boolean traceObjectCreation;

    /** Environment type from {@code feature-flag.environment-type} (the part before the first dash). */
    @Getter static String environmentType;

    /**
     * Instance type (the second dash-separated part of {@code feature-flag.environment-type}); not
     * cleared on re-initialization.
     */
    @Getter static String instanceType;

    /** Application name. */
    @Getter static String applicationName;

    /** Application group; defaults to the application name. */
    @Getter static String applicationGroup;

    /** Whether error reports include stack traces. */
    @Getter static boolean reportStackTrace;

    /** Resolver for database names; registered at runtime by {@code MongoClientFactory}. */
    @Getter @Setter static DbNameResolver dbNameResolver;

    /**
     * Transaction time precision: {@code 3} truncates to milliseconds, {@code 6} to microseconds,
     * and any other value leaves the time untruncated.
     */
    @Getter static int dateTimePrecision;

    /** Whether update-info reporting is enabled. */
    @Getter static boolean updateInfo;
}
