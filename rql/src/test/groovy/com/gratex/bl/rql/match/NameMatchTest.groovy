package com.gratex.bl.rql.match

import com.gratex.rqlAntlr.model.ITraverse

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static com.gratex.bl.rql.match.MatchFixtures.tr
import static com.gratex.bl.rql.match.Matcher.minLength
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link NameMatch}, in source member order.
 */
@CompileStatic
class NameMatchTest {

    @Test
    void comparisonNodeMatchesNameRegardlessOfOperator() {
        assertTrue(new NameMatch('a', ValueMatch.acceptAll).test(tr('a=1')))
        assertTrue(new NameMatch('a', ValueMatch.acceptAll).test(tr('ne(a,1)')))
    }

    @Test
    void comparisonNodeWithDifferentNameDoesNotMatch() {
        assertFalse(new NameMatch('b', ValueMatch.acceptAll).test(tr('a=1')))
    }

    @Test
    void callOperatorMatchesTypedFirstName() {
        assertTrue(new NameMatch('a', ValueMatch.acceptAll).test(tr('eq(a,1)')))
    }

    @Test
    void callOperatorWithOtherThanTwoArgumentsDoesNotMatch() {
        assertFalse(new NameMatch('x', ValueMatch.acceptAll).test(tr('select(x)')))
    }

    @Test
    void valuePredicateIsAppliedToMatchedValue() {
        assertFalse(new NameMatch('a', minLength(3)).test(tr('a=1')))
        assertTrue(new NameMatch('a', minLength(3)).test(tr('a=123')))
    }

    @Test
    void nullTraverseDoesNotMatch() {
        assertFalse(new NameMatch('a', ValueMatch.acceptAll).test((ITraverse) null))
    }

    @Test
    void toStringRecordsNameAndValuePredicate() {
        assertEquals('*(a,*)', new NameMatch('a', ValueMatch.acceptAll).toString())
    }
}
