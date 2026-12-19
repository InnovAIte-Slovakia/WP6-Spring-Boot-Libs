// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.application.ApplicationEnvironmentTestSupport
import com.gratex.bl.utils.Pair
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.bson.Document
import org.bson.conversions.Bson
import org.bson.types.ObjectId
import org.junit.jupiter.api.Test

import java.util.regex.Pattern

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotSame
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows

/**
 * Behavior-pinning tests for {@link QueryUtils}.
 *
 * QUIRK-marked tests record non-obvious but established behavior, verified at runtime - they are
 * not bug claims and change only with a deliberate production change.
 *
 * Organized in member order.
 */
@CompileStatic
class QueryUtilsTest {

    private static final ObjectId OID = new ObjectId('507f1f77bcf86cd799439011')
    private static final String OID_HEX = '507f1f77-bcf8-6cd7-ffff-ffff99439011'

    // =====================================================================
    // extendQueryAnd
    // =====================================================================

    @Test
    void extendQueryAndWithNullSplitReturnsTheResultInstance() {
        Bson result = Filters.eq('a', 1)

        Object extended = QueryUtils.extendQueryAnd(result, null)

        assertSame(result, extended)
    }

    @Test
    void extendQueryAndWithNullResultReturnsTheSplitInstance() {
        Bson split = Filters.eq('b', 2)

        Object extended = QueryUtils.extendQueryAnd(null, split)

        assertSame(split, extended)
    }

    @Test
    void extendQueryAndWithBothNullReturnsNull() {
        assertNull(QueryUtils.extendQueryAnd(null, null))
    }

    @Test
    void extendQueryAndWithBothPresentBuildsAnAndFilter() {
        Bson first = Filters.eq('a', 1)
        Bson second = Filters.eq('b', 2)

        Object extended = QueryUtils.extendQueryAnd(first, second)

        assertEquals(Filters.and(first, second), extended)
        assertNotSame(first, extended)
        assertNotSame(second, extended)
    }

    /** QUIRK: the parameters are typed `def`, but the non-null path casts to Bson, so a plain Map
     * is rejected with a ClassCastException instead of being converted. */
    @Test
    void extendQueryAndRejectsNonBsonValues() {
        Bson split = Filters.eq('a', 1)

        assertThrows(ClassCastException) { QueryUtils.extendQueryAnd([a: 1], split) }
    }

    // =====================================================================
    // splitQueryByFields
    // =====================================================================

    @Test
    void splitQueryByFieldsKeepsAMatchingSingleFieldMapOnTheLeft() {
        Document query = new Document('a', 1)

        Pair result = QueryUtils.splitQueryByFields(query, ['a'])

        assertSame(query, result.left())
        assertNull(result.right())
    }

    @Test
    void splitQueryByFieldsKeepsANonMatchingSingleFieldMapOnTheRight() {
        Document query = new Document('b', 2)

        Pair result = QueryUtils.splitQueryByFields(query, ['a'])

        assertNull(result.left())
        assertSame(query, result.right())
    }

    /** QUIRK: a map with several keys is taken WHOLE on every side that sees at least one match
     * or miss - both sides can resolve to the very same map instance instead of partial slices. */
    @Test
    void splitQueryByFieldsOnAMultiKeyMapReturnsTheWholeMapOnBothSides() {
        Document query = new Document('a', 1).append('b', 2)

        Pair result = QueryUtils.splitQueryByFields(query, ['a'])

        assertSame(query, result.left())
        assertSame(query, result.right())
    }

    @Test
    void splitQueryByFieldsWithNoWantedFieldsKeepsTheWholeMapOnTheRight() {
        Document query = new Document('a', 1)

        Object resultWithEmptyFields = QueryUtils.splitQueryByFields(query, [] as List<String>).left()

        assertNull(resultWithEmptyFields)
        assertSame(query, QueryUtils.splitQueryByFields(query, [] as List<String>).right())
    }

    @Test
    void splitQueryByFieldsRecursesIntoTheAndOperator() {
        Document first = new Document('a', 1)
        Document second = new Document('b', 2)
        Document third = new Document('c', 3)
        Document query = new Document('$and', [first, second, third])

        Pair result = QueryUtils.splitQueryByFields(query, ['a', 'c'])

        assertEquals(Filters.and([first, third] as Iterable<Bson>), result.left())
        assertSame(second, result.right())
    }

    @Test
    void splitQueryByFieldsRecursesIntoAnAndDocumentValue() {
        Document inner = new Document('a', 1)
        Document query = new Document('$and', inner)

        Pair result = QueryUtils.splitQueryByFields(query, ['a'])

        assertSame(inner, result.left())
        assertNull(result.right())
    }

    @Test
    void splitQueryByFieldsListReturnsSingleItemSidesUnwrapped() {
        Document first = new Document('a', 1)
        Document second = new Document('b', 2)

        Pair result = QueryUtils.splitQueryByFields([first, second], ['a'])

        assertSame(first, result.left())
        assertSame(second, result.right())
    }

    @Test
    void splitQueryByFieldsListWrapsSeveralItemsPerSideInAnAndFilter() {
        Document first = new Document('a', 1)
        Document second = new Document('b', 2)
        Document third = new Document('c', 3)

        Pair result = QueryUtils.splitQueryByFields([first, second, third], ['a', 'c'])

        assertEquals(Filters.and([first, third] as Iterable<Bson>), result.left())
        assertSame(second, result.right())

        Pair allRight = QueryUtils.splitQueryByFields([first, second], ['missing'])

        assertNull(allRight.left())
        assertEquals(Filters.and([first, second] as Iterable<Bson>), allRight.right())
    }

    @Test
    void splitQueryByFieldsListWithoutFieldMatchesReturnsNullPair() {
        Document first = new Document('a', 1)
        Document second = new Document('b', 2)

        Pair single = QueryUtils.splitQueryByFields([first], ['missing'])

        assertNull(single.left())
        assertSame(first, single.right())                      // single item still unwrapped
    }

    @Test
    void splitQueryByFieldsOnEmptyListReturnsNullPair() {
        Pair result = QueryUtils.splitQueryByFields([], ['a'])

        assertNull(result.left())
        assertNull(result.right())
    }

    @Test
    void splitQueryByFieldsOnEmptyMapReturnsNullPair() {
        Pair result = QueryUtils.splitQueryByFields(new Document(), ['a'])

        assertNull(result.left())
        assertNull(result.right())
    }

    @Test
    void splitQueryByFieldsListSkipsItemsThatSplitToNothing() {
        Pair result = QueryUtils.splitQueryByFields(['not-a-query'], ['a'])

        assertNull(result.left())
        assertNull(result.right())
    }

    /** QUIRK: only Map and List inputs are traversed; any other shape (for example a String) is
     * silently dropped and comes back as (null, null). Production avoids this by converting the
     * query to a Document/BsonDocument first. Filters are not used here because in this runtime
     * Filters.eq returns a Map-like BasicDBObject. */
    @Test
    void splitQueryByFieldsOnANonMapNonListReturnsNullPair() {
        Pair result = QueryUtils.splitQueryByFields('not-a-query', ['a'])

        assertNull(result.left())
        assertNull(result.right())
    }

    @Test
    void splitQueryByFieldsOnNullReturnsNullPair() {
        Pair result = QueryUtils.splitQueryByFields(null, ['a'])

        assertNull(result.left())
        assertNull(result.right())
    }

    // =====================================================================
    // log
    // =====================================================================

    @Test
    void logReplacesNewlinesWithSpaces() {
        assertEquals('a b', QueryUtils.log('a\nb'))
    }

    /** QUIRK: the cut happens at exactly 5000 characters and the 20-character marker is appended
     * afterwards, so the result is 5020 characters - longer than the input limit. */
    @Test
    void logTruncatesAboveFiveThousandCharacters() {
        String input = 'x' * 5001

        String logged = QueryUtils.log(input)

        assertEquals(5020, logged.length())
        assertEquals('x' * 5000 + ' ... skipped content', logged)
    }

    @Test
    void logLeavesExactlyFiveThousandCharactersUntouched() {
        String input = 'x' * 5000

        assertEquals(input, QueryUtils.log(input))
    }

    /** QUIRK: debug mode returns the raw string, bypassing BOTH truncation and newline cleanup. */
    @Test
    void logInDebugModeReturnsTheRawString() {
        boolean previous = ApplicationEnvironmentStatic.modeDebug
        ApplicationEnvironmentTestSupport.setModeDebug(true)
        try {
            String longInput = 'x' * 6000

            assertEquals(longInput, QueryUtils.log(longInput))
            assertEquals('a\nb', QueryUtils.log('a\nb'))
        } finally {
            ApplicationEnvironmentTestSupport.setModeDebug(previous)
        }
    }

    @Test
    void logOnNullThrowsNullPointer() {
        assertThrows(NullPointerException) { QueryUtils.log(null) }
    }

    // =====================================================================
    // toRql: top-level dispatch and value formatting
    // =====================================================================

    @Test
    void toRqlOfNullIsAnEmptyString() {
        assertEquals('', QueryUtils.toRql(null))
    }

    @Test
    void toRqlOfAScalarFormatsItWithoutQuotes() {
        assertEquals('42', QueryUtils.toRql(42))
        assertEquals('true', QueryUtils.toRql(true))
    }

    /** QUIRK: formatValue never quotes strings despite the "strings quoted" comment - a bare
     * string becomes its raw text, so the RQL output is not round-trippable for whitespace. */
    @Test
    void toRqlOfAStringReturnsItUnquoted() {
        assertEquals('vlad', QueryUtils.toRql('vlad'))
        assertEquals('two words', QueryUtils.toRql('two words'))
    }

    /** QUIRK: this repo's org.bson.types.ObjectId (driver-base) is a UUID wrapper, so
     * toHexString() returns a dashed lowercase UUID string rather than a 24-character hex id. */
    @Test
    void toRqlOfAnObjectIdReturnsItsUuidBackedHexString() {
        assertEquals(OID_HEX, QueryUtils.toRql(OID))
    }

    @Test
    void toRqlOfAMapFormatsScalarsAsEquality() {
        assertEquals('eq(a,x)', QueryUtils.toRql([a: 'x']))
        assertEquals('eq(n,7)', QueryUtils.toRql([n: 7]))
        assertEquals('eq(b,false)', QueryUtils.toRql([b: false]))
        assertEquals('eq(a,null)', QueryUtils.toRql([a: null]))
        assertEquals('eq(a,' + OID_HEX + ')', QueryUtils.toRql([a: OID]))
    }

    @Test
    void toRqlOfAnEmptyMapIsAnEmptyString() {
        assertEquals('', QueryUtils.toRql([:]))
    }

    @Test
    void toRqlOfADocumentFollowsTheDocumentOrder() {
        Document criteria = new Document('b', 2).append('a', 1)

        assertEquals('eq(b,2),eq(a,1)', QueryUtils.toRql(criteria))
    }

    @Test
    void toRqlOfAListValueFallsBackToEqualityFormatting() {
        assertEquals('eq(a,[1, 2])', QueryUtils.toRql([a: [1, 2]]))
    }

    // =====================================================================
    // toRql: relational and collection operators
    // =====================================================================

    @Test
    void toRqlMapsEveryRelationalOperator() {
        Map<String, Object> criteria = [
                a: ['$eq': 1, '$ne': 2, '$gt': 3, '$gte': 4, '$lt': 5, '$lte': 6],
        ] as Map<String, Object>

        assertEquals('a=1,a!=2,a>3,a>=4,a<5,a<=6', QueryUtils.toRql(criteria))
    }

    /** QUIRK: in/nin are concatenated directly onto the field name ("status" + "in"), producing
     * "statusin(...)" with no separator; only the value list gets parentheses. */
    @Test
    void toRqlConcatenatesInAndNinWithoutASeparator() {
        assertEquals('statusin(x,y)', QueryUtils.toRql([status: ['$in': ['x', 'y']]]))
        assertEquals('aout(1,2)', QueryUtils.toRql([a: ['$nin': [1, 2]]]))
    }

    @Test
    void toRqlDropsAnInOperatorWhoseValueIsNotAList() {
        assertEquals('', QueryUtils.toRql([a: ['$in': 5]]))
    }

    @Test
    void toRqlMapsExistsToItsBooleanText() {
        assertEquals('exists(a,true)', QueryUtils.toRql([a: ['$exists': true]]))
        assertEquals('exists(a,false)', QueryUtils.toRql([a: ['$exists': false]]))
    }

    // =====================================================================
    // toRql: regex handling
    // =====================================================================

    @Test
    void toRqlConvertsRegexAnchorsAndWildcardsToLike() {
        assertEquals('like(a,ab*c.d)', QueryUtils.toRql([a: ['$regex': '^ab.*c\\.d$']]))
        assertEquals('like(a,.x.)', QueryUtils.toRql([a: ['$regex': '^.x.$']]))
    }

    /** Only ONE leading ^ and ONE trailing $ are stripped; inner/anchor-like characters stay. */
    @Test
    void toRqlStripsOnlyTheOutermostAnchors() {
        assertEquals('like(a,ab$x)', QueryUtils.toRql([a: ['$regex': '^ab$x$']]))
        assertEquals('like(a,ab$)', QueryUtils.toRql([a: ['$regex': '^ab$$']]))
    }

    @Test
    void toRqlMapsAPatternValueToLike() {
        assertEquals('like(a,ab*)', QueryUtils.toRql([a: Pattern.compile('^ab.*$')]))
    }

    @Test
    void toRqlOnNullOrEmptyRegexValueLeavesAnEmptyPattern() {
        assertEquals('like(a,)', QueryUtils.toRql([a: ['$regex': null]]))
        assertEquals('like(a,)', QueryUtils.toRql([a: ['$regex': '']]))
    }

    // =====================================================================
    // toRql: logical operators
    // =====================================================================

    @Test
    void toRqlMapsAndAndOrLists() {
        assertEquals('and(eq(a,1),b>2)', QueryUtils.toRql(['$and': [[a: 1], [b: ['$gt': 2]]]]))
        assertEquals('or(eq(a,1),eq(b,2))', QueryUtils.toRql(['$or': [[a: 1], [b: 2]]]))
    }

    @Test
    void toRqlKeepsEmptyAndOrParentheses() {
        assertEquals('and()', QueryUtils.toRql(['$and': []]))
        assertEquals('or()', QueryUtils.toRql(['$or': []]))
        assertEquals('and(),or()', QueryUtils.toRql(['$and': [], '$or': []]))
    }

    @Test
    void toRqlFiltersEmptySubqueriesOutOfAndAndOr() {
        assertEquals('and(eq(a,1))', QueryUtils.toRql(['$and': [[a: 1], null, [b: ['$foo': 1]]]]))
        assertEquals('or(eq(a,1),5)', QueryUtils.toRql(['$or': [[a: 1], 5, null]]))
    }

    @Test
    void toRqlMapsNotOnAMapToConditionNegation() {
        assertEquals('not(eq(a,1))', QueryUtils.toRql(['$not': [a: 1]]))
        assertEquals('not(a>1)', QueryUtils.toRql(['$not': [a: ['$gt': 1]]]))
        assertEquals('not(eq(a,1))', QueryUtils.toRql(['$not': new Document('a', 1)]))
    }

    /** QUIRK: $not only negates map/document values; any other value falls through to the plain
     * equality branch and the operator name is treated as a field name. */
    @Test
    void toRqlMapsNotOnAScalarToEquality() {
        assertEquals('eq($not,5)', QueryUtils.toRql(['$not': 5]))
    }

    /** QUIRK: a non-list $and value falls through to equality, but a non-list (map) $or value is
     * treated as a nested operator map and silently yields nothing. */
    @Test
    void toRqlOnNonListLogicalValuesIsAsymmetric() {
        assertEquals('eq($and,5)', QueryUtils.toRql(['$and': 5]))
        assertEquals('', QueryUtils.toRql(['$or': [a: 1]]))
    }

    // =====================================================================
    // toRql: nested operator maps
    // =====================================================================

    @Test
    void toRqlIgnoresUnknownOperatorsAndKeepsKnownOnes() {
        assertEquals('a>1,a<5', QueryUtils.toRql([a: ['$gt': 1, '$foo': 2, '$lt': 5]]))
    }

    /** QUIRK: a nested map without any recognized operator produces no output at all - the field
     * is dropped rather than rendered as an equality. */
    @Test
    void toRqlDropsNestedMapsWithoutRecognizedOperators() {
        assertEquals('', QueryUtils.toRql([a: [b: 1]]))
    }

    @Test
    void toRqlFormatsNestedDocumentsAsOperators() {
        Document criteria = new Document('a', new Document('$gte', 5))

        assertEquals('a>=5', QueryUtils.toRql(criteria))
        assertEquals('ain(1,2)', QueryUtils.toRql(new Document('a', new Document('$in', [1, 2]))))
    }
}
