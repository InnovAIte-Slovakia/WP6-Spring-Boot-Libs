// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.persistence

import com.gratex.bl.database.SqlQuery
import com.gratex.bl.dsl.DslObject
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.bson.conversions.Bson
import org.junit.jupiter.api.Test

import java.util.function.Function

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link AnyQuery}: its default state, every construction path,
 * and the fluent builder methods that mutate the wrapped {@link SqlQuery}.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * Organized in member order.
 */
@CompileStatic
class AnyQueryTest {

    // =====================================================================
    // defaults
    // =====================================================================

    @Test
    void freshQueryHasZeroPagingNoLimitFlagAndAnEmptyName() {
        AnyQuery query = new AnyQuery()

        assertNull(query.sqlQuery)
        assertNull(query.stages)
        assertEquals(0, query.limit)
        assertEquals(0, query.skip)
        assertTrue(query.allowDiskUse)
        assertEquals('', query.name)
    }

    @Test
    void freshQueryIsEmpty() {
        assertTrue(new AnyQuery().isEmpty())
    }

    // =====================================================================
    // isEmpty
    // =====================================================================

    @Test
    void isEmptyIsFalseWhenOnlyTheSqlQueryIsSet() {
        assertFalse(new AnyQuery('select 1').isEmpty())
    }

    @Test
    void isEmptyIsFalseWhenOnlyAggregationStagesAreSet() {
        assertFalse(AnyQuery.aggregate([Filters.eq('a', 1)] as List<Bson>).isEmpty())
    }

    @Test
    void isEmptyIsFalseWhenOnlyTheNameIsSet() {
        assertFalse(new AnyQuery().name('named').isEmpty())
    }

    /**
     * QUIRK: isEmpty tests name.isEmpty() unconditionally, so a null name accepted by name(...)
     * makes it throw instead of returning a boolean.
     */
    @Test
    void isEmptyThrowsWhenTheNameIsNull() {
        AnyQuery query = new AnyQuery().name(null)

        assertThrows(NullPointerException) { query.isEmpty() }
    }

    // =====================================================================
    // construction
    // =====================================================================

    @Test
    void stringConstructorWrapsTheSqlWithAnEmptyAlias() {
        AnyQuery query = new AnyQuery('select 1')

        assertEquals('select 1', query.sqlQuery.sql)
        assertEquals('', query.sqlQuery.alias)
    }

    @Test
    void stringAndAliasConstructorKeepsTheAlias() {
        AnyQuery query = new AnyQuery('select 1', 'q')

        assertEquals('select 1', query.sqlQuery.sql)
        assertEquals('q', query.sqlQuery.alias)
    }

    @Test
    void sqlQueryConstructorKeepsTheGivenInstance() {
        SqlQuery sqlQuery = new SqlQuery('select 1')

        AnyQuery query = new AnyQuery(sqlQuery)

        assertSame(sqlQuery, query.sqlQuery)
    }

    @Test
    void staticSqlQueryStringBuildsTheSameAsTheStringConstructor() {
        AnyQuery query = AnyQuery.sqlQuery('select 2')

        assertEquals('select 2', query.sqlQuery.sql)
        assertEquals('', query.sqlQuery.alias)
    }

    @Test
    void staticSqlQueryInstanceKeepsTheGivenInstance() {
        SqlQuery sqlQuery = new SqlQuery('select 2')

        AnyQuery query = AnyQuery.sqlQuery(sqlQuery)

        assertSame(sqlQuery, query.sqlQuery)
    }

    @Test
    void bsonConstructorStoresANullSqlAndTheFilter() {
        Bson filter = Filters.eq('a', 1)

        AnyQuery query = new AnyQuery(filter)

        assertNull(query.sqlQuery.sql)
        assertSame(filter, query.getFilter())
    }

    @Test
    void staticQueryBuildsTheSameAsTheBsonConstructor() {
        Bson filter = Filters.eq('b', 2)

        AnyQuery query = AnyQuery.query(filter)

        assertNull(query.sqlQuery.sql)
        assertSame(filter, query.getFilter())
    }

    @Test
    void listConstructorKeepsTheGivenStages() {
        List<Bson> stages = [Filters.eq('a', 1)] as List<Bson>

        AnyQuery query = new AnyQuery(stages)

        assertSame(stages, query.stages)
        assertNull(query.sqlQuery)
    }

    @Test
    void staticAggregateKeepsTheGivenStages() {
        List<Bson> stages = [Filters.eq('a', 1)] as List<Bson>

        AnyQuery query = AnyQuery.aggregate(stages)

        assertSame(stages, query.stages)
    }

    // =====================================================================
    // model / projection / sort / limit / skip / name
    // =====================================================================

    @Test
    void modelStoresTheGivenModelAndReturnsItself() {
        AnyQuery query = new AnyQuery()
        DslObject model = new DslObject()

        AnyQuery returned = query.model(model)

        assertSame(query, returned)
        assertSame(model, query.model)
    }

    @Test
    void projectionAndSortStoreTheirValuesAndReturnItself() {
        AnyQuery query = new AnyQuery()
        Bson projection = Filters.eq('a', 1)
        Bson sort = Filters.eq('b', 2)

        assertSame(query, query.projection(projection))
        assertSame(query, query.sort(sort))
        assertSame(projection, query.projection)
        assertSame(sort, query.sort)
    }

    @Test
    void limitAndSkipStoreTheirValuesAndReturnItself() {
        AnyQuery query = new AnyQuery()

        assertSame(query, query.limit(10))
        assertSame(query, query.skip(5))
        assertEquals(10, query.limit)
        assertEquals(5, query.skip)
    }

    @Test
    void nameStoresTheValueAndReturnsItself() {
        AnyQuery query = new AnyQuery()

        assertSame(query, query.name('byStatus'))

        assertEquals('byStatus', query.name)
    }

    @Test
    void firstMatchFieldsStoreTheListAndReturnItself() {
        AnyQuery query = new AnyQuery()
        List<String> fields = ['a', 'b']

        assertSame(query, query.firstMatchFields(fields))

        assertSame(fields, query.firstMatchFields)
    }

    // =====================================================================
    // params
    // =====================================================================

    @Test
    void paramsDelegateToTheSqlQueryAndExpandCollections() {
        AnyQuery query = new AnyQuery('select 1')

        AnyQuery returned = query.params([a: 1, ids: [7, 8]])

        assertSame(query, returned)
        assertEquals([a: 1, ids_0: 7, ids_1: 8], query.sqlQuery.params)
    }

    @Test
    void paramsWithoutAnSqlQueryIsRejected() {
        AnyQuery query = AnyQuery.aggregate([Filters.eq('a', 1)] as List<Bson>)

        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            query.params([a: 1])
        }

        assertEquals('Params are allowed only for SQL query', ex.getMessage())
    }

    // =====================================================================
    // filter
    // =====================================================================

    @Test
    void getFilterOfAQueryWithoutAnSqlQueryIsNull() {
        assertNull(new AnyQuery().getFilter())
    }

    @Test
    void filterOnAQueryWithoutAnSqlQueryCreatesOneAndStoresTheFilter() {
        AnyQuery query = new AnyQuery()
        Bson filter = Filters.eq('a', 1)

        AnyQuery returned = query.filter(filter)

        assertSame(query, returned)
        assertNull(query.sqlQuery.sql)
        assertSame(filter, query.getFilter())
    }

    @Test
    void filterReplacesThePreviousFilter() {
        Bson first = Filters.eq('a', 1)
        Bson second = Filters.eq('b', 2)
        AnyQuery query = new AnyQuery(first)

        query.filter(second)

        assertSame(second, query.getFilter())
    }

    // =====================================================================
    // allowDiskUse
    // =====================================================================

    @Test
    void allowDiskUseTakesAnIntegerForItsBooleanField() {
        AnyQuery query = new AnyQuery()

        assertSame(query, query.allowDiskUse(0))
        assertFalse(query.allowDiskUse)

        assertSame(query, query.allowDiskUse(5))
        assertTrue(query.allowDiskUse)
    }

    // =====================================================================
    // alias / readMapper
    // =====================================================================

    @Test
    void aliasSetsTheSqlQueryAliasAndReturnsItself() {
        AnyQuery query = new AnyQuery('select 1')

        assertSame(query, query.alias('q'))

        assertEquals('q', query.sqlQuery.alias)
    }

    /**
     * QUIRK: alias dereferences the wrapped SqlQuery without a null guard, so an aggregate
     * query cannot be aliased and fails with a NullPointerException.
     */
    @Test
    void aliasWithoutAnSqlQueryThrowsNullPointer() {
        AnyQuery query = AnyQuery.aggregate([Filters.eq('a', 1)] as List<Bson>)

        assertThrows(NullPointerException) { query.alias('q') }
    }

    @Test
    void readMapperSetsTheSqlQueryMapperAndReturnsItself() {
        AnyQuery query = new AnyQuery('select 1')
        Function mapper = { Object value -> value } as Function

        assertSame(query, query.readMapper(mapper))

        assertSame(mapper, query.sqlQuery.readMapper)
    }

    /**
     * QUIRK: readMapper dereferences the wrapped SqlQuery without a null guard, so an aggregate
     * query cannot take a read mapper and fails with a NullPointerException.
     */
    @Test
    void readMapperWithoutAnSqlQueryThrowsNullPointer() {
        AnyQuery query = AnyQuery.aggregate([Filters.eq('a', 1)] as List<Bson>)
        Function mapper = { Object value -> value } as Function

        assertThrows(NullPointerException) { query.readMapper(mapper) }
    }

    // =====================================================================
    // with / withNoLock
    // =====================================================================

    @Test
    void withBuildsTheWithClause() {
        AnyQuery query = new AnyQuery('select 1')

        assertSame(query, query.with('UPDLOCK'))

        assertEquals('WITH (UPDLOCK)', query.sqlQuery.with)
    }

    @Test
    void withOnAQueryWithoutAnSqlQueryCreatesOneFirst() {
        AnyQuery query = new AnyQuery()

        query.with('UPDLOCK')

        assertNull(query.sqlQuery.sql)
        assertEquals('WITH (UPDLOCK)', query.sqlQuery.with)
    }

    @Test
    void withNoLockUsesTheReadUncommittedNolockHint() {
        AnyQuery query = new AnyQuery('select 1')

        assertSame(query, query.withNoLock())

        assertEquals('WITH (READUNCOMMITTED, NOLOCK)', query.sqlQuery.with)
    }
}
