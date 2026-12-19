package com.gratex.bl.application

import com.fasterxml.jackson.databind.ObjectMapper
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.persistence.JsonAppSerializer
import groovy.transform.CompileStatic
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.AutoClose
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.BeanCreationException
import org.springframework.context.annotation.AnnotationConfigUtils
import org.springframework.context.support.GenericApplicationContext
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer
import org.springframework.core.env.MapPropertySource
import org.springframework.core.env.PropertiesPropertySource

import java.lang.reflect.Field
import java.lang.reflect.Modifier
import java.time.ZoneId
import java.util.function.Supplier

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.when

/**
 * Context-level characterization test for the current ApplicationEnvironment behaviour.
 *
 * It starts a small Spring context with the real ApplicationEnvironment bean, a stub
 * JsonAppSerializer and a mocked TransactionContext. It intentionally pins current behaviour,
 * including the known timezone and locale fallback quirks.
 */
@CompileStatic
class ApplicationEnvironmentTest {

    private static final String FIXTURE = 'application-environment-test.properties'

    @AutoClose
    private GenericApplicationContext context

    private Map<Field, Object> staticSnapshot

    @BeforeEach
    void captureEnvironmentStatics() {
        staticSnapshot = new LinkedHashMap<>()
        for (Field field : trackedStaticFields()) {
            field.setAccessible(true)
            staticSnapshot.put(field, field.get(null))
        }
        ApplicationEnvironmentStatic.instanceType = null
    }

    @AfterEach
    void restoreEnvironmentStatics() {
        if (staticSnapshot != null) {
            for (Map.Entry<Field, Object> entry : staticSnapshot.entrySet()) {
                entry.key.setAccessible(true)
                entry.key.set(null, entry.value)
            }
            staticSnapshot = null
        }
    }

    @Test
    void bindsConfiguredValuesAndMirrorsThemIntoStatics() {
        ApplicationEnvironment appEnv = startEnvironment()

        assertEquals('gko', appEnv.appName)
        assertEquals('gko', ApplicationEnvironmentStatic.applicationName)
        assertEquals('gko-group', appEnv.appGroup)
        assertEquals('gko-group', ApplicationEnvironmentStatic.applicationGroup)
        assertTrue(appEnv.applicationUrlAbsolutePathValue)
        assertTrue(ApplicationEnvironment.applicationUrlAbsolutePath)
        assertFalse(appEnv.reportStackTraceMode)
        assertFalse(ApplicationEnvironmentStatic.reportStackTrace)
        assertTrue(appEnv.updateInfoMode)
        assertTrue(ApplicationEnvironmentStatic.updateInfo)
        assertEquals('sk-SK', appEnv.defaultLocaleId)
        assertEquals(Locale.forLanguageTag('sk-SK'), ApplicationEnvironmentStatic.defaultLocale)
        assertEquals('sk-SK', appEnv.defaultLanguageId)
        assertEquals(Locale.forLanguageTag('sk-SK'), ApplicationEnvironmentStatic.defaultLanguage)
        assertEquals(ZoneId.of('Europe/Bratislava'), ApplicationEnvironmentStatic.defaultTimeZone)
        assertEquals(42, appEnv.defaultTransactionTimeOut)
        assertEquals(64, ApplicationEnvironment.limitMaxItems)
        assertTrue(ApplicationEnvironmentStatic.traceObjectCreation)
        assertEquals('uat', ApplicationEnvironmentStatic.environmentType)
        assertEquals('eu', ApplicationEnvironmentStatic.instanceType)
        assertTrue(ApplicationEnvironmentStatic.modeDebug)
        assertTrue(ApplicationEnvironmentStatic.modeDev)
        assertEquals(ApplicationEnvironment.SchemaEnumMode.underscore, ApplicationEnvironment.schemaEnumMode)
        assertEquals(ApplicationEnvironment.SchemaEnumMode.underscore, appEnv.appSchemaEnumMode)
        assertFalse(appEnv.schemaEnumAllowCode)
        assertEquals(JsonSchemaGenerator.SchemaVersion.V3, appEnv.schemaVersion)
        assertEquals(77, appEnv.queryMaxLimit)
        assertEquals(6, ApplicationEnvironmentStatic.dateTimePrecision)
        assertSame(appEnv.jsonAppSerializer.mapper, ApplicationEnvironment.objectMapper)
        assertSame(context, ApplicationEnvironment.applicationContext)
        assertEquals(['sk-SK', 'en-US'], appEnv.allowedLanguageIds())
        assertEquals(['sk-SK', 'en-US'], ApplicationEnvironment.getAllowedLanguageIds())
        assertEquals('gko', ApplicationEnvironment.properties['application.name'])
        assertEquals('gko', appEnv.getAllKnownProperties()['application.name'])
        assertTrue(ApplicationEnvironmentStatic.isSpringContext())
    }

    @Test
    void appliesDefaultsForMissingOptionalProperties() {
        ApplicationEnvironment appEnv = startEnvironment(['application.name': 'gko'] as Map<String, Object>, false)

        assertEquals(Locale.default, ApplicationEnvironmentStatic.defaultLanguage)
        assertEquals(Locale.default, ApplicationEnvironmentStatic.defaultLocale)
        assertEquals(ZoneId.systemDefault(), ApplicationEnvironmentStatic.defaultTimeZone)
        assertEquals(512, ApplicationEnvironment.limitMaxItems)
        assertEquals(300, appEnv.defaultTransactionTimeOut)
        assertEquals(3, ApplicationEnvironmentStatic.dateTimePrecision)
        assertEquals(500, appEnv.queryMaxLimit)
        assertFalse(ApplicationEnvironmentStatic.updateInfo)
        assertTrue(ApplicationEnvironmentStatic.reportStackTrace)
        assertFalse(ApplicationEnvironmentStatic.traceObjectCreation)
        assertTrue(ApplicationEnvironmentStatic.modeDebug)
        assertFalse(ApplicationEnvironmentStatic.modeDev)
        assertEquals('', ApplicationEnvironmentStatic.environmentType)
        assertNull(ApplicationEnvironmentStatic.instanceType)
        assertEquals(ApplicationEnvironment.SchemaEnumMode.object, ApplicationEnvironment.schemaEnumMode)
        assertEquals(JsonSchemaGenerator.SchemaVersion.V7, appEnv.schemaVersion)
        assertTrue(appEnv.schemaEnumAllowCode)
        assertEquals('gko', ApplicationEnvironmentStatic.applicationGroup)
        assertFalse(ApplicationEnvironment.applicationUrlAbsolutePath)
        assertEquals([ApplicationEnvironmentStatic.defaultLanguage.toLanguageTag()],
                ApplicationEnvironment.getAllowedLanguageIds())
    }

    @Test
    void ignoresTheCamelCaseTimeZoneKeyUsedInApplicationProperties() {
        startEnvironment([
                'application.name'            : 'gko',
                'application.timeZone.default': 'Europe/Bratislava'
        ] as Map<String, Object>, false)

        // QUIRK: @Value reads application.timezone.default, but config files use application.timeZone.default.
        assertEquals(ZoneId.systemDefault(), ApplicationEnvironmentStatic.defaultTimeZone)
    }

    @Test
    void honoursTheLowercaseTimeZoneKeyReadByValue() {
        startEnvironment([
                'application.name'            : 'gko',
                'application.timezone.default': 'Europe/Bratislava'
        ] as Map<String, Object>, false)

        assertEquals(ZoneId.of('Europe/Bratislava'), ApplicationEnvironmentStatic.defaultTimeZone)
    }

    @Test
    void localeIdFallsBackToTheDefaultLanguageTagWhenLocaleIsMissing() {
        ApplicationEnvironment appEnv = startEnvironment([
                'application.name'            : 'gko',
                'application.language.default': 'sk-SK'
        ] as Map<String, Object>, false)

        // QUIRK: defaultLocale stays the JVM default, but defaultLocaleId is taken from defaultLanguage.
        assertEquals(Locale.default, ApplicationEnvironmentStatic.defaultLocale)
        assertEquals('sk-SK', appEnv.defaultLocaleId)
    }

    @Test
    void rejectsSupportedLanguagesWithoutTheDefaultLanguage() {
        BeanCreationException ex = assertThrows(BeanCreationException) {
            startEnvironment([
                    'application.name'              : 'gko',
                    'application.language.default'  : 'en',
                    'application.language.supported': 'sk'
            ] as Map<String, Object>, false)
        }

        assertTrue(ex.rootCause instanceof IllegalArgumentException)
        assertTrue(ex.rootCause.message.contains('Supported languages must contain default language'))
    }

    @Test
    void environmentTypeUsesOnlyTheFirstTwoDashSeparatedSegments() {
        startEnvironment([
                'application.name'             : 'gko',
                'feature-flag.environment-type': 'uat-eu-west'
        ] as Map<String, Object>, false)

        // QUIRK: split('-') returns three parts, but only parts[0] and parts[1] are used.
        assertEquals('uat', ApplicationEnvironmentStatic.environmentType)
        assertEquals('eu', ApplicationEnvironmentStatic.instanceType)
    }

    @Test
    void languageDelegatesToTheTransactionContextBean() {
        ApplicationEnvironment appEnv = startEnvironment(['application.name': 'gko'] as Map<String, Object>, false)
        TransactionContext tctx = context.getBean(TransactionContext)
        assertSame(tctx, ApplicationEnvironment.tctx())
        when(tctx.getLanguage()).thenReturn(Locale.forLanguageTag('de-DE'))

        assertEquals(Locale.forLanguageTag('de-DE'), appEnv.getLanguage())
    }

    @Test
    void allKnownPropertiesFlattensEnumerablePropertySources() {
        ApplicationEnvironment appEnv = startEnvironment([
                'application.name': 'gko',
                'custom.flag'     : 'on'
        ] as Map<String, Object>, false)

        Map<String, Object> all = appEnv.getAllKnownProperties()
        assertEquals('gko', all['application.name'])
        assertEquals('on', all['custom.flag'])
        assertEquals('gko', ApplicationEnvironment.properties['application.name'])
        assertEquals('on', ApplicationEnvironment.properties['custom.flag'])
    }

    @Test
    void modeDebugIsFalseForProdEnvironment() {
        startEnvironment([
                'application.name'             : 'gko',
                'feature-flag.environment-type': 'prod-eu'
        ] as Map<String, Object>, false)

        assertEquals('prod', ApplicationEnvironmentStatic.environmentType)
        assertEquals('eu', ApplicationEnvironmentStatic.instanceType)
        assertFalse(ApplicationEnvironmentStatic.modeDebug)
    }

    /**
     * Pins that {@link ApplicationEnvironment#getAllKnownProperties()} keeps Spring's precedence:
     * for a key present in several sources the highest-precedence value wins, matching
     * {@code Environment.getProperty(...)} / {@code @Value}.
     */
    @Test
    void allKnownPropertiesLetsTheHighestPrecedenceSourceWin() {
        // fixture sets application.group = 'gko-group'
        // overrides set application.group = 'override-group' (higher precedence)
        ApplicationEnvironment appEnv = startEnvironment(
                ['application.name': 'gko', 'application.group': 'override-group'] as Map<String, Object>,
                true)   // use fixture

        // Spring's own resolution: highest precedence wins
        assertEquals('override-group', appEnv.getAppGroup())

        // getAllKnownProperties() must agree with Spring's resolution
        assertEquals('override-group', appEnv.getAllKnownProperties()['application.group'])
        assertEquals('override-group', ApplicationEnvironment.properties['application.group'])
    }

    private ApplicationEnvironment startEnvironment(Map<String, Object> overrides = [:], boolean useFixture = true) {
        context = new GenericApplicationContext()
        if (useFixture) {
            context.environment.propertySources.addFirst(
                    new PropertiesPropertySource('fixture', loadFixture(FIXTURE))
            )
        }
        if (overrides) {
            context.environment.propertySources.addFirst(
                    new MapPropertySource('overrides', overrides)
            )
        }
        AnnotationConfigUtils.registerAnnotationConfigProcessors(context)

        Supplier<JsonAppSerializer> jsonAppSerializer = () -> new StubJsonAppSerializer()
        Supplier<TransactionContext> transactionContext = () -> mock(TransactionContext)

        context.registerBean('propertySourcesPlaceholderConfigurer', PropertySourcesPlaceholderConfigurer)
        context.registerBean('jsonAppSerializer', JsonAppSerializer, jsonAppSerializer)
        context.registerBean('transactionContext', TransactionContext, transactionContext)
        context.registerBean('applicationEnvironment', ApplicationEnvironment)

        context.refresh()
        return context.getBean(ApplicationEnvironment)
    }

    private static Properties loadFixture(String resource) {
        Properties properties = new Properties()
        try (InputStream stream = ApplicationEnvironmentTest.getResourceAsStream("/$resource")) {
            if (stream == null) {
                throw new IllegalStateException("Missing test resource: $resource")
            }
            properties.load(stream)
        }
        return properties
    }

    static class StubJsonAppSerializer implements JsonAppSerializer {
        private final ObjectMapper mapper = new ObjectMapper()

        @Override
        ObjectMapper getMapper() {
            return mapper
        }
    }

    private static List<Field> trackedStaticFields() {
        List<Field> fields = new ArrayList<>()
        for (Field field : ApplicationEnvironment.declaredFields) {
            if (isTrackedStatic(field)) {
                fields.add(field)
            }
        }
        for (Field field : ApplicationEnvironmentStatic.declaredFields) {
            if (isTrackedStatic(field)) {
                fields.add(field)
            }
        }
        return fields
    }

    private static boolean isTrackedStatic(Field field) {
        return Modifier.isStatic(field.modifiers)
                && !Modifier.isFinal(field.modifiers)
                && !field.synthetic
                && !field.name.startsWith('$')
    }
}