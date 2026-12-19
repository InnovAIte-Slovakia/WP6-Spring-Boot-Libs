package com.gratex.bl.rql;

import com.gratex.rqlAntlr.RqlException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Behavior-pinning tests for {@link RqlRequest}.
 * <p>
 * QUIRK-marked tests record non-obvious but established behavior: the raw {@code traverse()}
 * lookup is not affected by {@link RqlRequest#remove}, and equal timestamps shadow each other
 * in {@link RqlRequest#unMap}.
 */
public class RqlRequestTest {

    @BeforeEach
    public void resetConfig() {
        resetPublishedConfig();
    }

    @AfterEach
    public void clearConfig() {
        resetPublishedConfig();
    }

    // =====================================================================
    // constructor and accessors
    // =====================================================================

    @Test
    public void constructorExposesRequestAndResponse() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        RqlRequest rql = new RqlRequest(request, response);

        assertSame(request, rql.request());
        assertSame(response, rql.response());
    }

    @Test
    public void constructorAllowsNullResponse() {
        RqlRequest rql = new RqlRequest(mock(HttpServletRequest.class), null);

        assertNull(rql.response());
    }

    // =====================================================================
    // getTraverse
    // =====================================================================

    @Test
    public void getTraverseIsNullForNullQueryString() {
        assertNull(new RqlRequest(request(null), null).getTraverse());
    }

    @Test
    public void getTraverseIsNullForEmptyQueryString() {
        assertNull(new RqlRequest(request(""), null).getTraverse());
    }

    @Test
    public void getTraverseIsNullForBlankQueryString() {
        assertNull(new RqlRequest(request("   "), null).getTraverse());
    }

    @Test
    public void getTraverseParsesQueryString() {
        RqlRequest rql = new RqlRequest(request("a=1"), null);

        assertEquals("eq(a,1)", rql.getTraverse().toString());
    }

    @Test
    public void getTraverseReturnsTheSameParsedInstanceOnRepeatedCalls() {
        RqlRequest rql = new RqlRequest(request("a=1"), null);

        assertSame(rql.getTraverse(), rql.getTraverse());
    }

    @Test
    public void clearMakesTraverseNull() {
        RqlRequest rql = new RqlRequest(request("a=1"), null);
        assertNotNull(rql.getTraverse());

        rql.clear();

        assertNull(rql.getTraverse());
        assertNull(rql.value("eq", "a"));
    }

    // =====================================================================
    // value
    // =====================================================================

    @Test
    public void valueReturnsValueForOperatorAndName() {
        RqlRequest rql = new RqlRequest(request("a=1&b=2"), null);

        assertEquals("1", rql.value("eq", "a"));
        assertEquals("2", rql.value("eq", "b"));
    }

    @Test
    public void valueReturnsNullForMissingProperty() {
        RqlRequest rql = new RqlRequest(request("a=1"), null);

        assertNull(rql.value("eq", "z"));
    }

    @Test
    public void valueReturnsNullWhenQueryStringIsMissing() {
        assertNull(new RqlRequest(request(null), null).value("eq", "a"));
    }

    // =====================================================================
    // remove
    // =====================================================================

    @Test
    public void removeFiltersTheValueOutOfGetTraverse() {
        RqlRequest rql = new RqlRequest(request("a=1&b=2&select(x)"), null);

        rql.remove("eq", "a");

        assertFalse(rql.getTraverse().toString().contains("eq(a,1)"));
        assertTrue(rql.getTraverse().toString().contains("eq(b,2)"));
    }

    /**
     * QUIRK: value() reads the unfiltered tree, so a removed value is still returned by value().
     */
    @Test
    public void valueStillSeesAValueRemovedByRemove() {
        RqlRequest rql = new RqlRequest(request("a=1&b=2"), null);

        rql.remove("eq", "a");

        assertEquals("1", rql.value("eq", "a"));
    }

    @Test
    public void removeValueReturnsTheValueAndFiltersTheTraverse() {
        RqlRequest rql = new RqlRequest(request("a=1&b=2&select(x)"), null);

        assertEquals("1", rql.removeValue("eq", "a"));
        assertFalse(rql.getTraverse().toString().contains("eq(a,1)"));
    }

    @Test
    public void removeValueReturnsNullForMissingValue() {
        RqlRequest rql = new RqlRequest(request("a=1"), null);

        assertNull(rql.removeValue("eq", "z"));
    }

    @Test
    public void removeWithoutTraverseIsANoOp() {
        RqlRequest rql = new RqlRequest(request(null), null);

        assertSame(rql, rql.remove("eq", "a"));
        assertNull(rql.getTraverse());
    }

    // =====================================================================
    // array
    // =====================================================================

    @Test
    public void arrayReturnsEveryElementForOperatorAndName() {
        RqlRequest rql = new RqlRequest(request("in(a,(1,2,3))"), null);

        assertEquals(Arrays.asList("1", "2", "3"), rql.array("in", "a"));
    }

    @Test
    public void arrayReturnsNullForMissingArrayProperty() {
        RqlRequest rql = new RqlRequest(request("in(a,(1,2,3))"), null);

        assertNull(rql.array("in", "b"));
    }

    @Test
    public void arrayReturnsNullWhenQueryStringIsMissing() {
        assertNull(new RqlRequest(request(null), null).array("in", "a"));
    }

    @Test
    public void removeArrayReturnsNullForMissingArray() {
        RqlRequest rql = new RqlRequest(request("a=1"), null);

        assertNull(rql.removeArray("in", "z"));
    }

    @Test
    public void removeArrayReturnsTheArrayAndFiltersTheTraverse() {
        RqlRequest rql = new RqlRequest(request("in(a,(1,2,3))&b=2"), null);

        assertEquals(Arrays.asList("1", "2", "3"), rql.removeArray("in", "a"));
        assertFalse(rql.getTraverse().toString().contains("in(a,(1, 2, 3))"));
    }

    /**
     * QUIRK: array() reads the unfiltered tree, so a removed array is still returned by array().
     */
    @Test
    public void arrayStillSeesAnArrayRemovedByRemoveArray() {
        RqlRequest rql = new RqlRequest(request("in(a,(1,2,3))"), null);

        rql.removeArray("in", "a");

        assertEquals(Arrays.asList("1", "2", "3"), rql.array("in", "a"));
    }

    // =====================================================================
    // xSelect
    // =====================================================================

    @Test
    public void xSelectReturnsNullWithoutSelectClause() {
        assertNull(new RqlRequest(request("a=1"), null).xSelect());
    }

    @Test
    public void xSelectExposesASingleSelectedPath() {
        RqlRequest rql = new RqlRequest(request("a=1&select(a/b)"), null);

        assertEquals(Arrays.asList("a", "b"), rql.xSelect().getXpath());
    }

    /**
     * QUIRK: an XSelect built from more than one path exposes an empty xpath list.
     */
    @Test
    public void xSelectExposesNothingForMultipleSelectedPaths() {
        RqlRequest rql = new RqlRequest(request("a=1&select(a,b)"), null);

        assertEquals(Collections.emptyList(), rql.xSelect().getXpath());
    }

    /**
     * QUIRK: appending required paths also turns the xpath list empty.
     */
    @Test
    public void xSelectWithRequiredPathsExposesNothing() {
        RqlRequest rql = new RqlRequest(request("select(a)"), null);

        assertEquals(Collections.emptyList(), rql.xSelect(Collections.singletonList("z")).getXpath());
    }

    @Test
    public void xSelectReturnsNullAfterClear() {
        RqlRequest rql = new RqlRequest(request("select(a)"), null);
        rql.clear();

        assertNull(rql.xSelect());
    }

    // =====================================================================
    // isSelected
    // =====================================================================

    @Test
    public void isSelectedIsTrueForSelectedName() {
        RqlRequest rql = new RqlRequest(request("a=1&select(x)"), null);

        assertTrue(rql.isSelected("x"));
    }

    @Test
    public void isSelectedIsFalseForUnselectedName() {
        RqlRequest rql = new RqlRequest(request("a=1&select(x)"), null);

        assertFalse(rql.isSelected("y"));
    }

    @Test
    public void isSelectedIsTrueWithoutSelectClause() {
        assertTrue(new RqlRequest(request("a=1"), null).isSelected("anything"));
    }

    @Test
    public void isSelectedIsTrueWithoutQueryString() {
        assertTrue(new RqlRequest(request(null), null).isSelected("anything"));
    }

    @Test
    public void isSelectedChecksOnlyTheFirstSelectClause() {
        RqlRequest rql = new RqlRequest(request("select(x)&select(y)"), null);

        assertTrue(rql.isSelected("x"));
        assertFalse(rql.isSelected("y"));
    }

    // =====================================================================
    // hasCount
    // =====================================================================

    @Test
    public void hasCountIsFalseForNullRequest() {
        assertFalse(new RqlRequest(null, null).hasCount());
    }

    @Test
    public void hasCountFallsBackToConfigurationWithoutHeader() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("X-Count")).thenReturn(null);

        assertFalse(new RqlRequest(request, null).hasCount());
    }

    @Test
    public void hasCountReadsTrueHeader() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("X-Count")).thenReturn("true");

        assertTrue(new RqlRequest(request, null).hasCount());
    }

    @Test
    public void hasCountReadsFalseHeader() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("X-Count")).thenReturn("false");

        assertFalse(new RqlRequest(request, null).hasCount());
    }

    // =====================================================================
    // apply
    // =====================================================================

    @Test
    public void applyWithoutRangeSetsNoHeader() {
        Map<String, String> headers = new LinkedHashMap<>();
        RqlRequest rql = new RqlRequest(request("a=1", null), recordingResponse(headers));

        rql.apply(Arrays.asList(1, 2, 3));

        assertTrue(headers.isEmpty());
    }

    @Test
    public void applyWithRangeSetsContentRange() {
        Map<String, String> headers = new LinkedHashMap<>();
        RqlRequest rql = new RqlRequest(request("a=1", "items=5-9"), recordingResponse(headers));

        rql.apply(Arrays.asList(1, 2, 3));

        assertEquals("items 5-7/*", headers.get("Content-Range"));
    }

    @Test
    public void applyWithExplicitCountUsesItAsTotal() {
        Map<String, String> headers = new LinkedHashMap<>();
        RqlRequest rql = new RqlRequest(request("a=1", "items=10-19"), recordingResponse(headers));

        rql.apply(Arrays.asList(1, 2), 42L);

        assertEquals("items 10-11/42", headers.get("Content-Range"));
    }

    @Test
    public void applyEmptyCollectionAtZeroOffsetReportsZeroTotal() {
        Map<String, String> headers = new LinkedHashMap<>();
        RqlRequest rql = new RqlRequest(request("a=1", "items=0-14"), recordingResponse(headers));

        rql.apply(Collections.emptyList());

        assertEquals("items 0-0/0", headers.get("Content-Range"));
    }

    @Test
    public void applyEmptyCollectionWithExplicitZeroCountReportsZeroTotal() {
        Map<String, String> headers = new LinkedHashMap<>();
        RqlRequest rql = new RqlRequest(request("a=1", "items=0-14"), recordingResponse(headers));

        rql.apply(Collections.emptyList(), 0L);

        assertEquals("items 0-0/0", headers.get("Content-Range"));
    }

    @Test
    public void applyOpenRangeUsesOffsetToEnd() {
        Map<String, String> headers = new LinkedHashMap<>();
        RqlRequest rql = new RqlRequest(request("a=1", "items=5"), recordingResponse(headers));

        rql.apply(Arrays.asList(1, 2, 3));

        assertEquals("items 5-7/*", headers.get("Content-Range"));
    }

    @Test
    public void applyNullCollectionDoesNothing() {
        Map<String, String> headers = new LinkedHashMap<>();
        RqlRequest rql = new RqlRequest(request("a=1", "items=5-9"), recordingResponse(headers));

        rql.apply(null);

        assertTrue(headers.isEmpty());
    }

    // =====================================================================
    // map and unMap
    // =====================================================================

    @Test
    public void unMapReturnsNullBeforeAnyMapping() {
        RqlRequest rql = new RqlRequest(request("a=1"), null);

        assertNull(rql.unMap(LocalDateTime.of(2020, 1, 1, 0, 0)));
    }

    @Test
    public void unMapReturnsMappedValueForSameInstance() {
        RqlRequest rql = new RqlRequest(request("a=1"), null);
        LocalDateTime timestamp = LocalDateTime.of(2020, 1, 1, 0, 0);

        rql.map(timestamp, "v1");

        assertEquals("v1", rql.unMap(timestamp));
    }

    /**
     * Regression: unMap compares timestamps by value, so an equal but distinct instance matches.
     */
    @Test
    public void unMapMatchesEqualButDistinctTimestamp() {
        RqlRequest rql = new RqlRequest(request("a=1"), null);
        LocalDateTime first = LocalDateTime.of(2020, 1, 1, 0, 0);
        LocalDateTime second = LocalDateTime.of(2020, 1, 1, 0, 0);
        rql.map(first, "v1");

        assertEquals(first, second);
        assertNotSame(first, second);
        assertEquals("v1", rql.unMap(second));
    }

    /**
     * QUIRK: unMap returns the first entry whose timestamp equals the key, so mapping two equal
     * timestamps causes the first value to shadow the second.
     */
    @Test
    public void unMapReturnsFirstValueForEqualTimestamps() {
        RqlRequest rql = new RqlRequest(request("a=1"), null);
        LocalDateTime first = LocalDateTime.of(2020, 1, 1, 0, 0);
        LocalDateTime second = LocalDateTime.of(2020, 1, 1, 0, 0);

        rql.map(first, "v1");
        rql.map(second, "v2");

        assertEquals("v1", rql.unMap(first));
        assertEquals("v1", rql.unMap(second));
    }

    @Test
    public void unMapMatchesNullTimestamp() {
        RqlRequest rql = new RqlRequest(request("a=1"), null);
        rql.map(null, "v1");

        assertEquals("v1", rql.unMap(null));
    }

    @Test
    public void unMapReturnsNullForUnknownTimestamp() {
        RqlRequest rql = new RqlRequest(request("a=1"), null);
        rql.map(LocalDateTime.of(2020, 1, 1, 0, 0), "v1");

        assertNull(rql.unMap(LocalDateTime.of(2021, 1, 1, 0, 0)));
    }

    @Test
    public void mapKeepsEveryEntry() {
        RqlRequest rql = new RqlRequest(request("a=1"), null);
        LocalDateTime first = LocalDateTime.of(2020, 1, 1, 0, 0);
        LocalDateTime second = LocalDateTime.of(2020, 1, 2, 0, 0);

        rql.map(first, "v1");
        rql.map(second, "v2");

        assertEquals("v1", rql.unMap(first));
        assertEquals("v2", rql.unMap(second));
    }

    // =====================================================================
    // RequestConfig integration
    // =====================================================================

    @Test
    public void queryIgnoreExactMatchYieldsNullTraverse() {
        new RequestConfig("token", "continue").init();

        assertNull(new RqlRequest(request("continue"), null).getTraverse());
    }

    @Test
    public void queryIgnoreIsStrippedWhenItEndsTheQueryString() {
        new RequestConfig("token", "continue").init();

        assertEquals("eq(a,1)", new RqlRequest(request("a=1&continue"), null).getTraverse().toString());
    }

    @Test
    public void queryIgnoreInTheMiddleIsNotStrippedAndFailsToParse() {
        new RequestConfig("token", "continue").init();

        assertThrows(RqlException.class,
                () -> new RqlRequest(request("a=1&continue&b=2"), null).getTraverse());
    }

    @Test
    public void ignorePropertyIsRemovedFromTheTree() {
        new RequestConfig("token", "continue").init();

        assertEquals("eq(a,1)", new RqlRequest(request("a=1&eq(token,abc)"), null).getTraverse().toString());
    }

    @Test
    public void ignoreExactComparisonYieldsNullTraverse() {
        new RequestConfig("token", "continue").init();

        assertNull(new RqlRequest(request("eq(token,abc)"), null).getTraverse());
    }

    @Test
    public void ignoreExactAssignmentComparisonYieldsNullTraverse() {
        new RequestConfig("token", "continue").init();

        assertNull(new RqlRequest(request("token=abc"), null).getTraverse());
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static void resetPublishedConfig() {
        try {
            Field field = RequestConfig.class.getDeclaredField("config");
            field.setAccessible(true);
            field.set(null, null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("cannot reset RequestConfig.config", e);
        }
    }

    private static HttpServletResponse recordingResponse(Map<String, String> headers) {
        HttpServletResponse response = mock(HttpServletResponse.class);
        doAnswer(invocation -> {
            headers.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(response).setHeader(anyString(), anyString());
        return response;
    }

    private static HttpServletRequest request(String queryString) {
        return request(queryString, null);
    }

    private static HttpServletRequest request(String queryString, String range) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getQueryString()).thenReturn(queryString);
        when(request.getHeader("Range")).thenReturn(range);
        return request;
    }
}
