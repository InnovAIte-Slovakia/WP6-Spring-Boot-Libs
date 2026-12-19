package com.gratex.bl.rql.match

import com.gratex.rqlAntlr.model.ITraverse
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static com.gratex.bl.rql.match.MatchFixtures.tr
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link TreeOpMatch}, in source member order.
 */
@CompileStatic
class TreeOpMatchTest {

    @Test
    void constructorStoresOperator() {
        assertEquals('or', new TreeOpMatch('or').op)
    }

    @Test
    void nodeTreeMatchesWhenSecondItemUsesTargetOperator() {
        assertTrue(new TreeOpMatch('and').test(tr('a=1&b=2')))
        assertTrue(new TreeOpMatch('or').test(tr('a=1|b=2')))
    }

    @Test
    void nodeTreeWithoutTargetOperatorDoesNotMatch() {
        assertFalse(new TreeOpMatch('or').test(tr('a=1&b=2')))
    }

    @Test
    void nodeTreeRecursesIntoNestedNodeTree() {
        assertTrue(new TreeOpMatch('or').test(tr('(a=1|b=2)&c=3')))
    }

    @Test
    void nodeTreeRecursesIntoNestedCallOperator() {
        assertTrue(new TreeOpMatch('or').test(tr('a=1&or(eq(b,2),eq(c,3))')))
    }

    @Test
    void callOperatorMatchesItsOwnOperator() {
        assertTrue(new TreeOpMatch('and').test(tr('and(eq(a,1),eq(b,2))')))
        assertTrue(new TreeOpMatch('or').test(tr('or(eq(a,1),eq(b,2))')))
    }

    @Test
    void callOperatorWithoutTargetOperatorDoesNotMatch() {
        assertFalse(new TreeOpMatch('or').test(tr('and(eq(a,1),eq(b,2))')))
    }

    @Test
    void callOperatorIgnoresNonTraverseArguments() {
        assertFalse(new TreeOpMatch('or').test(tr('in(a,(1,2,3))')))
    }

    @Test
    void comparisonTraverseDoesNotMatch() {
        assertFalse(new TreeOpMatch('and').test(tr('a=1')))
    }

    @Test
    void nullTraverseDoesNotMatch() {
        assertFalse(new TreeOpMatch('and').test((ITraverse) null))
    }
}
