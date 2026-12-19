package com.gratex.bl.rql.match

import com.gratex.rqlAntlr.model.ITraverse
import com.gratex.rqlAntlr.model.IValue
import com.gratex.rqlAntlr.model.ValueType
import com.gratex.rqlAntlr.model.impl.ArrayValue
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

import java.util.function.Predicate
import java.util.stream.Stream

import static com.gratex.bl.rql.match.MatchFixtures.array
import static com.gratex.bl.rql.match.MatchFixtures.comparisonValue
import static com.gratex.bl.rql.match.MatchFixtures.tr
import static com.gratex.bl.rql.match.MatchFixtures.typed
import static com.gratex.bl.rql.match.Matcher.$and
import static com.gratex.bl.rql.match.Matcher.$eq
import static com.gratex.bl.rql.match.Matcher.$ge
import static com.gratex.bl.rql.match.Matcher.$gt
import static com.gratex.bl.rql.match.Matcher.$in
import static com.gratex.bl.rql.match.Matcher.$le
import static com.gratex.bl.rql.match.Matcher.$like
import static com.gratex.bl.rql.match.Matcher.$lt
import static com.gratex.bl.rql.match.Matcher.$ne
import static com.gratex.bl.rql.match.Matcher.$nin
import static com.gratex.bl.rql.match.Matcher.$or
import static com.gratex.bl.rql.match.Matcher.allAnyOf
import static com.gratex.bl.rql.match.Matcher.allOf
import static com.gratex.bl.rql.match.Matcher.andTree
import static com.gratex.bl.rql.match.Matcher.anyAnd
import static com.gratex.bl.rql.match.Matcher.anyOf
import static com.gratex.bl.rql.match.Matcher.anyOp
import static com.gratex.bl.rql.match.Matcher.anyOr
import static com.gratex.bl.rql.match.Matcher.contains
import static com.gratex.bl.rql.match.Matcher.exact
import static com.gratex.bl.rql.match.Matcher.minLength
import static com.gratex.bl.rql.match.Matcher.op
import static com.gratex.bl.rql.match.Matcher.orTree
import static com.gratex.bl.rql.match.Matcher.query
import static com.gratex.bl.rql.match.Matcher.regex
import static com.gratex.bl.rql.match.Matcher.startsWith
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for the {@link Matcher} factory and combinator API.
 *
 * Organized in source member order. QUIRK-marked tests record non-obvious but established
 * behavior (several helpers are named "allOf" while implementing "every item matches one test");
 * they are not bug claims and change only with a deliberate production change.
 */
@CompileStatic
class MatchTest {

    // =====================================================================
    // regex
    // =====================================================================

    @Test
    void regexMatchesTypedValueByRegularExpression() {
        ITraverse t = tr('a=abc')

        assertTrue(regex('a.*').test(comparisonValue(t)))
    }

    @Test
    void regexRejectsTypedValueThatDoesNotMatch() {
        ITraverse t = tr('a=xbc')

        assertFalse(regex('a.*').test(comparisonValue(t)))
    }

    @Test
    void regexRejectsNonTypedValue() {
        assertFalse(regex('.*').test(new ArrayValue(null)))
    }

    /**
     * QUIRK: the toString emits a leading "(" and the pattern, but no closing parenthesis or
     * trailing slash.
     */
    @Test
    void regexToStringRecordsObservedFormat() {
        assertEquals('/(.*/', regex('.*').toString())
    }

    // =====================================================================
    // anyOp
    // =====================================================================

    @Test
    void anyOpMatchesAnyOperatorWithGivenName() {
        ITraverse t = tr('a=1')

        assertTrue(anyOp('a').test(t))
        assertFalse(anyOp('b').test(t))
    }

    @Test
    void anyOpForwardsValuePredicate() {
        ITraverse t = tr('a=1')

        assertTrue(anyOp('a', minLength(1)).test(t))
        assertFalse(anyOp('a', minLength(2)).test(t))
    }

    @Test
    void anyOpToStringRecordsObservedFormat() {
        assertEquals('*(a,*)', anyOp('a').toString())
    }

    // =====================================================================
    // op
    // =====================================================================

    @Test
    void opMatchesAnyOfTheListedOperators() {
        ITraverse eq = tr('eq(a,1)')
        ITraverse ne = tr('ne(a,1)')

        assertTrue(op(['in', 'eq'] as Collection<String>, 'a').test(eq))
        assertFalse(op(['in', 'eq'] as Collection<String>, 'a').test(ne))
        assertTrue(op(['in', 'ne'] as Collection<String>, 'a').test(ne))
    }

    @Test
    void opWithoutNameMatchesAnyName() {
        ITraverse t = tr('eq(b,1)')

        assertTrue(op(['eq'] as Collection<String>).test(t))
    }

    @Test
    void opDeduplicatesOperatorCollectionIntoASet() {
        ItemsMatch match = op(['eq', 'eq'] as Collection<String>, 'a')

        assertEquals(1, match.op.size())
    }

    @Test
    void opToStringRecordsSetContentsAndName() {
        assertEquals('[eq](a,*)', op(['eq'] as Collection<String>, 'a').toString())
    }

    // =====================================================================
    // $eq, $ne, $lt, $gt, $le, $ge, $in, $nin, $like, contains, startsWith
    // =====================================================================

    static Stream<Arguments> itemFactories() {
        Stream.of(
                Arguments.of('eq', $eq('a')),
                Arguments.of('ne', $ne('a')),
                Arguments.of('lt', $lt('a')),
                Arguments.of('gt', $gt('a')),
                Arguments.of('le', $le('a')),
                Arguments.of('ge', $ge('a')),
                Arguments.of('in', $in('a')),
                Arguments.of('nin', $nin('a')),
                Arguments.of('like', $like('a')),
                Arguments.of('contains', contains('a')),
                Arguments.of('startsWith', startsWith('a'))
        )
    }

    @ParameterizedTest
    @MethodSource('itemFactories')
    void comparisonFactoryCreatesItemMatchWithOperator(String expectedOp, ItemMatch match) {
        assertEquals(expectedOp, match.op)
        assertEquals(expectedOp + '(a,*)', match.toString())
    }

    @Test
    void comparisonFactoryWithoutNameMatchesAnyName() {
        ITraverse t = tr('b=1')

        assertTrue($eq().test(t))
        assertEquals('eq(null,*)', $eq().toString())
    }

    @Test
    void comparisonFactoryWithValuePredicateAppliesIt() {
        ITraverse shortValue = tr('a=1')
        ITraverse longValue = tr('a=1234')

        assertFalse($eq('a', minLength(3)).test(shortValue))
        assertTrue($eq('a', minLength(3)).test(longValue))
    }

    // =====================================================================
    // minLength
    // =====================================================================

    @Test
    void minLengthAcceptsValueAtAndAboveBoundary() {
        Predicate<IValue> match = minLength(3)

        assertTrue(match.test(typed(ValueType.string, 'abc')))
        assertTrue(match.test(typed(ValueType.string, 'abcd')))
        assertFalse(match.test(typed(ValueType.string, 'ab')))
    }

    @Test
    void minLengthCountsCharactersNotValueType() {
        assertTrue(minLength(3).test(typed(ValueType.number, '123')))
    }

    @Test
    void minLengthAcceptsEveryElementOfArrayValue() {
        ArrayValue allLong = array(typed(ValueType.string, 'abc'), typed(ValueType.string, 'def'))

        assertTrue(minLength(3).test(allLong))
    }

    @Test
    void minLengthRejectsArrayValueWithOneShortElement() {
        ArrayValue oneShort = array(typed(ValueType.string, 'abc'), typed(ValueType.string, 'x'))

        assertFalse(minLength(3).test(oneShort))
    }

    @Test
    void minLengthAcceptsEmptyArrayValue() {
        assertTrue(minLength(3).test(new ArrayValue(null)))
    }

    @Test
    void minLengthRejectsNullValue() {
        assertFalse(minLength(3).test((IValue) null))
    }

    // =====================================================================
    // acceptAll
    // =====================================================================

    @Test
    void acceptAllAcceptsEveryValueIncludingNull() {
        assertTrue(ValueMatch.acceptAll.test(null))
        assertTrue(ValueMatch.acceptAll.test(typed(ValueType.string, 'x')))
    }

    @Test
    void acceptAllToStringRecordsStar() {
        assertEquals('*', ValueMatch.acceptAll.toString())
    }

    // =====================================================================
    // anyAnd
    // =====================================================================

    @Test
    void anyAndMatchesWhenAnyConditionMatchesAnyItem() {
        ITraverse t = tr('a=1234&and(eq(b,1234),eq(c,1234))')

        assertTrue(anyAnd(anyOp('a', minLength(3)), op(['in', 'eq'] as Collection<String>, 'b', minLength(3))).test(t))
        assertTrue(anyAnd($eq('a')).test(t))
        assertTrue(anyAnd(anyOp('a'), $eq('b')).test(tr('a=1234')))
    }

    @Test
    void anyAndFailsWhenNoConditionMatches() {
        assertFalse(anyAnd(anyOp('z')).test(tr('a=1234')))
    }

    @Test
    void anyAndFindsConditionInOrBranchAlongsideAnotherComparison() {
        ITraverse t = tr('a=1234&or(eq(b,1234),eq(d,1234))&eq(x,1234)')

        assertTrue(anyAnd(anyOp('a', minLength(3)), op(['in', 'eq'] as Collection<String>, 'b', minLength(3))).test(t))
    }

    @Test
    void anyAndOnOrTreeDoesNotMatch() {
        ITraverse t = tr('a=1234|and(or(eq(b,1234),eq(d,1234)),eq(c,1234))')

        assertFalse(anyAnd(anyOp('a', minLength(3)), op(['in', 'eq'] as Collection<String>, 'b', minLength(3))).test(t))
    }

    @Test
    void anyAndToStringRecordsAndOperatorAndConditions() {
        assertEquals('and(eq(a,*),eq(b,*))', anyAnd($eq('a'), $eq('b')).toString())
    }

    // =====================================================================
    // anyOr
    // =====================================================================

    @Test
    void anyOrMatchesWhenAnyConditionMatches() {
        assertTrue(anyOr($eq('a'), $eq('c')).test(tr('a=1|b=2')))
    }

    @Test
    void anyOrFailsWhenNoConditionMatches() {
        assertFalse(anyOr($eq('z')).test(tr('a=1')))
    }

    @Test
    void anyOrToStringRecordsOrOperatorAndConditions() {
        assertEquals('or(eq(a,*))', anyOr($eq('a')).toString())
    }

    // =====================================================================
    // andTree, orTree
    // =====================================================================

    @Test
    void andTreeReturnsTreeOpMatchForAnd() {
        assertEquals('and', andTree().op)
        assertTrue(andTree().test(tr('a=1&b=2')))
        assertFalse(andTree().test(tr('a=1|b=2')))
    }

    @Test
    void orTreeReturnsTreeOpMatchForOr() {
        assertEquals('or', orTree().op)
        assertTrue(orTree().test(tr('a=1|b=2')))
        assertFalse(orTree().test(tr('a=1&b=2')))
    }

    // =====================================================================
    // $and
    // =====================================================================

    @Test
    void andMatchesWhenEveryConditionMatchesAnItem() {
        ITraverse t = tr('a=1&b=2&c=3')

        assertTrue($and($eq('a'), $eq('b')).test(t))
        assertFalse($and($eq('a'), $eq('d')).test(t))
    }

    @Test
    void andListOverloadBehavesLikeVarargsOverload() {
        ITraverse t = tr('a=1&b=2&c=3')

        assertTrue($and([$eq('a'), $eq('b')]).test(t))
    }

    @Test
    void andFindsPredicatesInsideExplicitAndCall() {
        ITraverse t = tr('a=1&and(eq(b,2),eq(c,3))')

        assertTrue($and($eq('a'), $eq('b')).test(t))
        assertFalse($and($eq('a'), $eq('d')).test(t))
    }

    @Test
    void andDoesNotMatchOrTree() {
        assertFalse($and($eq('a'), $eq('b')).test(tr('a=1|b=2')))
    }

    /**
     * QUIRK: an empty condition list is vacuously true for any input.
     */
    @Test
    void andOfNoConditionsIsTrue() {
        assertTrue($and([]).test(tr('a=1|b=2')))
    }

    // =====================================================================
    // $or
    // =====================================================================

    @Test
    void orMatchesPredicatesInsideOrTree() {
        assertTrue($or($eq('a'), $eq('b')).test(tr('a=1|b=2')))
    }

    @Test
    void orDoesNotMatchAndTree() {
        assertFalse($or($eq('a'), $eq('b')).test(tr('a=1&b=2')))
    }

    @Test
    void orListOverloadBehavesLikeVarargsOverload() {
        assertTrue($or([$eq('a'), $eq('b')]).test(tr('a=1|b=2')))
    }

    // =====================================================================
    // anyOf
    // =====================================================================

    @Test
    void anyOfMatchesWhenEveryFlattenedItemMatchesOneTest() {
        assertTrue(anyOf($eq('a'), $eq('b')).test(tr('a=1&b=2')))
    }

    @Test
    void anyOfFailsWhenOneFlattenedItemHasNoMatchingTest() {
        assertFalse(anyOf($eq('a'), $eq('b')).test(tr('a=1&b=2&c=3')))
    }

    @Test
    void anyOfFailsWhenUtilityClauseIsNotOneOfTheTests() {
        assertFalse(anyOf($eq('a'), $eq('b')).test(tr('a=1&b=2&select(x)')))
    }

    @Test
    void anyOfIgnoresUtilityClausesAfterQueryFilter() {
        ITraverse t = query(tr('a=1&b=2&sort(x)'))

        assertTrue(anyOf($eq('a'), $eq('b')).test(t))
    }

    /**
     * QUIRK: anyOf renders itself as "allOf(...)".
     */
    @Test
    void anyOfToStringRecordsObservedName() {
        assertEquals('allOf(eq(a,*),eq(b,*))', anyOf($eq('a'), $eq('b')).toString())
    }

    // =====================================================================
    // allOf
    // =====================================================================

    @Test
    void allOfMatchesWhenEveryTestMatchesSomeItem() {
        ITraverse t = tr('a=1&b=2&c=3')

        assertTrue(allOf($eq('a'), $eq('b')).test(t))
        assertFalse(allOf($eq('a'), $eq('d')).test(t))
    }

    @Test
    void allOfMatchesAcrossOrTreeItems() {
        assertTrue(allOf($eq('a'), $eq('b')).test(tr('a=1|b=2')))
    }

    @Test
    void allOfToStringRecordsAllOfName() {
        assertEquals('allOf(eq(a,*))', allOf($eq('a')).toString())
    }

    // =====================================================================
    // allAnyOf
    // =====================================================================

    @Test
    void allAnyOfMatchesWhenAllRequiredAndAllPresentOptionalTestsAreSatisfied() {
        ITraverse t = tr('a=1&b=2')

        assertTrue(allAnyOf([$eq('a')], [$eq('b')]).test(t))
    }

    /**
     * QUIRK: allAnyOf appends required tests to the anyOf list, so any item that matches neither
     * list makes the whole predicate false even though the "required" tests are satisfied.
     */
    @Test
    void allAnyOfFailsWhenAnItemMatchesNeitherRequiredNorOptionalTest() {
        ITraverse t = tr('a=1&b=2&c=3')

        assertFalse(allAnyOf([$eq('a')], [$eq('b')]).test(t))
    }

    // =====================================================================
    // exact
    // =====================================================================

    @Test
    void exactMatchesWhenInputHasExactlyTheListedItems() {
        assertTrue(exact([$eq('a'), $eq('b')]).test(tr('a=1&b=2')))
    }

    /**
     * QUIRK: exact is allOf combined with anyOf, so an extra item that is not in the list makes it
     * false; it means "exactly these", not "at least these".
     */
    @Test
    void exactFailsWhenInputHasAnExtraItem() {
        assertFalse(exact([$eq('a'), $eq('b')]).test(tr('a=1&b=2&c=3')))
    }

    // =====================================================================
    // query
    // =====================================================================

    @Test
    void queryRemovesSortAndSelectClauses() {
        assertEquals('eq(a,1)', query(tr('a=1&select(x)&sort(y)')).toString())
    }

    @Test
    void queryOfOnlySelectClauseIsNull() {
        assertNull(query(tr('select(x)')))
    }

    // =====================================================================
    // predicate composition
    // =====================================================================

    @Test
    void predicatesComposeWithAndOperator() {
        Predicate<ITraverse> required = allOf($eq('a'))
        Predicate<ITraverse> optional = anyOf($eq('a'), $eq('b'))

        assertTrue(required.and(optional).test(tr('a=1&b=2')))
        assertFalse(required.and(optional).test(tr('b=1')))
    }

    @Test
    void anyOfCombinedWithAllOfHonoursBothPredicates() {
        List<Predicate<ITraverse>> required = [$eq('a')] as List<Predicate<ITraverse>>
        List<Predicate<ITraverse>> optional = [$eq('b')] as List<Predicate<ITraverse>>

        Predicate<ITraverse> combined = anyOf(required + optional).and(allOf(required))

        assertTrue(combined.test(tr('a=1&b=2')))
        assertFalse(combined.test(tr('a=1&b=2&c=2')))
        assertTrue(combined.test(tr('a=1')))
        assertFalse(combined.test(tr('b=1')))
    }

    // =====================================================================
    // production validation composition
    // =====================================================================

    /**
     * Mirrors the compound-key rule built in
     * {@code JsonEntityService.validateRqlByMatchFields}: each required combination is an
     * {@code $and} of field matchers, and combinations are joined with {@code or}.
     */
    @Test
    void compoundMatchFieldRulesAcceptEitherRequiredCombination() {
        List<String> safeOps = ['in', 'eq', 'startsWith', 'contains', 'like', 'lt', 'gt', 'le', 'ge']
        Predicate<ITraverse> monthAndLob = $and([op(safeOps, 'postingMonth'), op(safeOps, 'lob')])
        Predicate<ITraverse> monthAndPolicy = $and([op(safeOps, 'postingMonth'), op(safeOps, 'policyNumber')])
        Predicate<ITraverse> allowed = monthAndLob.or(monthAndPolicy)

        assertTrue(allowed.test(tr('postingMonth=202401&lob=REI')))
        assertTrue(allowed.test(tr('postingMonth=202401&policyNumber=P-1')))
        assertTrue(allowed.test(tr('postingMonth=202401&lob=REI&state=active')))
        assertFalse(allowed.test(tr('postingMonth=202401')))
        assertFalse(allowed.test(tr('lob=REI')))
    }

    /**
     * Mirrors the simple-field rule built in {@code JsonEntityService.validateRqlByMatchFields}:
     * every simple required field becomes one condition of an {@code anyAnd} matcher.
     */
    @Test
    void simpleMatchFieldRuleAcceptsAnyAllowedOperatorOnTheField() {
        List<String> safeOps = ['in', 'eq', 'startsWith', 'contains', 'like', 'lt', 'gt', 'le', 'ge']
        Predicate<ITraverse> allowed = anyAnd([op(safeOps, 'postingMonth')] as List<Predicate<ITraverse>>)

        assertTrue(allowed.test(tr('in(postingMonth,(202401,202402))&state=active')))
        assertTrue(allowed.test(tr('startsWith(postingMonth,2024)')))
        assertFalse(allowed.test(tr('eq(state,active)')))
    }

    /**
     * A deep mixed tree separates the flatten-based combinators (anyOf/allOf) from the tree-based
     * ones ($and/anyAnd): a leaf inside an or-branch is visible to allOf, but not to $and.
     */
    @Test
    void deepMixedTreeSeparatesFlattenBasedFromTreeBasedMatching() {
        ITraverse t = tr('(a=1|b=2)&and(or(eq(c,3),eq(d,4)),eq(e,5))')

        assertTrue($and($eq('e')).test(t))
        assertFalse($and($eq('c')).test(t))
        assertTrue(allOf($eq('c')).test(t))
        assertFalse(anyOf($eq('c')).test(t))
        assertTrue(anyAnd($eq('e')).test(t))
        assertFalse(anyAnd($eq('c')).test(t))
    }

}
