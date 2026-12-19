package com.gratex.bl.rql.match

import com.gratex.rqlAntlr.model.ITraverse
import groovy.transform.CompileStatic

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

import org.junit.jupiter.api.Test

import static com.gratex.bl.rql.match.MatchFixtures.array
import static com.gratex.bl.rql.match.MatchFixtures.string
import static com.gratex.bl.rql.match.MatchFixtures.tr
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame

/**
 * Behavior-pinning tests for {@link Flatten}, in source member order.
 */
@CompileStatic
class FlattenTest {

    @Test
    void flattenOfComparisonReturnsSingleComparison() {
        ITraverse t = tr('a=1')

        assertEquals('[eq(a,1)]', Flatten.flatten(t).toString())
    }

    @Test
    void flattenOfAndTreeReturnsEveryItem() {
        ITraverse t = tr('a=1&b=2')

        assertEquals('[eq(a,1), eq(b,2)]', Flatten.flatten(t).toString())
    }

    @Test
    void flattenOfOrTreeReturnsEveryItem() {
        ITraverse t = tr('a=1|b=2')

        assertEquals('[eq(a,1), eq(b,2)]', Flatten.flatten(t).toString())
    }

    @Test
    void flattenRecursesIntoNestedAndCall() {
        ITraverse t = tr('a=1&and(eq(b,2),eq(c,3))')

        assertEquals('[eq(a,1), eq(b,2), eq(c,3)]', Flatten.flatten(t).toString())
    }

    @Test
    void flattenRecursesIntoNestedOrCall() {
        ITraverse t = tr('a=1&or(eq(b,2),eq(c,3))')

        assertEquals('[eq(a,1), eq(b,2), eq(c,3)]', Flatten.flatten(t).toString())
    }

    @Test
    void flattenRecursesIntoNestedNodeTree() {
        ITraverse t = tr('(a=1&b=2)|c=3')

        assertEquals('[eq(a,1), eq(b,2), eq(c,3)]', Flatten.flatten(t).toString())
    }

    @Test
    void flattenOfDeepMixedTreeReturnsEveryLeafInOrder() {
        ITraverse t = tr('(a=1|b=2)&and(or(eq(c,3),eq(d,4)),eq(e,5))')

        assertEquals('[eq(a,1), eq(b,2), eq(c,3), eq(d,4), eq(e,5)]', Flatten.flatten(t).toString())
    }

    @Test
    void flattenKeepsSelectCallOperatorWhole() {
        ITraverse t = tr('a=1&select(x)')

        assertEquals('[eq(a,1), select(x)]', Flatten.flatten(t).toString())
    }

    @Test
    void flattenKeepsSortCallOperatorWhole() {
        ITraverse t = tr('a=1&sort(x)&limit(15)')

        assertEquals('[eq(a,1), sort(x), limit(15)]', Flatten.flatten(t).toString())
    }

    @Test
    void flattenKeepsNonJunctionCallOperatorWhole() {
        ITraverse t = tr('in(a,(1,2,3))')

        assertEquals('[in(a,(1, 2, 3))]', Flatten.flatten(t).toString())
    }

    @Test
    void flattenOfArrayValueReturnsArrayValue() {
        ITraverse t = array(string('a'), string('b'))

        assertEquals(1, Flatten.flatten(t).size())
        assertSame(t, Flatten.flatten(t).get(0))
    }

    /**
     * QUIRK: flatten(null) returns a one-element list containing null instead of an empty list.
     */
    @Test
    void flattenOfNullReturnsSingletonNullList() {
        assertEquals(1, Flatten.flatten(null).size())
        assertNull(Flatten.flatten(null).get(0))
    }
}
