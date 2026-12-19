package com.gratex.bl.rql.match

import com.gratex.rqlAntlr.model.ITraverse
import com.gratex.rqlAntlr.model.IValue
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.util.function.Predicate

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

import static com.gratex.bl.rql.match.MatchFixtures.tr
import static com.gratex.bl.rql.match.Matcher.minLength
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link ItemMatch}, in source member order.
 */
@CompileStatic
class ItemMatchTest {

    @Test
    void comparisonNodeMatchesOperatorAndName() {
        assertTrue(new ItemMatch('eq', 'a', ValueMatch.acceptAll).test(tr('a=1')))
    }

    @Test
    void comparisonNodeWithDifferentOperatorDoesNotMatch() {
        assertFalse(new ItemMatch('ne', 'a', ValueMatch.acceptAll).test(tr('a=1')))
    }

    @Test
    void comparisonNodeWithDifferentNameDoesNotMatch() {
        assertFalse(new ItemMatch('eq', 'b', ValueMatch.acceptAll).test(tr('a=1')))
    }

    @Test
    void nullNameMatchesAnyComparisonName() {
        assertTrue(new ItemMatch('eq', null, ValueMatch.acceptAll).test(tr('a=1')))
    }

    @Test
    void callOperatorMatchesOperatorAndTypedFirstName() {
        assertTrue(new ItemMatch('eq', 'a', ValueMatch.acceptAll).test(tr('eq(a,1)')))
    }

    @Test
    void callOperatorWithDifferentOperatorDoesNotMatch() {
        assertFalse(new ItemMatch('ne', 'a', ValueMatch.acceptAll).test(tr('eq(a,1)')))
    }

    @Test
    void callOperatorWithOtherThanTwoArgumentsDoesNotMatch() {
        assertFalse(new ItemMatch('select', 'x', ValueMatch.acceptAll).test(tr('select(x)')))
    }

    @Test
    void callOperatorWhoseArgumentsAreNotValuesDoesNotMatch() {
        assertFalse(new ItemMatch('and', null, ValueMatch.acceptAll).test(tr('and(eq(a,1),eq(b,2))')))
    }

    @Test
    void valuePredicateIsAppliedToMatchedValue() {
        Predicate<IValue> atLeast3 = minLength(3)

        assertFalse(new ItemMatch('eq', 'a', atLeast3).test(tr('a=1')))
        assertTrue(new ItemMatch('eq', 'a', atLeast3).test(tr('a=123')))
    }

    @Test
    void nullTraverseDoesNotMatch() {
        assertFalse(new ItemMatch('eq', 'a', ValueMatch.acceptAll).test((ITraverse) null))
    }

    @Test
    void toStringRecordsOperatorNameAndValuePredicate() {
        assertEquals('eq(a,*)', new ItemMatch('eq', 'a', ValueMatch.acceptAll).toString())
    }
}
