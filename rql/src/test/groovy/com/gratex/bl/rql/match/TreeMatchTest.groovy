package com.gratex.bl.rql.match

import com.gratex.rqlAntlr.model.ITraverse
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.util.function.Predicate

import static com.gratex.bl.rql.match.MatchFixtures.tr
import static com.gratex.bl.rql.match.Matcher.$eq
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link TreeMatch}, in source member order. The predicate combinators
 * built on TreeMatch are covered in MatchTest; this suite pins the constructor state and the
 * collect branches that the combinators do not exercise directly.
 */
@CompileStatic
class TreeMatchTest {

    @Test
    void constructorStoresOperatorConditionsAndMode() {
        List<Predicate<ITraverse>> conds = [$eq('a'), $eq('b')] as List<Predicate<ITraverse>>

        TreeMatch match = new TreeMatch('and', conds, true)

        assertEquals('and', match.op)
        assertSame(conds, match.conds)
        assertTrue(match.isAny())
    }

    @Test
    void anyModeMatchesWhenOneConditionMatches() {
        TreeMatch match = new TreeMatch('and', [$eq('a'), $eq('z')] as List<Predicate<ITraverse>>, true)

        assertTrue(match.test(tr('a=1')))
    }

    @Test
    void anyModeFailsWhenNoConditionMatches() {
        TreeMatch match = new TreeMatch('and', [$eq('y'), $eq('z')] as List<Predicate<ITraverse>>, true)

        assertFalse(match.test(tr('a=1')))
    }

    @Test
    void allModeRequiresEveryCondition() {
        TreeMatch match = new TreeMatch('and', [$eq('a'), $eq('b')] as List<Predicate<ITraverse>>, false)

        assertTrue(match.test(tr('a=1&b=2')))
        assertFalse(match.test(tr('a=1&c=3')))
    }

    @Test
    void andCollectSplitsFlatAndTree() {
        TreeMatch match = new TreeMatch('and', [$eq('b')] as List<Predicate<ITraverse>>, false)

        assertTrue(match.test(tr('a=1&b=2')))
    }

    @Test
    void andCollectRequiresEachConditionInEveryBranchOfOrTree() {
        TreeMatch match = new TreeMatch('and', [$eq('a'), $eq('b')] as List<Predicate<ITraverse>>, false)

        assertFalse(match.test(tr('a=1|b=2')))
    }

    @Test
    void andCollectRecursesIntoExplicitAndCall() {
        TreeMatch match = new TreeMatch('and', [$eq('c')] as List<Predicate<ITraverse>>, false)

        assertTrue(match.test(tr('and(eq(a,1),eq(b,2),eq(c,3))')))
    }

    @Test
    void andCollectRecursesIntoNestedJunctionArgument() {
        TreeMatch match = new TreeMatch('and', [$eq('c')] as List<Predicate<ITraverse>>, false)

        assertTrue(match.test(tr('and(or(eq(a,1),eq(b,2)),eq(c,3))')))
    }

    @Test
    void orCollectRecursesIntoNestedNodeTree() {
        TreeMatch match = new TreeMatch('or', [$eq('c')] as List<Predicate<ITraverse>>, false)

        assertTrue(match.test(tr('(a=1&b=2)|c=3')))
    }

    @Test
    void oppositeOperatorCallIsHandledAsAllBranches() {
        TreeMatch match = new TreeMatch('or', [$eq('a')] as List<Predicate<ITraverse>>, false)

        assertFalse(match.test(tr('and(eq(a,1),eq(b,2))')))
    }

    @Test
    void nonTreeTraverseIsWrappedAsSingleNode() {
        TreeMatch match = new TreeMatch('and', [$eq('a')] as List<Predicate<ITraverse>>, false)

        assertTrue(match.test(tr('a=1')))
    }

    @Test
    void nullTraverseDoesNotMatchConditions() {
        TreeMatch match = new TreeMatch('and', [$eq('a')] as List<Predicate<ITraverse>>, false)

        assertFalse(match.test((ITraverse) null))
    }

    @Test
    void toStringRecordsOperatorAndConditions() {
        assertEquals('and(eq(a,*),eq(b,*))', new TreeMatch('and', [$eq('a'), $eq('b')] as List<Predicate<ITraverse>>, false).toString())
    }
}
