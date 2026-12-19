// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta

import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

import java.util.function.BiConsumer
import java.util.function.BiFunction
import java.util.function.Function
import java.util.stream.Stream

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior tests for {@link MetaTemplate}.
 *
 * <p>The generated source is compiled and exercised through {@link IMeta}, so these tests pin
 * semantics only - not the formatting of the generated text.
 */
@CompileStatic
class MetaTemplateTest {

    @ParameterizedTest(name = '{0} -> {1}')
    @MethodSource('typeNameCases')
    void typeNameConvertsKnownTypesAndFallsBack(String type, String expected) {
        assertEquals(expected, MetaTemplate.typeName(type, 'v'))
    }

    @Test
    void typeNameNormalizesTheNestedClassSeparator() {
        assertEquals('a.Outer.Inner', MetaTemplate.typeName('a.Outer$Inner'))
        assertEquals('(a.Outer.Inner) v', MetaTemplate.typeName('a.Outer$Inner', 'v'))
    }

    /**
     * QUIRK: the converter lookup uses the raw binary name, not the normalized one, so a name
     * that only becomes a JDK type after {@code '$'} -> {@code '.'} still falls back to a cast.
     */
    @Test
    void typeNameMatchesTheRawBinaryNameNotTheNormalizedName() {
        assertEquals('(java.lang.Long) v', MetaTemplate.typeName('java$lang.Long', 'v'))
    }

    private static Stream<Arguments> typeNameCases() {
        Stream.of(
                Arguments.of('java.lang.Long', 'com.gratex.bl.meta.MetaConversion.toLong(v)'),
                Arguments.of('java.math.BigDecimal', 'com.gratex.bl.meta.MetaConversion.toBigDecimal(v)'),
                Arguments.of('java.lang.String', 'com.gratex.bl.meta.MetaConversion.toString(v)'),
                Arguments.of('java.util.List', '(java.util.List) v')
        )
    }

    @Test
    void typeNameResolvesTheTypeBeforeComparing() {
        assertThrows(NullPointerException) { MetaTemplate.typeName(null, 'v') }
    }

    @Test
    void generatedMetaReadsAndWritesDeclaredAndAdditionalProperties() {
        IMeta<TestEnt> meta = newMeta()
        TestEnt e = new TestEnt(null)

        meta.setValue(e, 'name', 'hello')
        meta.setValue(e, 'age', 42L)
        meta.setValue(e, 'niecoNull', new BigDecimal('1.50'))
        meta.setValue(e, 'extra', 'besides')

        assertEquals('hello', e.name)
        assertEquals(42L, e.age)
        assertEquals(new BigDecimal('1.50'), e.niecoNull)
        assertEquals('besides', e.getAdditionalProperties()['extra'])

        assertEquals('hello', meta.getValue(e, 'name'))
        assertEquals('besides', meta.getValue(e, 'extra'))

        Set<String> names = meta.properties(e) as Set
        assertTrue(names.containsAll(['name', 'age', 'niecoNull', 'extra']))

        assertEquals(4, meta.size(e))
        assertFalse(meta.isEmpty(e))

        meta.clear(e)
        assertTrue(meta.isEmpty(e))
        assertEquals(0, meta.size(e))
        assertNull(e.name)
    }

    @Test
    void generatedMetaSupportsTheMapOperations() {
        IMeta<TestEnt> meta = newMeta()
        TestEnt e = new TestEnt(null)

        meta.setValue(e, 'name', 'a')
        assertEquals('a', meta.replace(e, 'name', 'b'))
        assertEquals('b', e.name)
        assertTrue(meta.replace(e, 'name', 'b', 'c'))
        assertEquals('c', e.name)
        assertFalse(meta.replace(e, 'name', 'b', 'd'))

        assertEquals('c', meta.putIfAbsent(e, 'name', 'x'))
        assertNull(meta.putIfAbsent(e, 'niecoNull2', new BigDecimal('2')))
        assertEquals(new BigDecimal('2'), e.niecoNull2)

        assertEquals(new BigDecimal('3'), meta.computeIfAbsent(e, 'niecoNull3',
                { Object k -> new BigDecimal('3') } as Function))
        assertEquals(new BigDecimal('3'), e.niecoNull3)
        assertEquals('c', meta.computeIfAbsent(e, 'name', { Object k -> 'ignored' } as Function))

        assertEquals('c!', meta.computeIfPresent(e, 'name',
                { Object k, Object v -> v.toString() + '!' } as BiFunction))
        assertEquals('c!', e.name)
        assertNull(meta.computeIfPresent(e, 'niecoNull4', { Object k, Object v -> v } as BiFunction))

        assertEquals(7L, meta.compute(e, 'age', { Object k, Object v -> 7L } as BiFunction))
        assertEquals(7L, e.age)

        assertEquals(12L, meta.merge(e, 'age', 5L,
                { Object a, Object b -> ((Long) a) + ((Long) b) } as BiFunction))
        assertEquals(12L, e.age)

        assertTrue(meta.containsValue(e, 12L))
        assertTrue(meta.remove(e, 12L))
        assertNull(e.age)

        Map<String, Object> seen = new LinkedHashMap<String, Object>()
        meta.forEach(e, { Object k, Object v -> seen.put((String) k, v) } as BiConsumer)
        assertEquals('c!', seen['name'])

        meta.replaceAll(e, { Object k, Object v -> 'name'.equals(k) ? v.toString() + '?' : v } as BiFunction)
        assertEquals('c!?', e.name)
        assertEquals(new BigDecimal('2'), meta.getValue(e, 'niecoNull2'))
    }

    private static IMeta<TestEnt> newMeta() {
        MetaCompiler.setUseGroovy(false)
        Pair<String, String> definition = MetaCompiler.define(TestEnt.class)
        Class<?> compiled = MetaCompiler.compile(definition)
        return (IMeta<TestEnt>) compiled.getDeclaredConstructor().newInstance()
    }
}
