package com.gratex.bl.rql.match

import com.gratex.rqlAntlr.model.ITraverse
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static com.gratex.bl.rql.match.MatchFixtures.tr
import static com.gratex.bl.rql.match.Matcher.minLength
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link ItemsMatch}, in source member order.
 */
@CompileStatic
class ItemsMatchTest {

    @Test
    void comparisonNodeMatchesWhenOperatorIsInTheSet() {
        assertTrue(new ItemsMatch(['in', 'eq'] as Set<String>, 'a', ValueMatch.acceptAll).test(tr('a=1')))
    }

    @Test
    void comparisonNodeDoesNotMatchWhenOperatorIsOutsideTheSet() {
        assertFalse(new ItemsMatch(['ne'] as Set<String>, 'a', ValueMatch.acceptAll).test(tr('a=1')))
    }

    @Test
    void nullNameMatchesAnyComparisonName() {
        assertTrue(new ItemsMatch(['eq'] as Set<String>, null, ValueMatch.acceptAll).test(tr('a=1')))
    }

    @Test
    void callOperatorMatchesWhenOperatorIsInTheSet() {
        assertTrue(new ItemsMatch(['in', 'eq'] as Set<String>, 'a', ValueMatch.acceptAll).test(tr('eq(a,1)')))
    }

    @Test
    void callOperatorWithOtherThanTwoArgumentsDoesNotMatch() {
        assertFalse(new ItemsMatch(['select'] as Set<String>, null, ValueMatch.acceptAll).test(tr('select(x)')))
    }

    @Test
    void valuePredicateIsAppliedToMatchedValue() {
        assertFalse(new ItemsMatch(['eq'] as Set<String>, 'a', minLength(3)).test(tr('a=1')))
        assertTrue(new ItemsMatch(['eq'] as Set<String>, 'a', minLength(3)).test(tr('a=123')))
    }

    @Test
    void nullTraverseDoesNotMatch() {
        assertFalse(new ItemsMatch(['eq'] as Set<String>, 'a', ValueMatch.acceptAll).test((ITraverse) null))
    }

    @Test
    void toStringRecordsOperatorSetNameAndValuePredicate() {
        assertEquals('[eq](a,*)', new ItemsMatch(['eq'] as Set<String>, 'a', ValueMatch.acceptAll).toString())
    }
}
