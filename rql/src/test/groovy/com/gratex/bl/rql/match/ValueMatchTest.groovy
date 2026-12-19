package com.gratex.bl.rql.match

import com.gratex.rqlAntlr.model.IArrayValue
import com.gratex.rqlAntlr.model.IValue
import com.gratex.rqlAntlr.model.ValueType
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.util.function.Predicate

import static com.gratex.bl.rql.match.MatchFixtures.array
import static com.gratex.bl.rql.match.MatchFixtures.string
import static com.gratex.bl.rql.match.MatchFixtures.typed
import static com.gratex.bl.rql.match.Matcher.minLength
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.when

/**
 * Behavior-pinning tests for the abstract {@link ValueMatch} dispatcher, exercised through the
 * minLength implementation. Signature-accepted shapes that production does not currently emit
 * (null array contents, a plain IValue) are pinned because a rewrite must keep them.
 */
@CompileStatic
class ValueMatchTest {

    @Test
    void typedValueIsDelegatedToStringTest() {
        assertTrue(minLength(3).test(typed(ValueType.string, 'abc')))
        assertFalse(minLength(3).test(typed(ValueType.string, 'ab')))
    }

    @Test
    void arrayValuePassesWhenEveryElementPasses() {
        assertTrue(minLength(2).test(array(string('ab'), string('cd'))))
    }

    @Test
    void arrayValueFailsWhenAnyElementFails() {
        assertFalse(minLength(2).test(array(string('ab'), string('c'))))
    }

    @Test
    void emptyArrayValuePassesVacuously() {
        assertTrue(minLength(2).test(array()))
    }

    @Test
    void arrayValueWithNullContentsFails() {
        IArrayValue value = mock(IArrayValue)
        when(value.getValues()).thenReturn(null)

        assertFalse(minLength(2).test((IValue) value))
    }

    @Test
    void plainIValueIsRejected() {
        IValue value = mock(IValue)

        assertFalse(minLength(0).test(value))
    }

    @Test
    void nullValueIsRejected() {
        assertFalse(minLength(0).test((IValue) null))
    }

    @Test
    void concreteStringTestSeesTheUnwrappedString() {
        Predicate<IValue> atLeastThree = minLength(3)

        assertTrue(atLeastThree.test(string('123')))
        assertFalse(atLeastThree.test(string('12')))
    }
}
