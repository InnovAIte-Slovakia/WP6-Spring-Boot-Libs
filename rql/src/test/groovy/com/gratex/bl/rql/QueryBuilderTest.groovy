package com.gratex.bl.rql

import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.junit.jupiter.api.Test

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

import org.mockito.invocation.InvocationOnMock
import org.mockito.stubbing.Answer

import java.util.concurrent.atomic.AtomicReference
import java.util.function.Function
import java.util.function.Predicate

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.ArgumentMatchers.anyString
import static org.mockito.Mockito.doAnswer
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.when

/**
 * Behavior-pinning tests for {@link QueryBuilder}, in source member order.
 *
 * The builder delegates XPath evaluation to the parser module; these tests pin the wrapper
 * contract (filtering, counting, projection, range application) and the shapes the wrapper
 * forwards, not the XPath engine itself.
 */
@CompileStatic
class QueryBuilderTest {

    // =====================================================================
    // constructor
    // =====================================================================

    @Test
    void constructorRejectsNullRequest() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            new QueryBuilder(null)
        }

        assertEquals('traverse is null', ex.message)
    }

    @Test
    void constructorExposesTheRequest() {
        RqlRequest rql = request('a=1')

        assertSame(rql, new QueryBuilder(rql).req)
    }

    // =====================================================================
    // reqProj
    // =====================================================================

    @Test
    void reqProjStartsEmpty() {
        assertTrue(new QueryBuilder(request('a=1')).reqProj.isEmpty())
    }

    @Test
    void addReqProjAppendsAcrossCalls() {
        QueryBuilder builder = new QueryBuilder(request('a=1'))

        builder.addReqProj(['a', 'b'])
        builder.addReqProj(['c'])

        assertEquals(['a', 'b', 'c'], builder.reqProj)
    }

    // =====================================================================
    // count
    // =====================================================================

    @Test
    void countIsMinusOneWhenRequestDoesNotAskForCount() {
        QueryBuilder builder = new QueryBuilder(request('a=1'))

        assertEquals(-1L, builder.count())
    }

    @Test
    void countReturnsResultSizeAfterCallWhenHeaderAsksForCount() {
        HttpServletRequest http = httpRequest('a=1', null, 'true')
        QueryBuilder builder = new QueryBuilder(new RqlRequest(http, null))

        builder.call(returning([[a: 1], [a: 2]]))

        assertEquals(1L, builder.count())
    }

    @Test
    void countIsMinusOneWhenHeaderExplicitlyDisablesCount() {
        HttpServletRequest http = httpRequest('a=1', null, 'false')
        QueryBuilder builder = new QueryBuilder(new RqlRequest(http, null))

        builder.call(returning([[a: 1]]))

        assertEquals(-1L, builder.count())
    }

    // =====================================================================
    // call
    // =====================================================================

    @Test
    void callFiltersCollectionByRql() {
        QueryBuilder builder = new QueryBuilder(request('a=1'))

        Object result = builder.call(returning([[a: 1], [a: 2], [a: 3]]))

        assertEquals([[a: 1]], result)
    }

    @Test
    void callReturnsEmptyCollectionWhenNothingMatches() {
        QueryBuilder builder = new QueryBuilder(request('a=9'))

        assertEquals([], builder.call(returning([[a: 1], [a: 2]])))
    }

    @Test
    void callWithoutQueryStringReturnsWholeCollection() {
        QueryBuilder builder = new QueryBuilder(request(null))

        assertEquals([1, 2, 3], builder.call(returning([1, 2, 3])))
    }

    @Test
    void callReturnsNonCollectionUnchangedAndCountsZero() {
        HttpServletRequest http = httpRequest(null, null, 'true')
        QueryBuilder builder = new QueryBuilder(new RqlRequest(http, null))

        assertEquals('abc', builder.call(returning('abc')))
        assertEquals(0L, builder.count())
    }

    @Test
    void callReturnsNullForNullData() {
        QueryBuilder builder = new QueryBuilder(request('a=1'))

        assertNull(builder.call(returning(null)))
    }

    @Test
    void callAppliesPredicateToListBeforeRql() {
        QueryBuilder builder = new QueryBuilder(request('a=1'))
        builder.setPredicate excludingA(2)

        assertEquals([[a: 1]], builder.call(returning([[a: 1], [a: 2]])))
    }

    /**
     * QUIRK: the predicate is applied only when the supplied data is a List; a scalar is passed
     * through unchanged even when the predicate rejects it.
     */
    @Test
    void callIgnoresPredicateForScalarData() {
        QueryBuilder builder = new QueryBuilder(request(null))
        builder.setPredicate excludingA(2)

        assertEquals([a: 2], builder.call(returning([a: 2])))
    }

    @Test
    void callPassesTrueToFunctionWhenSelectClauseIsPresent() {
        QueryBuilder builder = new QueryBuilder(request('a=1&select(a)'))
        AtomicReference<Boolean> seen = new AtomicReference<Boolean>()

        builder.call(recording([[a: 1]], seen))

        assertEquals(Boolean.TRUE, seen.get())
    }

    @Test
    void callPassesFalseToFunctionWithoutSelectClause() {
        QueryBuilder builder = new QueryBuilder(request('a=1'))
        AtomicReference<Boolean> seen = new AtomicReference<Boolean>()

        builder.call(recording([[a: 1]], seen))

        assertEquals(Boolean.FALSE, seen.get())
    }

    @Test
    void callAppliesOffsetAndLimitFromRange() {
        HttpServletRequest http = httpRequest(null, 'items=1-1', null)
        QueryBuilder builder = new QueryBuilder(new RqlRequest(http, mock(HttpServletResponse)))

        assertEquals([2], builder.call(returning([1, 2, 3, 4])))
    }

    @Test
    void callAppliesLimitOperatorFromQuery() {
        QueryBuilder builder = new QueryBuilder(new RqlRequest(httpRequest('limit(2,1)', null, null), mock(HttpServletResponse)))

        assertEquals([2, 3], builder.call(returning([1, 2, 3, 4])))
    }

    /**
     * QUIRK: an open range (offset only) does not limit the result; the limit stays -1.
     */
    @Test
    void callDoesNotLimitForOpenRange() {
        HttpServletRequest http = httpRequest(null, 'items=2', null)
        QueryBuilder builder = new QueryBuilder(new RqlRequest(http, mock(HttpServletResponse)))

        assertEquals([1, 2, 3, 4], builder.call(returning([1, 2, 3, 4])))
    }

    @Test
    void callSlicesNonListCollection() {
        Map<String, String> headers = new LinkedHashMap<String, String>()
        HttpServletRequest http = httpRequest(null, 'items=1-1', null)
        QueryBuilder builder = new QueryBuilder(new RqlRequest(http, recordingResponse(headers)))

        Object result = builder.call(returning(new LinkedHashSet([1, 2, 3, 4])))

        assertEquals([2], result)
    }

    @Test
    void callReturnsEmptyWhenOffsetIsBeyondSize() {
        HttpServletRequest http = httpRequest(null, 'items=10-20', null)
        QueryBuilder builder = new QueryBuilder(new RqlRequest(http, mock(HttpServletResponse)))

        assertEquals([], builder.call(returning([1, 2, 3])))
    }

    @Test
    void callSetsContentRangeHeaderFromRangeAndCount() {
        Map<String, String> headers = new LinkedHashMap<String, String>()
        HttpServletRequest http = httpRequest(null, 'items=0-1', null)
        QueryBuilder builder = new QueryBuilder(new RqlRequest(http, recordingResponse(headers)))

        builder.call(returning([[a: 1], [a: 2]]))

        assertEquals('items 0-1/2', headers.get('Content-Range'))
    }

    /**
     * QUIRK: a set range makes RqlRequest.apply write the Content-Range header, so a null
     * response fails with a NullPointerException. Observed behavior; suspected defect reported in
     * the findings digest, not a contract to preserve without a deliberate decision.
     */
    @Test
    void callWithRangeAndNoResponseThrowsNullPointerException() {
        HttpServletRequest http = httpRequest(null, 'items=1-1', null)
        QueryBuilder builder = new QueryBuilder(new RqlRequest(http, null))

        assertThrows(NullPointerException) {
            builder.call(returning([1, 2, 3]))
        }
    }

    @Test
    void callWithoutRangeSetsNoHeader() {
        Map<String, String> headers = new LinkedHashMap<String, String>()
        QueryBuilder builder = new QueryBuilder(new RqlRequest(httpRequest('a=1', null, null), recordingResponse(headers)))

        builder.call(returning([[a: 1]]))

        assertTrue(headers.isEmpty())
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static RqlRequest request(String queryString) {
        new RqlRequest(httpRequest(queryString, null, null), null)
    }

    private static HttpServletRequest httpRequest(String queryString, String range, String count) {
        HttpServletRequest request = mock(HttpServletRequest)
        when(request.getQueryString()).thenReturn(queryString)
        when(request.getHeader('Range')).thenReturn(range)
        when(request.getHeader('X-Count')).thenReturn(count)
        request
    }

    private static HttpServletResponse recordingResponse(Map<String, String> headers) {
        HttpServletResponse response = mock(HttpServletResponse)
        doAnswer({ InvocationOnMock inv ->
            headers.put((String) inv.getArgument(0), (String) inv.getArgument(1))
            null
        } as Answer).when(response).setHeader(anyString(), anyString())
        response
    }

    private static Function<Boolean, Object> returning(Object result) {
        new Function<Boolean, Object>() {
            @Override
            Object apply(Boolean hasSelect) {
                result
            }
        }
    }

    private static Function<Boolean, Object> recording(Object result, AtomicReference<Boolean> seen) {
        new Function<Boolean, Object>() {
            @Override
            Object apply(Boolean hasSelect) {
                seen.set(hasSelect)
                result
            }
        }
    }

    private static Predicate excludingA(int rejected) {
        new Predicate() {
            @Override
            boolean test(Object o) {
                !(o instanceof Map) || ((Map) o).get('a') != rejected
            }
        }
    }
}
