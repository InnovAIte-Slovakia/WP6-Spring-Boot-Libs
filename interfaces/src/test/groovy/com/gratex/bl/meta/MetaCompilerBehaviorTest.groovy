// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta

import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

import java.lang.reflect.Field
import java.lang.reflect.InvocationTargetException
import java.util.concurrent.CountDownLatch
import java.util.regex.Matcher
import java.util.regex.Pattern
import java.util.stream.Stream

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotEquals
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behaviour-pinning tests for {@link MetaCompiler}, written as a safety net for refactoring.
 *
 * <p>Tests run in member order of the production class. The new {@code collectAccessors},
 * {@code isAccessor} and {@code propertyName} helpers are intentionally not tested yet.</p>
 *
 * <p>QUIRK-marked tests record non-obvious but established behaviour; they change only with a
 * deliberate production change.</p>
 */
@CompileStatic
class MetaCompilerBehaviorTest {

    private static final String BACKEND_PROPERTY = 'application.meta.compiler.groovy'
    private static final String IMPL_PACKAGE = 'com.gratex.bl.meta.impl.'

    @BeforeEach
    void resetState() {
        MetaCompiler.setUseGroovy(false)
        System.clearProperty(BACKEND_PROPERTY)
    }

    @AfterEach
    void clearState() {
        MetaCompiler.setUseGroovy(false)
        System.clearProperty(BACKEND_PROPERTY)
    }

    // =====================================================================
    // define
    // =====================================================================

    @Test
    void defineKeepsOnlyCompleteAccessorPairs() {
        Pair<String, String> definition = MetaCompiler.define(MetaCompilerFixtures.MixedAccessors)

        assertTrue(definition.left().matches('MetaImpl\\d+'))
        assertEquals(['both', 'uRL'] as Set, definedProperties(definition))
        assertTrue(definition.right().contains('class ' + definition.left()))
    }

    @Test
    void defineUsesAFreshClassNamePerCall() {
        Pair<String, String> first = MetaCompiler.define(MetaCompilerFixtures.MixedAccessors)
        Pair<String, String> second = MetaCompiler.define(MetaCompilerFixtures.MixedAccessors)

        assertNotEquals(first.left(), second.left())
        assertTrue(first.left().matches('MetaImpl\\d+'))
        assertTrue(second.left().matches('MetaImpl\\d+'))
    }

    @Test
    void defineKeepsAccessorPairsInheritedFromANonFrameworkSuperclass() {
        Pair<String, String> definition = MetaCompiler.define(MetaCompilerFixtures.InheritingEntity)

        assertEquals(['inherited'] as Set, definedProperties(definition))
    }

    // =====================================================================
    // compile
    // =====================================================================

    @Test
    void compileBuildsAnInstantiableMetaImplementation() {
        Pair<String, String> definition = MetaCompiler.define(MetaCompilerFixtures.MixedAccessors)

        Class<?> implementation = MetaCompiler.compile(definition)

        assertTrue(IMeta.class.isAssignableFrom(implementation))
        assertEquals(IMPL_PACKAGE + definition.left(), implementation.name)
        assertNotNull(implementation.getDeclaredConstructor().newInstance())
    }

    @Test
    void setUseGroovySelectsTheBackend() {
        MetaCompiler.setUseGroovy(true)
        Class<?> groovy = MetaCompiler.compile(MetaCompiler.define(MetaCompilerFixtures.MixedAccessors))

        MetaCompiler.setUseGroovy(false)
        Class<?> java = MetaCompiler.compile(MetaCompiler.define(MetaCompilerFixtures.MixedAccessors))

        assertTrue(groovy.classLoader instanceof GroovyClassLoader)
        assertTrue(IMeta.class.isAssignableFrom(groovy))
        assertNotNull(groovy.getDeclaredConstructor().newInstance())

        assertFalse(java.classLoader instanceof GroovyClassLoader)
        assertTrue(IMeta.class.isAssignableFrom(java))
    }

    @ParameterizedTest(name = 'property={0} -> groovy={1}')
    @MethodSource('backendPropertyCases')
    void compileResolvesTheBackendFromTheSystemPropertyWhenUnset(String propertyValue, boolean expectGroovy) {
        forgetResolvedBackend()
        if (propertyValue == null) {
            System.clearProperty(BACKEND_PROPERTY)
        } else {
            System.setProperty(BACKEND_PROPERTY, propertyValue)
        }

        Class<?> implementation = MetaCompiler.compile(MetaCompiler.define(MetaCompilerFixtures.MixedAccessors))

        assertEquals(expectGroovy, implementation.classLoader instanceof GroovyClassLoader)
    }

    /**
     * QUIRK: the backend is resolved once and cached in the static field. Clearing or changing
     * the system property afterwards has no effect until the field is reset.
     */
    @Test
    void compileCachesTheResolvedBackendAfterFirstUse() {
        forgetResolvedBackend()
        System.setProperty(BACKEND_PROPERTY, 'true')
        Class<?> first = MetaCompiler.compile(MetaCompiler.define(MetaCompilerFixtures.MixedAccessors))

        System.clearProperty(BACKEND_PROPERTY)
        Class<?> second = MetaCompiler.compile(MetaCompiler.define(MetaCompilerFixtures.MixedAccessors))

        assertTrue(first.classLoader instanceof GroovyClassLoader)
        assertTrue(second.classLoader instanceof GroovyClassLoader)
    }

    @Test
    void compileWrapsJavaCompilationFailures() {
        RuntimeException failure = assertThrows(RuntimeException) {
            MetaCompiler.compile(new Pair<String, String>(
                    'MetaImplBroken', 'package com.gratex.bl.meta.impl; public class MetaImplBroken {'))
        }

        assertNotNull(failure.getCause())
        assertNotNull(failure.getMessage())
    }

    @Test
    void compileWrapsGroovyCompilationFailures() {
        MetaCompiler.setUseGroovy(true)

        RuntimeException failure = assertThrows(RuntimeException) {
            MetaCompiler.compile(new Pair<String, String>(
                    'MetaImplBroken', 'package com.gratex.bl.meta.impl; public class MetaImplBroken {'))
        }

        assertNotNull(failure.getCause())
    }

    // =====================================================================
    // load (includes metaPrecompile dispatch)
    // =====================================================================

    @Test
    void loadReturnsThePrecompiledCompanionWhenPresent() {
        assertSame(MetaCompilerFixtures_PrecompiledEntity_meta.class,
                MetaCompiler.load(MetaCompilerFixtures.PrecompiledEntity))
    }

    @Test
    void loadDerivesTheCompanionNameForANestedClass() {
        assertSame(MetaCompilerFixtures_AnnotatedNested_meta.class,
                MetaCompiler.load(MetaCompilerFixtures.AnnotatedNested))
    }

    @Test
    void loadCompilesWhenTheAnnotatedCompanionIsMissing() {
        Class<?> implementation = MetaCompiler.load(MetaCompilerFixtures.MissingPrecompiled)

        assertTrue(IMeta.class.isAssignableFrom(implementation))
        assertTrue(implementation.name.startsWith(IMPL_PACKAGE + 'MetaImpl'))
    }

    @Test
    void loadCompilesForAnUnannotatedClass() {
        Class<?> implementation = MetaCompiler.load(MetaCompilerFixtures.LoadedEntity)

        assertTrue(IMeta.class.isAssignableFrom(implementation))
        assertTrue(implementation.name.startsWith(IMPL_PACKAGE + 'MetaImpl'))
    }

    // =====================================================================
    // meta
    // =====================================================================

    @Test
    void metaCachesOneInstancePerClass() {
        IMeta first = MetaCompiler.meta(MetaCompilerFixtures.CachedEntity)
        IMeta second = MetaCompiler.meta(MetaCompilerFixtures.CachedEntity)

        assertNotNull(first)
        assertSame(first, second)
    }

    @Test
    void metaWrapsInitializationFailures() {
        IllegalStateException failure = assertThrows(IllegalStateException) {
            MetaCompiler.meta(MetaCompilerFixtures.ExplodingPrecompiled)
        }

        assertTrue(failure.getMessage().startsWith('cannot instantiate '))
        assertTrue(failure.getMessage().contains(MetaCompilerFixtures_ExplodingPrecompiled_meta.name))

        Throwable wrapper = failure.getCause()
        assertTrue(wrapper instanceof InvocationTargetException)
        assertEquals('boom', wrapper.getCause().getMessage())
    }

    @Test
    void metaReturnsTheSameInstanceToConcurrentCallers() throws Exception {
        int threads = 8
        CountDownLatch start = new CountDownLatch(1)
        IMeta[] results = new IMeta[threads]
        Thread[] workers = new Thread[threads]

        for (int i = 0; i < threads; i++) {
            final int index = i
            workers[i] = new Thread({
                try {
                    start.await()
                    results[index] = MetaCompiler.meta(MetaCompilerFixtures.ConcurrentEntity)
                } catch (InterruptedException exc) {
                    Thread.currentThread().interrupt()
                }
            } as Runnable)
            workers[i].start()
        }

        start.countDown()
        for (Thread worker : workers) {
            worker.join(30000L)
        }

        assertNotNull(results[0])
        for (int i = 1; i < threads; i++) {
            assertSame(results[0], results[i])
        }
    }

    // =====================================================================
    // preload
    // =====================================================================

    @Test
    void preloadCompilesAndCachesUnannotatedClasses() throws Exception {
        MetaCompiler.preload(classes(
                MetaCompilerFixtures.PreloadUnannotatedA,
                MetaCompilerFixtures.PreloadUnannotatedB))

        IMeta first = MetaCompiler.meta(MetaCompilerFixtures.PreloadUnannotatedA)
        assertNotNull(first)
        assertSame(first, MetaCompiler.meta(MetaCompilerFixtures.PreloadUnannotatedA))
        assertNotNull(MetaCompiler.meta(MetaCompilerFixtures.PreloadUnannotatedB))
    }

    @Test
    void preloadKeepsAnAlreadyCachedInstance() throws Exception {
        IMeta cached = MetaCompiler.meta(MetaCompilerFixtures.PreloadAlreadyCached)

        MetaCompiler.preload(classes(
                MetaCompilerFixtures.PreloadAlreadyCached,
                MetaCompilerFixtures.PreloadNew))

        assertSame(cached, MetaCompiler.meta(MetaCompilerFixtures.PreloadAlreadyCached))
        assertNotNull(MetaCompiler.meta(MetaCompilerFixtures.PreloadNew))
    }

    @Test
    void preloadRegistersThePrecompiledCompanion() throws Exception {
        MetaCompiler.preload(classes(MetaCompilerFixtures.PreloadPrecompiled))

        assertSame(MetaCompilerFixtures_PreloadPrecompiled_meta.class,
                MetaCompiler.meta(MetaCompilerFixtures.PreloadPrecompiled).getClass())
    }

    @Test
    void preloadCompilesWhenTheAnnotatedCompanionIsMissing() throws Exception {
        MetaCompiler.preload(classes(MetaCompilerFixtures.PreloadMissingCompanion))

        Class<?> implementation = MetaCompiler.meta(MetaCompilerFixtures.PreloadMissingCompanion).getClass()

        assertTrue(implementation.name.startsWith(IMPL_PACKAGE + 'MetaImpl'))
    }

    @Test
    void preloadUsesTheGroovyBackendWhenEnabled() throws Exception {
        MetaCompiler.setUseGroovy(true)

        MetaCompiler.preload(classes(MetaCompilerFixtures.PreloadGroovyOnly))

        Class<?> implementation = MetaCompiler.meta(MetaCompilerFixtures.PreloadGroovyOnly).getClass()
        assertTrue(implementation.classLoader instanceof GroovyClassLoader)
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static Set<String> definedProperties(Pair<String, String> definition) {
        Matcher matcher = Pattern.compile('case "([^"]+)":').matcher(definition.right())
        Set<String> keys = new LinkedHashSet<String>()
        while (matcher.find()) {
            keys.add(matcher.group(1))
        }
        return keys
    }

    private static void forgetResolvedBackend() {
        Field field = MetaCompiler.class.getDeclaredField('useGroovy')
        field.setAccessible(true)
        field.set(null, (Object) null)
    }

    private static List<Class<? extends MapObject>> classes(Class<? extends MapObject>... types) {
        return new ArrayList<Class<? extends MapObject>>(Arrays.asList(types))
    }

    private static Stream<Arguments> backendPropertyCases() {
        Stream.of(
                Arguments.of(null, false),
                Arguments.of('true', true),
                Arguments.of('false', false),
                Arguments.of('TRUE', true),
                Arguments.of('yes', false)
        )
    }
}
