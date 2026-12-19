// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

import java.time.LocalDate
import java.util.stream.Stream

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link FastUtils}, the safety net for a possible rewrite.
 *
 * Every test records the OBSERVED contract of the current implementation. QUIRK-marked tests
 * document non-obvious but established behavior that must survive a rewrite unchanged; they are
 * not bug claims and change only with a deliberate production behavior change.
 *
 * Organized in member order. All fixtures are local so the suite stays self-contained and
 * deterministic.
 */
@CompileStatic
class FastUtilsTest {

    // =====================================================================
    // equal
    // =====================================================================

    @Test
    void equalOfTheSameInstanceIsTrue() {
        Object value = new Object()

        assertTrue(FastUtils.equal(value, value))
    }

    @Test
    void equalOfTwoNullsIsTrue() {
        assertTrue(FastUtils.equal((Object) null, (Object) null))
    }

    @ParameterizedTest(name = '{0}')
    @MethodSource('equalWithOneNullCases')
    void equalOfAValueAndNullIsFalse(String name, Object left, Object right) {
        assertFalse(FastUtils.equal(left, right))
    }

    @ParameterizedTest(name = '{0}')
    @MethodSource('equalValueCases')
    void equalComparesValuesWithEquals(String name, Object left, Object right, boolean expected) {
        assertEquals(expected, FastUtils.equal(left, right))
    }

    /**
     * QUIRK: both-BigDecimal arguments are compared with compareTo, so values that differ only
     * in scale are equal even though BigDecimal.equals reports false; verified at runtime.
     */
    @Test
    void equalOfBigDecimalsWithDifferentScalesIsTrue() {
        BigDecimal coarser = new BigDecimal('1.0')
        BigDecimal finer = new BigDecimal('1.00')

        assertTrue(FastUtils.equal((Object) coarser, (Object) finer))
        assertFalse(coarser.equals(finer))
    }

    @Test
    void equalOfBigDecimalsWithDifferentValuesIsFalse() {
        assertFalse(FastUtils.equal((Object) new BigDecimal('1.0'), (Object) new BigDecimal('1.01')))
    }

    /**
     * QUIRK: the compareTo path applies only when BOTH arguments are BigDecimal; a BigDecimal
     * and a plain number with the same value fall through to Object.equals and are unequal.
     */
    @Test
    void equalOfBigDecimalAndIntegerWithTheSameValueIsFalse() {
        assertFalse(FastUtils.equal((Object) new BigDecimal('1.0'), (Object) Integer.valueOf(1)))
    }

    /**
     * QUIRK: arrays are not compared element-wise; two distinct arrays with the same content are
     * unequal because Object.equals keeps reference identity for arrays.
     */
    @Test
    void equalOfTwoArraysWithTheSameContentIsFalse() {
        Object[] first = ['a', 'b'] as Object[]
        Object[] second = ['a', 'b'] as Object[]

        assertFalse(FastUtils.equal((Object) first, (Object) second))
        assertTrue(FastUtils.equal((Object) first, (Object) first))
    }

    // =====================================================================
    // intersectDate
    // =====================================================================

    @ParameterizedTest(name = '{0}')
    @MethodSource('intersectDateOverlapCases')
    void intersectDateReturnsTheSharedPortion(String name,
                                              LocalDate begin1,
                                              LocalDate end1,
                                              LocalDate begin2,
                                              LocalDate end2,
                                              Pair<LocalDate, LocalDate> expected) {
        assertEquals(expected, FastUtils.intersectDate(begin1, end1, begin2, end2))
    }

    @ParameterizedTest(name = '{0}')
    @MethodSource('intersectDateDisjointCases')
    void intersectDateReturnsNullWhenTheRangesDoNotOverlap(String name,
                                                           LocalDate begin1,
                                                           LocalDate end1,
                                                           LocalDate begin2,
                                                           LocalDate end2) {
        assertNull(FastUtils.intersectDate(begin1, end1, begin2, end2))
    }

    @ParameterizedTest(name = '{0}')
    @MethodSource('intersectDateNullArgumentCases')
    void intersectDateThrowsNullPointerExceptionOnADereferencedNull(String name,
                                                                    LocalDate begin1,
                                                                    LocalDate end1,
                                                                    LocalDate begin2,
                                                                    LocalDate end2) {
        assertThrows(NullPointerException) {
            FastUtils.intersectDate(begin1, end1, begin2, end2)
        }
    }

    /**
     * QUIRK: end1 is read before begin1, so a null begin1 is never dereferenced when end1
     * already lies before begin2 and the method returns null instead of throwing; verified at
     * runtime.
     */
    @Test
    void intersectDateReturnsNullWithoutReadingNullBeginWhenFirstRangeEndsFirst() {
        assertNull(FastUtils.intersectDate(null, date(1, 1), date(1, 10), date(1, 20)))
    }

    // =====================================================================
    // unionDate
    // =====================================================================

    @ParameterizedTest(name = '{0}')
    @MethodSource('unionDateMergedCases')
    void unionDateReturnsTheCombinedSpan(String name,
                                         LocalDate begin1,
                                         LocalDate end1,
                                         LocalDate begin2,
                                         LocalDate end2,
                                         Pair<LocalDate, LocalDate> expected) {
        assertEquals(expected, FastUtils.unionDate(begin1, end1, begin2, end2))
    }

    @ParameterizedTest(name = '{0}')
    @MethodSource('unionDateDisjointCases')
    void unionDateReturnsNullWhenTheRangesAreTooFarApart(String name,
                                                         LocalDate begin1,
                                                         LocalDate end1,
                                                         LocalDate begin2,
                                                         LocalDate end2) {
        assertNull(FastUtils.unionDate(begin1, end1, begin2, end2))
    }

    @ParameterizedTest(name = '{0}')
    @MethodSource('unionDateNullArgumentCases')
    void unionDateThrowsNullPointerExceptionOnADereferencedNull(String name,
                                                                LocalDate begin1,
                                                                LocalDate end1,
                                                                LocalDate begin2,
                                                                LocalDate end2) {
        assertThrows(NullPointerException) {
            FastUtils.unionDate(begin1, end1, begin2, end2)
        }
    }

    /**
     * QUIRK: end1 and begin2 are read before begin1, so a null begin1 returns null instead of
     * throwing when the ranges are far apart; verified at runtime.
     */
    @Test
    void unionDateReturnsNullWithoutReadingNullBeginWhenRangesAreFarApart() {
        assertNull(FastUtils.unionDate(null, date(1, 1), date(1, 10), date(1, 20)))
    }

    /**
     * QUIRK: adjacency is enough to merge. Ranges that end and begin on consecutive days are
     * unioned even though they do not overlap; verified at runtime.
     */
    @Test
    void unionDateMergesRangesEndingOneDayBeforeTheOtherBegins() {
        assertEquals(pair(date(1, 1), date(1, 20)),
                FastUtils.unionDate(date(1, 1), date(1, 10), date(1, 11), date(1, 20)))
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static LocalDate date(int month, int day) {
        LocalDate.of(2024, month, day)
    }

    private static Pair<LocalDate, LocalDate> pair(LocalDate left, LocalDate right) {
        new Pair<LocalDate, LocalDate>(left, right)
    }

    private static Stream<Arguments> equalWithOneNullCases() {
        Stream.of(
                Arguments.of('left null', null, (Object) 'value'),
                Arguments.of('right null', (Object) 'value', null)
        )
    }

    private static Stream<Arguments> equalValueCases() {
        Stream.of(
                Arguments.of('equal strings', (Object) new String('same'), (Object) new String('same'), true),
                Arguments.of('different strings', (Object) 'same', (Object) 'other', false),
                Arguments.of('equal integers', (Object) Integer.valueOf(42), (Object) Integer.valueOf(42), true),
                Arguments.of('different integers', (Object) Integer.valueOf(42), (Object) Integer.valueOf(43), false),
                Arguments.of('equal lists', (Object) ['a', 'b'], (Object) ['a', 'b'], true),
                Arguments.of('different types with the same text', (Object) '1', (Object) Integer.valueOf(1), false)
        )
    }

    private static Stream<Arguments> intersectDateOverlapCases() {
        Stream.of(
                Arguments.of('partial overlap',
                        date(1, 1), date(1, 31), date(1, 15), date(2, 15), pair(date(1, 15), date(1, 31))),
                Arguments.of('partial overlap with swapped arguments',
                        date(1, 15), date(2, 15), date(1, 1), date(1, 31), pair(date(1, 15), date(1, 31))),
                Arguments.of('first range contains the second',
                        date(1, 1), date(1, 31), date(1, 10), date(1, 20), pair(date(1, 10), date(1, 20))),
                Arguments.of('second range contains the first',
                        date(1, 10), date(1, 20), date(1, 1), date(1, 31), pair(date(1, 10), date(1, 20))),
                Arguments.of('equal ranges',
                        date(1, 1), date(1, 10), date(1, 1), date(1, 10), pair(date(1, 1), date(1, 10))),
                Arguments.of('ranges touching on one day',
                        date(1, 1), date(1, 10), date(1, 10), date(1, 20), pair(date(1, 10), date(1, 10)))
        )
    }

    private static Stream<Arguments> intersectDateDisjointCases() {
        Stream.of(
                Arguments.of('first range ends before the second begins',
                        date(1, 1), date(1, 5), date(1, 10), date(1, 15)),
                Arguments.of('first range begins after the second ends',
                        date(1, 20), date(1, 25), date(1, 1), date(1, 5)),
                Arguments.of('ranges are exactly one day apart',
                        date(1, 1), date(1, 9), date(1, 10), date(1, 20)),
                Arguments.of('ranges are exactly one day apart with swapped arguments',
                        date(1, 10), date(1, 20), date(1, 1), date(1, 9))
        )
    }

    private static Stream<Arguments> intersectDateNullArgumentCases() {
        Stream.of(
                Arguments.of('null end1', date(1, 1), null, date(1, 10), date(1, 20)),
                Arguments.of('null begin2', date(1, 1), date(1, 10), null, date(1, 20)),
                Arguments.of('null end2', date(1, 1), date(1, 10), date(1, 5), null),
                Arguments.of('null begin1 when the ranges overlap', null, date(1, 10), date(1, 5), date(1, 20))
        )
    }

    private static Stream<Arguments> unionDateMergedCases() {
        Stream.of(
                Arguments.of('partial overlap',
                        date(1, 1), date(1, 10), date(1, 5), date(1, 20), pair(date(1, 1), date(1, 20))),
                Arguments.of('partial overlap with swapped arguments',
                        date(1, 5), date(1, 20), date(1, 1), date(1, 10), pair(date(1, 1), date(1, 20))),
                Arguments.of('first range contains the second',
                        date(1, 1), date(1, 31), date(1, 10), date(1, 20), pair(date(1, 1), date(1, 31))),
                Arguments.of('second range contains the first',
                        date(1, 10), date(1, 20), date(1, 1), date(1, 31), pair(date(1, 1), date(1, 31))),
                Arguments.of('equal ranges',
                        date(1, 1), date(1, 10), date(1, 1), date(1, 10), pair(date(1, 1), date(1, 10))),
                Arguments.of('ranges touching on one day',
                        date(1, 1), date(1, 10), date(1, 10), date(1, 20), pair(date(1, 1), date(1, 20)))
        )
    }

    private static Stream<Arguments> unionDateDisjointCases() {
        Stream.of(
                Arguments.of('exactly one day separates the ranges',
                        date(1, 1), date(1, 10), date(1, 12), date(1, 20)),
                Arguments.of('exactly one day separates the ranges with swapped arguments',
                        date(1, 12), date(1, 20), date(1, 1), date(1, 10)),
                Arguments.of('first range ends long before the second begins',
                        date(1, 1), date(1, 5), date(1, 20), date(1, 25)),
                Arguments.of('first range begins long after the second ends',
                        date(1, 20), date(1, 25), date(1, 1), date(1, 5))
        )
    }

    private static Stream<Arguments> unionDateNullArgumentCases() {
        Stream.of(
                Arguments.of('null end1', date(1, 1), null, date(1, 10), date(1, 20)),
                Arguments.of('null begin2', date(1, 1), date(1, 10), null, date(1, 20)),
                Arguments.of('null end2', date(1, 1), date(1, 10), date(1, 5), null),
                Arguments.of('null begin1 when the ranges are close', null, date(1, 10), date(1, 5), date(1, 20))
        )
    }
}
