// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.application

import com.fasterxml.jackson.databind.ObjectMapper
import com.gratex.bl.database.DbNameResolver
import groovy.transform.CompileStatic

import java.time.ZoneId

/**
 * Test helper for setting the process-wide static state of {@link ApplicationEnvironment} and
 * {@link ApplicationEnvironmentStatic}.
 *
 * <p>Tests in other packages and modules need this helper because the static fields are
 * package-private. It changes state only and does not save or restore it, so callers must restore
 * the previous values to avoid leaking state between tests.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 *
 * @see ApplicationEnvironment
 * @see ApplicationEnvironmentStatic
 */
@CompileStatic
final class ApplicationEnvironmentTestSupport {

    static void setApplicationGroup(String v) {
        ApplicationEnvironmentStatic.applicationGroup = v
    }

    static void setModeDebug(boolean v) {
        ApplicationEnvironmentStatic.modeDebug = v
    }

    static void setIsSpringContext(boolean v) {
        ApplicationEnvironmentStatic.isSpringContext = v
    }

    static void setDefaultLanguage(Locale v) {
        ApplicationEnvironmentStatic.defaultLanguage = v
    }

    static void setDefaultLocale(Locale v) {
        ApplicationEnvironmentStatic.defaultLocale = v
    }

    static void setDateTimePrecision(int v) {
        ApplicationEnvironmentStatic.dateTimePrecision = v
    }

    static void setDbNameResolver(DbNameResolver v) {
        ApplicationEnvironmentStatic.dbNameResolver = v
    }

    static void setDefaultTimeZone(ZoneId v) {
        ApplicationEnvironmentStatic.defaultTimeZone = v
    }

    static void setAllowedLanguageIds(List<String> v) {
        ApplicationEnvironment.allowedLanguageIds = v
    }

    static void setObjectMapper(ObjectMapper v) {
        ApplicationEnvironment.objectMapper = v
    }

    static void setLimitMaxItems(int v) {
        ApplicationEnvironment.limitMaxItems = v
    }
}
