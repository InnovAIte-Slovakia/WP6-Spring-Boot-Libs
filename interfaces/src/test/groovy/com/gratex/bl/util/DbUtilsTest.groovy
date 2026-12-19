// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.fasterxml.jackson.databind.ObjectMapper
import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.application.ApplicationEnvironmentTestSupport
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslType
import groovy.transform.CompileStatic
import org.bson.Document
import org.junit.jupiter.api.Test

import static com.gratex.bl.dsl.DslFactory.int32
import static com.gratex.bl.dsl.DslFactory.object
import static com.gratex.bl.dsl.DslFactory.string
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotSame
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link DbUtils}: the recursive map merge, the flat-column to
 * sub-object conversion (including localized columns and the JSON data column), and the
 * simple id conversion.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * Organized in member order.
 */
@CompileStatic
class DbUtilsTest {

    // =====================================================================
    // mergeMap
    // =====================================================================

    @Test
    void mergeMapCopiesNonMapValuesFromSource() {
        Map<String, Object> target = new LinkedHashMap<>()
        target.put('a', 1)
        target.put('b', 'keep-me')
        Map<String, Object> source = new LinkedHashMap<>()
        source.put('a', 2)
        source.put('c', 3)

        DbUtils.mergeMap(target, source)

        assertEquals([a: 2, b: 'keep-me', c: 3], target)
    }

    @Test
    void mergeMapRecursivelyMergesAnExistingNestedMap() {
        Map<String, Object> nested = new LinkedHashMap<>()
        nested.put('a', 1)
        Map<String, Object> target = new LinkedHashMap<>()
        target.put('nested', nested)
        Map<String, Object> source = new LinkedHashMap<>()
        Map<String, Object> sourceNested = new LinkedHashMap<>()
        sourceNested.put('b', 2)
        source.put('nested', sourceNested)

        DbUtils.mergeMap(target, source)

        assertSame(nested, target.get('nested'))
        assertEquals([a: 1, b: 2], target.get('nested'))
    }

    /**
     * QUIRK: when the target has no value yet the source map is stored by reference, not copied;
     * later mutation of the source is visible in the target.
     */
    @Test
    void mergeMapAliasesANestedMapWhenTheTargetHasNoValue() {
        Map<String, Object> target = new LinkedHashMap<>()
        Map<String, Object> sourceNested = new LinkedHashMap<>()
        sourceNested.put('a', 1)
        Map<String, Object> source = new LinkedHashMap<>()
        source.put('nested', sourceNested)

        DbUtils.mergeMap(target, source)

        assertSame(sourceNested, target.get('nested'))
    }

    @Test
    void mergeMapRejectsANestedSourceMapOverAScalarTargetValue() {
        Map<String, Object> target = new LinkedHashMap<>()
        target.put('nested', 'scalar')
        Map<String, Object> source = new LinkedHashMap<>()
        source.put('nested', [a: 1])

        assertThrows(ClassCastException) { DbUtils.mergeMap(target, source) }
    }

    @Test
    void mergeMapOfAnEmptySourceLeavesTheTargetUntouched() {
        Map<String, Object> target = new LinkedHashMap<>()
        target.put('a', 1)

        DbUtils.mergeMap(target, new LinkedHashMap<String, Object>())

        assertEquals([a: 1], target)
    }

    // =====================================================================
    // convertFlatToSubObjects: json models are skipped
    // =====================================================================

    @Test
    void convertFlatToSubObjectsReturnsEarlyForAJsonModel() {
        DslObject model = object([:]).build()
        Document map = new Document('person_first', 'x')

        DbUtils.convertFlatToSubObjects(map, model)

        assertEquals('x', map.get('person_first'))
        assertEquals(1, map.size())
    }

    // =====================================================================
    // convertFlatToSubObjects: underscore and dotted flat columns
    // =====================================================================

    @Test
    void convertFlatToSubObjectsConvertsUnderscoreColumnsIntoNestedDocuments() {
        DslObject model = relationalModel()
        Document map = new Document('person_first', 'x')
                .append('person_age', 5)

        DbUtils.convertFlatToSubObjects(map, model)

        assertFalse(map.containsKey('person_first'))
        assertFalse(map.containsKey('person_age'))
        assertTrue(map.get('person') instanceof Document)
        assertEquals(new Document('first', 'x').append('age', 5), map.get('person'))
    }

    @Test
    void convertFlatToSubObjectsConvertsDottedColumnsIntoNestedDocuments() {
        DslObject model = relationalModel()
        Document map = new Document('person.first', 'x')

        DbUtils.convertFlatToSubObjects(map, model)

        assertFalse(map.containsKey('person.first'))
        assertEquals(new Document('first', 'x'), map.get('person'))
    }

    @Test
    void convertFlatToSubObjectsKeepsALeadingUnderscoreInTheFirstSegment() {
        DslObject model = object([:]).json(false).build()
        Document map = new Document('_meta_created', 'x')

        DbUtils.convertFlatToSubObjects(map, model)

        assertEquals(new Document('created', 'x'), map.get('_meta'))
    }

    @Test
    void convertFlatToSubObjectsConvertsAnExistingMapValueIntoADocument() {
        DslObject model = relationalModel()
        Map<String, Object> existing = new LinkedHashMap<>()
        existing.put('name', 'n')
        Document map = new Document('person', existing).append('person_age', 5)

        DbUtils.convertFlatToSubObjects(map, model)

        assertTrue(map.get('person') instanceof Document)
        assertNotSame(existing, map.get('person'))
        assertEquals(new Document('name', 'n').append('age', 5), map.get('person'))
    }

    @Test
    void convertFlatToSubObjectsRejectsANonMapIntermediateValue() {
        DslObject model = relationalModel()
        Document map = new Document('person', 'text').append('person_age', 5)

        RuntimeException ex = assertThrows(RuntimeException) {
            DbUtils.convertFlatToSubObjects(map, model)
        }

        assertTrue(ex.getMessage().startsWith('Error while converting flat columns to objects on path:person_age/'))
    }

    // =====================================================================
    // convertFlatToSubObjects: column map
    // =====================================================================

    @Test
    void convertFlatToSubObjectsMapsAColumnNameToItsPropertyPath() {
        DslObject model = relationalModel()
        model.columnMap = ['DB_NAME': 'name']
        Document map = new Document('DB_NAME', 'x')

        DbUtils.convertFlatToSubObjects(map, model)

        assertFalse(map.containsKey('DB_NAME'))
        assertEquals('x', map.get('name'))
    }

    @Test
    void convertFlatToSubObjectsMapsLocalizedColumnsToLanguageSuffixedPaths() {
        DslObject model = object([
                title: string().localized(),
        ]).json(false).build()
        model.columnMap = ['title': 'title']
        Document map = new Document('title_en', 'Hello').append('title_sk', 'Ahoj')

        DbUtils.convertFlatToSubObjects(map, model)

        assertFalse(map.containsKey('title_en'))
        assertFalse(map.containsKey('title_sk'))
        assertTrue(map.get('title') instanceof Document)
        assertEquals('Hello', ((Map) map.get('title')).get('en'))
        assertEquals('Ahoj', ((Map) map.get('title')).get('sk'))
    }

    // =====================================================================
    // convertFlatToSubObjects: JSON data column
    // =====================================================================

    @Test
    void convertFlatToSubObjectsMergesTheJsonDataColumn() {
        ObjectMapper previous = ApplicationEnvironment.objectMapper
        try {
            ApplicationEnvironmentTestSupport.setObjectMapper(new ObjectMapper())
            Document map = new Document('data', '{"a":1,"nested":{"b":2}}').append('x', 3)

            DbUtils.convertFlatToSubObjects(map, object([:]).json(false).build())

            assertFalse(map.containsKey('data'))
            assertEquals(3, map.get('x'))
            assertEquals(1, map.get('a'))
            assertEquals([b: 2], map.get('nested'))
        } finally {
            ApplicationEnvironmentTestSupport.setObjectMapper(previous)
        }
    }

    @Test
    void convertFlatToSubObjectsDropsAnEmptyJsonDataColumn() {
        ObjectMapper previous = ApplicationEnvironment.objectMapper
        try {
            ApplicationEnvironmentTestSupport.setObjectMapper(new ObjectMapper())
            Document map = new Document('data', '   ')

            DbUtils.convertFlatToSubObjects(map, object([:]).json(false).build())

            assertFalse(map.containsKey('data'))
            assertTrue(map.isEmpty())
        } finally {
            ApplicationEnvironmentTestSupport.setObjectMapper(previous)
        }
    }

    @Test
    void convertFlatToSubObjectsDropsTheJsonDataColumnWithoutAMapper() {
        ObjectMapper previous = ApplicationEnvironment.objectMapper
        try {
            ApplicationEnvironmentTestSupport.setObjectMapper(null)
            Document map = new Document('data', '{"a":1}')

            DbUtils.convertFlatToSubObjects(map, object([:]).json(false).build())

            assertFalse(map.containsKey('data'))
            assertNull(map.get('a'))
        } finally {
            ApplicationEnvironmentTestSupport.setObjectMapper(previous)
        }
    }

    @Test
    void convertFlatToSubObjectsWrapsInvalidJsonIntoARuntimeException() {
        ObjectMapper previous = ApplicationEnvironment.objectMapper
        try {
            ApplicationEnvironmentTestSupport.setObjectMapper(new ObjectMapper())
            Document map = new Document('data', '{not-json')

            RuntimeException ex = assertThrows(RuntimeException) {
                DbUtils.convertFlatToSubObjects(map, object([:]).json(false).build())
            }

            assertTrue(ex.getMessage().contains(': data [{not-json]'))
        } finally {
            ApplicationEnvironmentTestSupport.setObjectMapper(previous)
        }
    }

    // =====================================================================
    // simpleIdConvert
    // =====================================================================

    @Test
    void simpleIdConvertOfNullIsNull() {
        assertNull(DbUtils.simpleIdConvert(DslType.Int, null))
        assertNull(DbUtils.simpleIdConvert(DslType.String, null))
    }

    @Test
    void simpleIdConvertToStringUsesToString() {
        assertEquals('5', DbUtils.simpleIdConvert(DslType.String, 5))
        assertEquals('text', DbUtils.simpleIdConvert(DslType.String, 'text'))
    }

    @Test
    void simpleIdConvertToIntKeepsIntegersAndParsesStrings() {
        assertEquals(Integer.valueOf(5), DbUtils.simpleIdConvert(DslType.Int, Integer.valueOf(5)))
        assertEquals(Integer.valueOf(12), DbUtils.simpleIdConvert(DslType.Int, '12'))
    }

    /**
     * QUIRK: the numeric branch uses a Groovy cast, not a Java checkcast, so a Long is narrowed to
     * an Integer instead of failing.
     */
    @Test
    void simpleIdConvertToIntNarrowsALong() {
        assertEquals(Integer.valueOf(5), DbUtils.simpleIdConvert(DslType.Int, Long.valueOf(5L)))
    }

    @Test
    void simpleIdConvertToIntRejectsMalformedText() {
        assertThrows(NumberFormatException) {
            DbUtils.simpleIdConvert(DslType.Int, 'abc')
        }
    }

    @Test
    void simpleIdConvertToLongKeepsLongsAndParsesStrings() {
        assertEquals(Long.valueOf(5L), DbUtils.simpleIdConvert(DslType.Long, Long.valueOf(5L)))
        assertEquals(Long.valueOf(12L), DbUtils.simpleIdConvert(DslType.Long, '12'))
    }

    /**
     * QUIRK: the numeric branch uses a Groovy cast, not a Java checkcast, so an Integer is widened
     * to a Long instead of failing.
     */
    @Test
    void simpleIdConvertToLongWidensAnInteger() {
        assertEquals(Long.valueOf(5L), DbUtils.simpleIdConvert(DslType.Long, Integer.valueOf(5)))
    }

    @Test
    void simpleIdConvertLeavesOtherTypesUnchanged() {
        Object value = new Object()

        assertSame(value, DbUtils.simpleIdConvert(DslType.Decimal, value))
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    /** Relational (json=false) model with a nested person object and a root name property. */
    private static DslObject relationalModel() {
        object([
                person: object([
                        first: string(),
                        age  : int32(),
                ]),
                name  : string(),
        ]).json(false).build()
    }
}
