// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.mongo.mapper

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.application.ApplicationEnvironmentTestSupport
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslType
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.repository.type.LocalizedString
import com.gratex.bl.util.MapTraverse
import groovy.transform.CompileStatic
import org.bson.types.Binary
import org.bson.types.ObjectId
import org.junit.jupiter.api.Test

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.function.Function

import static com.gratex.bl.dsl.DslFactory.array
import static com.gratex.bl.dsl.DslFactory.binary
import static com.gratex.bl.dsl.DslFactory.bool
import static com.gratex.bl.dsl.DslFactory.currency
import static com.gratex.bl.dsl.DslFactory.date
import static com.gratex.bl.dsl.DslFactory.dateTime
import static com.gratex.bl.dsl.DslFactory.dateTimeOffset
import static com.gratex.bl.dsl.DslFactory.decimal
import static com.gratex.bl.dsl.DslFactory.double64
import static com.gratex.bl.dsl.DslFactory.duration
import static com.gratex.bl.dsl.DslFactory.int32
import static com.gratex.bl.dsl.DslFactory.int64
import static com.gratex.bl.dsl.DslFactory.object
import static com.gratex.bl.dsl.DslFactory.objectId
import static com.gratex.bl.dsl.DslFactory.string
import static com.gratex.bl.dsl.DslFactory.time
import static org.junit.jupiter.api.Assertions.assertArrayEquals
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link DbGenericReadMapper}: the plain-JSON/Mongo value conversions
 * and the traversal closure that applies them while materializing an entity map.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * Organized in member order. The model builders at the bottom are local because they are a
 * one-off type matrix for this suite, not a shared entity-model fixture.
 */
@CompileStatic
class DbGenericReadMapperTest {

    // =====================================================================
    // getMaxItemsLimit
    // =====================================================================

    @Test
    void getMaxItemsLimitUsesZeroAsFallbackAndKeepsAnyNonZeroLimit() {
        int original = ApplicationEnvironment.getLimitMaxItems()
        try {
            ApplicationEnvironmentTestSupport.setLimitMaxItems(42)

            assertEquals(5, DbGenericReadMapper.getMaxItemsLimit(5).intValue())
            assertEquals(42, DbGenericReadMapper.getMaxItemsLimit(0).intValue())
            assertEquals(-3, DbGenericReadMapper.getMaxItemsLimit(-3).intValue())
        } finally {
            ApplicationEnvironmentTestSupport.setLimitMaxItems(original)
        }
    }

    // =====================================================================
    // toDecimal
    // =====================================================================

    @Test
    void toDecimalParsesStringsKeepingTheirScale() {
        assertEquals(new BigDecimal('12.50'), DbGenericReadMapper.toDecimal('12.50'))
    }

    @Test
    void toDecimalConvertsNumericInputs() {
        assertEquals(new BigDecimal('7'), DbGenericReadMapper.toDecimal(7))
        assertEquals(new BigDecimal('8'), DbGenericReadMapper.toDecimal(8L))
        assertEquals(new BigDecimal('0.5'), DbGenericReadMapper.toDecimal(0.5d))
        assertEquals(new BigDecimal('0.5'), DbGenericReadMapper.toDecimal(0.5f))
    }

    @Test
    void toDecimalKeepsAnAlreadyDecimalValue() {
        BigDecimal value = new BigDecimal('1.234')

        assertSame(value, DbGenericReadMapper.toDecimal(value))
    }

    @Test
    void toDecimalOfNullIsNull() {
        assertNull(DbGenericReadMapper.toDecimal(null))
    }

    // =====================================================================
    // toDouble
    // =====================================================================

    @Test
    void toDoubleParsesStringsAndConvertsIntegerInputs() {
        assertEquals(1.25d, DbGenericReadMapper.toDouble('1.25'))
        assertEquals(7.0d, DbGenericReadMapper.toDouble(7))
    }

    @Test
    void toDoubleOfNullIsNull() {
        assertNull(DbGenericReadMapper.toDouble(null))
    }

    // =====================================================================
    // toLong
    // =====================================================================

    @Test
    void toLongParsesStringsConvertsIntegerInputsAndTruncatesFractions() {
        assertEquals(123L, DbGenericReadMapper.toLong('123'))
        assertEquals(7L, DbGenericReadMapper.toLong(7))
        assertEquals(1L, DbGenericReadMapper.toLong(1.9d))
    }

    // =====================================================================
    // toInteger
    // =====================================================================

    @Test
    void toIntegerParsesStringsAndTruncatesFractionsTowardsZero() {
        assertEquals(12, DbGenericReadMapper.toInteger('12'))
        assertEquals(-2, DbGenericReadMapper.toInteger(-2.9d))
    }

    @Test
    void toIntegerRejectsMalformedNumbers() {
        assertThrows(NumberFormatException) {
            DbGenericReadMapper.toInteger('abc')
        }
    }

    // =====================================================================
    // toBoolean
    // =====================================================================

    @Test
    void toBooleanParsesOnlyTheWordTrueCaseInsensitively() {
        assertTrue(DbGenericReadMapper.toBoolean('TRUE'))
        assertFalse(DbGenericReadMapper.toBoolean('false'))
    }

    /**
     * QUIRK: Boolean.parseBoolean only recognizes "true"; every other non-empty text is false.
     */
    @Test
    void toBooleanTreatsAnyOtherTextAsFalse() {
        assertFalse(DbGenericReadMapper.toBoolean('yes'))
    }

    @Test
    void toBooleanKeepsAnAlreadyBooleanValue() {
        assertTrue(DbGenericReadMapper.toBoolean(Boolean.TRUE))
        assertFalse(DbGenericReadMapper.toBoolean(Boolean.FALSE))
    }

    // =====================================================================
    // toDate
    // =====================================================================

    @Test
    void toDateParsesStringsAndDropsTheTimeOfALocalDateTime() {
        assertEquals(LocalDate.of(2020, 1, 2), DbGenericReadMapper.toDate('2020-01-02'))
        assertEquals(LocalDate.of(2020, 1, 2), DbGenericReadMapper.toDate(LocalDateTime.of(2020, 1, 2, 3, 4, 5)))
    }

    // =====================================================================
    // toDateTime
    // =====================================================================

    @Test
    void toDateTimeParsesIsoTextWithOrWithoutATrailingZ() {
        assertEquals(LocalDateTime.of(2020, 1, 2, 3, 4, 5),
                DbGenericReadMapper.toDateTime('2020-01-02T03:04:05Z'))
        assertEquals(LocalDateTime.of(2020, 1, 2, 3, 4, 5),
                DbGenericReadMapper.toDateTime('2020-01-02T03:04:05'))
    }

    @Test
    void toDateTimeKeepsAnAlreadyLocalDateTimeValue() {
        LocalDateTime value = LocalDateTime.of(2020, 1, 2, 3, 4, 5)

        assertSame(value, DbGenericReadMapper.toDateTime(value))
    }

    // =====================================================================
    // toDateTimeOffset
    // =====================================================================

    @Test
    void toDateTimeOffsetParsesTextWithAnOffset() {
        String text = '2020-01-02T03:04:05+01:00'

        assertEquals(ZonedDateTime.parse(text), DbGenericReadMapper.toDateTimeOffset(text))
    }

    // =====================================================================
    // toTime
    // =====================================================================

    @Test
    void toTimeParsesText() {
        assertEquals(LocalTime.of(3, 4, 5), DbGenericReadMapper.toTime('03:04:05'))
    }

    /**
     * QUIRK: a LocalDateTime input under Time is converted with atZone(...), which produces a
     * ZonedDateTime; the LocalTime cast in toTime then rejects it.
     */
    @Test
    void toTimeOfALocalDateTimeFailsWithAClassCastException() {
        assertThrows(ClassCastException) {
            DbGenericReadMapper.toTime(LocalDateTime.of(2020, 1, 2, 3, 4, 5))
        }
    }

    // =====================================================================
    // toDuration
    // =====================================================================

    @Test
    void toDurationTreatsEveryNumericInputAsMilliseconds() {
        assertEquals(Duration.ofMillis(1500), DbGenericReadMapper.toDuration('1500'))
        assertEquals(Duration.ofMillis(1500), DbGenericReadMapper.toDuration(1500L))
        assertEquals(Duration.ofMillis(1500), DbGenericReadMapper.toDuration(1500.9d))
        assertEquals(Duration.ofMillis(1500), DbGenericReadMapper.toDuration(1500.9f))
    }

    // =====================================================================
    // toObjectId
    // =====================================================================

    @Test
    void toObjectIdParsesItsHexRepresentation() {
        assertEquals(new ObjectId('507f1f77bcf86cd799439011'),
                DbGenericReadMapper.toObjectId('507f1f77bcf86cd799439011'))
    }

    // =====================================================================
    // conversion fallback shared by every wrapper
    // =====================================================================

    /**
     * QUIRK: the wrapper casts are Groovy casts, not Java checkcasts. A value that no conversion
     * handles is returned unchanged by convertTo and then coerced: BigDecimal -> Integer/Long/
     * Double truncates or widens, and numbers -> Boolean follow Groovy truth.
     */
    @Test
    void wrappersCoerceValuesThroughGroovyCastSemantics() {
        assertEquals(5, DbGenericReadMapper.toInteger(new BigDecimal('5.9')).intValue())
        assertEquals(-5, DbGenericReadMapper.toInteger(new BigDecimal('-5.9')).intValue())
        assertEquals(5L, DbGenericReadMapper.toLong(new BigDecimal('5.9')).longValue())
        assertEquals(5.9d, DbGenericReadMapper.toDouble(new BigDecimal('5.9')).doubleValue())
        assertTrue(DbGenericReadMapper.toBoolean(5L))
        assertFalse(DbGenericReadMapper.toBoolean(0L))
    }

    // =====================================================================
    // convertToInternal (protected; direct pins where apply cannot reach a branch)
    // =====================================================================

    @Test
    void convertToInternalWrapsALocalizedMap() {
        Map<String, String> localized = [en: 'Hello']

        Object value = DbGenericReadMapper.convertToInternal(DslType.String, localized, true)

        assertTrue(value instanceof LocalizedString)
        assertNull(((LocalizedString) value).getText())
        assertSame(localized, ((LocalizedString) value).getLocalized())
    }

    @Test
    void convertToInternalKeepsLocalizedStringsUntrimmed() {
        Object value = DbGenericReadMapper.convertToInternal(DslType.String, '  Hi  ', true)

        assertTrue(value instanceof LocalizedString)
        assertEquals('  Hi  ', ((LocalizedString) value).getText())
    }

    @Test
    void convertToInternalConvertsCurrencyFromEveryNumberShape() {
        assertEquals(new BigDecimal('5'), DbGenericReadMapper.convertToInternal(DslType.Currency, 5L, false))
        assertEquals(new BigDecimal('5.5'), DbGenericReadMapper.convertToInternal(DslType.Currency, 5.5d, false))
    }

    @Test
    void convertToInternalReturnsNullForUnhandledShapes() {
        assertNull(DbGenericReadMapper.convertToInternal(DslType.Object, 'text', false))
        assertNull(DbGenericReadMapper.convertToInternal(DslType.Int, [a: 1], false))
        assertNull(DbGenericReadMapper.convertToInternal(DslType.String, [a: 1], false))
        assertNull(DbGenericReadMapper.convertToInternal(DslType.Boolean, 5L, false))
        assertNull(DbGenericReadMapper.convertToInternal(DslType.Boolean, 1.5d, false))
        assertNull(DbGenericReadMapper.convertToInternal(DslType.String, Boolean.TRUE, false))
    }

    // =====================================================================
    // traversal closure
    // =====================================================================

    @Test
    void closureConvertsValuesDescribedByPropertyMetadata() {
        Function<MapTraverse.TraverseContext, Object> closure = new DbGenericReadMapper().getClosure()

        assertEquals(Integer.valueOf(12), closure.apply(traverseContext(int32(), '12')))
    }

    @Test
    void closureReturnsNullWhenAPropertyValueCannotBeConverted() {
        Function<MapTraverse.TraverseContext, Object> closure = new DbGenericReadMapper().getClosure()

        assertNull(closure.apply(traverseContext(bool(), 5L)))
        assertNull(closure.apply(traverseContext(int32(), null)))
    }

    @Test
    void closureIgnoresValuesWithoutMatchingMetadata() {
        Function<MapTraverse.TraverseContext, Object> closure = new DbGenericReadMapper().getClosure()

        assertNull(closure.apply(traverseContext(null, 'scalar')))
        assertNull(closure.apply(traverseContext(object([a: string()]).json(false).build(), ['a', 'b'])))
        assertNull(closure.apply(traverseContext(array(string()), mapOf('a', 'x'))))
    }

    // =====================================================================
    // apply: scalar conversions
    // =====================================================================

    @Test
    void applyConvertsNumericStringsToTheirDeclaredTypes() {
        DslObject model = readModel([
                intVal     : int32(),
                longVal    : int64(),
                doubleVal  : double64(),
                decimalVal : decimal(),
                currencyVal: currency(),
        ])
        Map<String, Object> rec = mapOf(
                'intVal', '12',
                'longVal', '13',
                'doubleVal', '1.25',
                'decimalVal', '12.50',
                'currencyVal', '99.99',
        )

        new DbGenericReadMapper().apply((TransactionContext) null, rec, model)

        assertEquals(Integer.valueOf(12), rec.get('intVal'))
        assertEquals(Long.valueOf(13L), rec.get('longVal'))
        assertEquals(Double.valueOf(1.25d), rec.get('doubleVal'))
        assertEquals(new BigDecimal('12.50'), rec.get('decimalVal'))
        assertEquals(new BigDecimal('99.99'), rec.get('currencyVal'))
    }

    @Test
    void applyConvertsNumericJsonValuesToTheirDeclaredTypes() {
        DslObject model = readModel([
                intVal     : int32(),
                longVal    : int64(),
                doubleVal  : double64(),
                decimalVal : decimal(),
                currencyVal: currency(),
                durationVal: duration(),
        ])
        Map<String, Object> rec = mapOf(
                'intVal', Integer.valueOf(7),
                'longVal', Integer.valueOf(8),
                'doubleVal', Integer.valueOf(9),
                'decimalVal', Long.valueOf(10L),
                'currencyVal', Double.valueOf(1.5d),
                'durationVal', Double.valueOf(1500.5d),
        )

        new DbGenericReadMapper().apply((TransactionContext) null, rec, model)

        assertEquals(Integer.valueOf(7), rec.get('intVal'))
        assertEquals(Long.valueOf(8L), rec.get('longVal'))
        assertEquals(Double.valueOf(9.0d), rec.get('doubleVal'))
        assertEquals(new BigDecimal('10'), rec.get('decimalVal'))
        assertEquals(new BigDecimal('1.5'), rec.get('currencyVal'))
        assertEquals(Duration.ofMillis(1500), rec.get('durationVal'))
    }

    @Test
    void applyConvertsTemporalStringsToTheirDeclaredTypes() {
        DslObject model = readModel([
                dateVal    : date(),
                timeVal    : time(),
                offsetVal  : dateTimeOffset(),
                dateTimeVal: dateTime(),
                durationVal: duration(),
        ])
        String offsetText = '2020-01-02T03:04:05+01:00'
        Map<String, Object> rec = mapOf(
                'dateVal', '2020-01-02',
                'timeVal', '03:04:05',
                'offsetVal', offsetText,
                'dateTimeVal', '2020-01-02T03:04:05Z',
                'durationVal', '1500',
        )

        new DbGenericReadMapper().apply((TransactionContext) null, rec, model)

        assertEquals(LocalDate.of(2020, 1, 2), rec.get('dateVal'))
        assertEquals(LocalTime.of(3, 4, 5), rec.get('timeVal'))
        assertEquals(ZonedDateTime.parse(offsetText), rec.get('offsetVal'))
        assertEquals(LocalDateTime.of(2020, 1, 2, 3, 4, 5), rec.get('dateTimeVal'))
        assertEquals(Duration.ofMillis(1500), rec.get('durationVal'))
    }

    @Test
    void applyConvertsMiscellaneousStringsToTheirDeclaredTypes() {
        DslObject model = readModel([
                binaryVal  : binary(),
                objectIdVal: objectId(),
        ])
        String base64 = Base64.getEncoder().encodeToString('ab'.getBytes('UTF-8'))
        Map<String, Object> rec = mapOf(
                'binaryVal', base64,
                'objectIdVal', '507f1f77bcf86cd799439011',
        )

        new DbGenericReadMapper().apply((TransactionContext) null, rec, model)

        Binary binary = (Binary) rec.get('binaryVal')
        assertArrayEquals('ab'.getBytes('UTF-8'), binary.getData())
        assertEquals(new ObjectId('507f1f77bcf86cd799439011'), rec.get('objectIdVal'))
    }

    @Test
    void applyTrimsPlainStringsAndParsesBooleans() {
        DslObject model = readModel([
                code: string(),
                flag: bool(),
        ])
        Map<String, Object> rec = mapOf(
                'code', 'P1   ',
                'flag', 'TRUE',
        )

        new DbGenericReadMapper().apply((TransactionContext) null, rec, model)

        assertEquals('P1', rec.get('code'))
        assertEquals(Boolean.TRUE, rec.get('flag'))
    }

    /**
     * QUIRK: a parsed false survives traversal; MapTraverse only drops null and empty containers,
     * not falsy scalars.
     */
    @Test
    void applyKeepsAParsedFalseBoolean() {
        DslObject model = readModel([flag: bool()])
        Map<String, Object> rec = mapOf('flag', 'false')

        new DbGenericReadMapper().apply((TransactionContext) null, rec, model)

        assertEquals(Boolean.FALSE, rec.get('flag'))
    }

    @Test
    void applyLeavesValuesWithoutAConversionUntouched() {
        DslObject model = readModel([
                code      : string(),
                decimalVal: decimal(),
        ])
        BigDecimal original = new BigDecimal('2.5')
        Map<String, Object> rec = mapOf(
                'code', Integer.valueOf(5),
                'decimalVal', original,
        )

        new DbGenericReadMapper().apply((TransactionContext) null, rec, model)

        assertEquals(Integer.valueOf(5), rec.get('code'))
        assertSame(original, rec.get('decimalVal'))
    }

    // =====================================================================
    // apply: localized strings
    // =====================================================================

    @Test
    void applyWrapsAStringValueOfALocalizedProperty() {
        DslObject model = readModel([title: string().localized()])
        Map<String, Object> rec = mapOf('title', 'Hello')

        new DbGenericReadMapper().apply((TransactionContext) null, rec, model)

        Object value = rec.get('title')
        assertTrue(value instanceof LocalizedString)
        assertEquals('Hello', ((LocalizedString) value).getText())
        assertNull(((LocalizedString) value).getLocalized())
    }

    @Test
    void applyWrapsALocalizedMapValue() {
        DslObject model = readModel([title: string().localized()])
        Map<String, String> localized = [en: 'Hello']
        Map<String, Object> rec = mapOf('title', localized)

        new DbGenericReadMapper().apply((TransactionContext) null, rec, model)

        Object value = rec.get('title')
        assertTrue(value instanceof LocalizedString)
        assertNull(((LocalizedString) value).getText())
        assertSame(localized, ((LocalizedString) value).getLocalized())
    }

    // =====================================================================
    // apply: absent values
    // =====================================================================

    @Test
    void applyRemovesNullPropertyValues() {
        DslObject model = readModel([code: string(), name: string()])
        Map<String, Object> rec = new LinkedHashMap<String, Object>()
        rec.put('code', 'P1')
        rec.put('name', null)

        new DbGenericReadMapper().apply((TransactionContext) null, rec, model)

        assertEquals('P1', rec.get('code'))
        assertFalse(rec.containsKey('name'))
    }

    @Test
    void applyRemovesEmptyObjectValues() {
        DslObject model = readModel([details: object([id: string()])])
        Map<String, Object> rec = mapOf('details', new LinkedHashMap<String, Object>())

        new DbGenericReadMapper().apply((TransactionContext) null, rec, model)

        assertFalse(rec.containsKey('details'))
    }

    // =====================================================================
    // apply: maxItems limits
    // =====================================================================

    @Test
    void applyEnforcesObjectMaxItemsAtTheBoundary() {
        int original = ApplicationEnvironment.getLimitMaxItems()
        try {
            ApplicationEnvironmentTestSupport.setLimitMaxItems(10)
            DslObject model = readModel([details: object([a: string(), b: string()]).maxItems(2)])
            Map<String, Object> within = mapOf('details', mapOf('a', 'x', 'b', 'y'))

            new DbGenericReadMapper().apply((TransactionContext) null, within, model)

            assertEquals([a: 'x', b: 'y'], within.get('details'))

            Map<String, Object> over = mapOf('details', mapOf('a', 'x', 'b', 'y', 'c', 'z'))
            IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
                new DbGenericReadMapper().apply((TransactionContext) null, over, model)
            }
            assertEquals('Max limit of items in map exceeded. limit: 2 , actual size: 3 , property: details',
                    ex.getMessage())
        } finally {
            ApplicationEnvironmentTestSupport.setLimitMaxItems(original)
        }
    }

    @Test
    void applyEnforcesArrayMaxItemsAtTheBoundary() {
        int original = ApplicationEnvironment.getLimitMaxItems()
        try {
            ApplicationEnvironmentTestSupport.setLimitMaxItems(10)
            DslObject model = readModel([tags: array(string()).maxItems(2)])
            List<String> withinList = new ArrayList<String>()
            withinList.add('a ')
            withinList.add('b ')
            Map<String, Object> within = mapOf('tags', withinList)

            new DbGenericReadMapper().apply((TransactionContext) null, within, model)

            assertEquals(['a', 'b'], within.get('tags'))

            List<String> overList = new ArrayList<String>()
            overList.add('a')
            overList.add('b')
            overList.add('c')
            Map<String, Object> over = mapOf('tags', overList)
            IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
                new DbGenericReadMapper().apply((TransactionContext) null, over, model)
            }
            assertEquals('Max limit of items in list exceeded. limit: 2 , actual size: 3 , property: tags',
                    ex.getMessage())
        } finally {
            ApplicationEnvironmentTestSupport.setLimitMaxItems(original)
        }
    }

    @Test
    void applyEnforcesMaxItemsOnEachArrayItemObject() {
        int original = ApplicationEnvironment.getLimitMaxItems()
        try {
            ApplicationEnvironmentTestSupport.setLimitMaxItems(10)
            DslObject model = readModel([rows: array(object([a: string(), b: string()]).maxItems(2))])
            List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>()
            rows.add(mapOf('a', 'x', 'b', 'y', 'c', 'z'))
            Map<String, Object> rec = mapOf('rows', rows)

            IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
                new DbGenericReadMapper().apply((TransactionContext) null, rec, model)
            }
            assertEquals('Max limit of items in map exceeded. limit: 2 , actual size: 3 , property: rows',
                    ex.getMessage())
        } finally {
            ApplicationEnvironmentTestSupport.setLimitMaxItems(original)
        }
    }

    @Test
    void applyFallsBackToTheGlobalLimitWhenModelMaxItemsIsZero() {
        int original = ApplicationEnvironment.getLimitMaxItems()
        try {
            ApplicationEnvironmentTestSupport.setLimitMaxItems(2)
            DslObject model = readModel([tags: array(string())])
            List<String> tags = new ArrayList<String>()
            tags.add('a')
            tags.add('b')
            tags.add('c')
            Map<String, Object> rec = mapOf('tags', tags)

            IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
                new DbGenericReadMapper().apply((TransactionContext) null, rec, model)
            }
            assertEquals('Max limit of items in list exceeded. limit: 2 , actual size: 3 , property: tags',
                    ex.getMessage())
        } finally {
            ApplicationEnvironmentTestSupport.setLimitMaxItems(original)
        }
    }

    // =====================================================================
    // local fixtures (one-off type matrix for this suite)
    // =====================================================================

    private static DslObject readModel(Map<String, ? extends DslModelItem> properties) {
        return object(properties).json(false).build()
    }

    private static MapTraverse.TraverseContext traverseContext(DslModelItem meta, Object value) {
        MapTraverse.TraverseContext ctx = new MapTraverse.TraverseContext()
        ctx.meta = meta
        ctx.value = value
        return ctx
    }

    private static Map<String, Object> mapOf(Object... keysAndValues) {
        Map<String, Object> result = new LinkedHashMap<String, Object>()
        for (int i = 0; i < keysAndValues.length; i += 2) {
            result.put((String) keysAndValues[i], keysAndValues[i + 1])
        }
        return result
    }
}
