// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gratex.bl.boot.utils.db.DatabaseEnvironment;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.http.JsonSchemaGenerator;
import com.gratex.bl.interfaces.persistence.CoreClientFactory;
import com.gratex.bl.interfaces.persistence.JsonAppSerializer;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.EnumerablePropertySource;
import org.springframework.core.env.Environment;
import org.springframework.core.env.PropertySource;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Central access point for application settings and Spring property sources.
 *
 * <p>Configuration values are injected by Spring and then copied into
 * {@link ApplicationEnvironmentStatic} by {@link #init()}, so non-Spring code can read them without
 * an application context.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Component
public class ApplicationEnvironment extends ApplicationEnvironmentStatic
        implements EnvironmentAware, ApplicationContextAware, DatabaseEnvironment {

    /** Root Spring application context used by {@link #tctx()}. */
    @Getter static ApplicationContext applicationContext;

    /** Shared client factory for non-Spring code; registered at runtime by {@code MongoClientFactory}. */
    @Setter @Getter static CoreClientFactory clientFactory;

    /** Unmodifiable snapshot of all enumerable Spring properties. */
    @Getter static Map<String, Object> properties;

    /**
     * Supported language tags; contains only the default language when none are configured.
     */
    @Getter static List<String> allowedLanguageIds;

    /** Shared Jackson {@link ObjectMapper}. */
    @Getter static ObjectMapper objectMapper;

    /** Whether REST resource locations are absolute paths. */
    @Getter static boolean applicationUrlAbsolutePath;

    /** Maximum item count for arrays and maps in schemas and JSON. */
    @Getter static int limitMaxItems;

    /** Enum representation mode for generated JSON schemas. */
    @Getter static SchemaEnumMode schemaEnumMode;

    /** Spring environment used to enumerate property sources. */
    @Autowired
    private Environment environment;

    /** Serializer providing the shared {@link ObjectMapper}. */
    @Autowired
    private JsonAppSerializer jsonAppSerializer;

    /** Application name. */
    @Value("${application.name}")
    private String appName;

    /** Application group; falls back to the application name. */
    @Value("${application.group:}")
    private String appGroup;

    /** Whether REST resource locations should be absolute paths. */
    @Value("${application.location.201.absolute.path:false}")
    private boolean applicationUrlAbsolutePathValue;

    /** Whether error reports include stack traces. */
    @Value("${feature-flag.stacktrace-in-error-report:true}")
    private boolean reportStackTraceMode;

    /** Whether update-info reporting is enabled. */
    @Value("${application.update.info:false}")
    private boolean updateInfoMode;

    /**
     * Default locale language tag; when empty, the ID is derived from the default language.
     */
    @Value("${application.locale.default:}")
    private String defaultLocaleId;

    /** Default language tag; when empty, the JVM default is used. */
    @Value("${application.language.default:}")
    private String defaultLanguageId;

    /**
     * Supported language tags; when empty, only the default language is supported.
     */
    @Value("${application.language.supported:}")
    private String[] supportedLanguageIds;

    /** Default time-zone ID; when empty, the system default is used. */
    @Value("${application.timezone.default:}")
    private String defaultTimeZoneId;

    /** Default transaction timeout in seconds. */
    @Value("${application.transaction.timeoutInSeconds:300}")
    private int defaultTransactionTimeOut;

    /**
     * Environment type ({@code dev}, {@code uat} or {@code prod}), optionally suffixed with
     * {@code -instance}.
     */
    @Value("${feature-flag.environment-type:}")
    private String appEnvironmentType;

    /** Whether schema enums may use codes. */
    @Value("${application.schema.enum.allowCode:true}")
    private boolean schemaEnumAllowCode;

    /** Configured schema enum representation mode. */
    @Value("${application.schema.enum.mode:object}")
    private SchemaEnumMode appSchemaEnumMode;

    /** JSON schema version to generate. */
    @Value("${application.schema.version:V7}")
    private JsonSchemaGenerator.SchemaVersion schemaVersion;

    /** Maximum RQL query limit. */
    @Value("${application.rql.maxLimit:500}")
    private int queryMaxLimit;

    /** Whether development mode is requested. */
    @Value("${application.mode.dev:false}")
    private boolean appModeDev;

    /** Transaction time precision. */
    @Value("${application.datetime.precision:3}")
    private int appDateTimePrecision;

    /** Maximum item count for arrays and maps. */
    @Value("${application.limit.maxItems:512}")
    private int limitMaxItemsValue;

    /** Whether object-creation tracing is enabled. */
    @Value("${application.traceObjectCreation:false}")
    private boolean objectCreation;

    /**
     * Returns the current transaction context's language.
     *
     * @return the language, or {@code null} when the transaction context has none
     */
    @Override
    public Locale getLanguage() {
        return tctx().getLanguage();
    }

    /**
     * Sets the Spring environment used to enumerate property sources.
     *
     * @param environment the Spring environment supplied by the container
     */
    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    /**
     * Stores the root application context.
     *
     * @param applicationContext the root application context
     */
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        ApplicationEnvironment.applicationContext = applicationContext;
    }

    /**
     * Returns the current transaction context. Requires the root application context to be
     * installed.
     *
     * @return the transaction context bean
     */
    public static TransactionContext tctx() {
        return applicationContext.getBean(TransactionContext.class);
    }

    /**
     * Returns all enumerable Spring properties as a mutable map. Sources are visited in Spring's
     * precedence order (highest first) and the first value found for a key wins, matching
     * {@code Environment.getProperty(...)} / {@code @Value}.
     *
     * @return a mutable map of property name to value
     */
    public Map<String, Object> getAllKnownProperties() {
        Map<String, Object> rtn = new HashMap<>();

        if (!(environment instanceof ConfigurableEnvironment configurableEnvironment)) {
            return rtn;
        }

        for (PropertySource<?> propertySource : configurableEnvironment.getPropertySources()) {
            if (!(propertySource instanceof EnumerablePropertySource<?> eps)) {
                continue;
            }

            for (String key : eps.getPropertyNames()) {
                if (!rtn.containsKey(key)) {
                    rtn.put(key, propertySource.getProperty(key));
                }
            }
        }

        return rtn;
    }

    /**
     * Returns the supported language tags.
     *
     * @return the supported language tags, or {@code null} before initialization
     */
    public List<String> allowedLanguageIds() {
        return allowedLanguageIds;
    }

    /**
     * Initializes the static settings from the injected configuration.
     *
     * @throws IllegalArgumentException if supported languages are configured but do not include the
     *                                  default language
     * @throws java.time.DateTimeException if {@code application.timezone.default} is set but is not
     *                                     a valid zone ID
     */
    @PostConstruct
    public void init() {
        traceObjectCreation = objectCreation;

        isSpringContext = true;
        // read all available property settings into static map
        properties = Collections.unmodifiableMap(getAllKnownProperties());

        applicationUrlAbsolutePath = applicationUrlAbsolutePathValue;

        defaultTimeZone = isNotEmpty(defaultTimeZoneId) ? ZoneId.of(defaultTimeZoneId) : ZoneId.systemDefault();

        if (isNotEmpty(defaultLanguageId)) {
            defaultLanguage = Locale.forLanguageTag(defaultLanguageId);
        } else {
            defaultLanguage = Locale.getDefault();
            defaultLanguageId = defaultLanguage.toLanguageTag();
        }

        if (isNotEmpty(defaultLocaleId)) {
            defaultLocale = Locale.forLanguageTag(defaultLocaleId);
        } else {
            defaultLocale = Locale.getDefault();
            defaultLocaleId = defaultLanguage.toLanguageTag();
        }

        if (supportedLanguageIds != null && supportedLanguageIds.length > 0) {
            allowedLanguageIds = Arrays.asList(supportedLanguageIds);
            allowedLanguageIds.forEach(Locale::forLanguageTag); // validation of supported languages iso codes
            Assert.isTrue(allowedLanguageIds.contains(defaultLanguageId), "Supported languages must contain default language too");
        } else {
            allowedLanguageIds = Collections.singletonList(defaultLanguageId);
        }

        limitMaxItems = limitMaxItemsValue;

        modeDev = appModeDev;

        if (appEnvironmentType.contains("-")) {
            String[] split = appEnvironmentType.split("-");
            environmentType = split[0];
            instanceType = split[1];
        } else {
            environmentType = appEnvironmentType;
        }

        modeDebug = !"prod".equals(environmentType);

        reportStackTrace = reportStackTraceMode;

        updateInfo = updateInfoMode;

        applicationName = appName;

        applicationGroup = isNotEmpty(appGroup) ? appGroup : appName;

        schemaEnumMode = appSchemaEnumMode;

        objectMapper = jsonAppSerializer.getMapper();

        dateTimePrecision = appDateTimePrecision;
    }

    /**
     * Returns whether a string is neither {@code null} nor empty.
     *
     * @param value the value to test
     * @return {@code true} when the value has at least one character
     */
    private static boolean isNotEmpty(String value) {
        return value != null && !value.isEmpty();
    }

    /** Representation mode for enum values in generated JSON schemas. */
    public enum SchemaEnumMode {

        /**
         * Get schemas flatten enum properties into underscore-joined siblings (for example
         * {@code status_code}); other schema types still emit enum codes.
         */
        underscore,

        /**
         * Enum values are represented by the enum object: its unique-id property in non-get
         * schemas, and all properties in get schemas.
         */
        object
    }
}
