package com.gratex.bl.rql;

import com.gratex.rqlAntlr.RqlException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Behavior-pinning tests for {@link Range}, in source member order.
 */
public class RangeTest {

    // =====================================================================
    // constructor
    // =====================================================================

    @Test
    public void withoutHeaderOrAttributeRangeIsUnset() {
        Range range = new Range(request(null, null));

        assertFalse(range.isSet());
        assertEquals(-1, range.getOff());
        assertEquals(-1, range.getLim());
    }

    @Test
    public void headerIsParsedIntoOffsetAndLimit() {
        Range range = new Range(request("items=0-14", null));

        assertTrue(range.isSet());
        assertEquals(0, range.getOff());
        assertEquals(15, range.getLim());
    }

    @Test
    public void attributeIsUsedWhenHeaderIsAbsent() {
        Range range = new Range(request(null, "items=5-9"));

        assertTrue(range.isSet());
        assertEquals(5, range.getOff());
        assertEquals(5, range.getLim());
    }

    @Test
    public void headerWinsOverAttribute() {
        Range range = new Range(request("items=1-2", "items=7-8"));

        assertEquals(1, range.getOff());
        assertEquals(2, range.getLim());
    }

    @Test
    public void nonStringAttributeIsIgnored() {
        Range range = new Range(request(null, Integer.valueOf(5)));

        assertFalse(range.isSet());
        assertEquals(-1, range.getOff());
    }

    @Test
    public void singleOffsetMeansNoUpperLimit() {
        Range range = new Range(request("items=5", null));

        assertEquals(5, range.getOff());
        assertEquals(-1, range.getLim());
    }

    @Test
    public void trailingDashMeansNoUpperLimit() {
        Range range = new Range(request("items=5-", null));

        assertEquals(5, range.getOff());
        assertEquals(-1, range.getLim());
    }

    @Test
    public void singleItemRangeHasLimitOne() {
        Range range = new Range(request("items=3-3", null));

        assertEquals(3, range.getOff());
        assertEquals(1, range.getLim());
    }

    @Test
    public void endBeforeStartThrows() {
        assertPagingError("items=9-5");
    }

    @Test
    public void missingEqualsThrows() {
        assertPagingError("bad");
    }

    @Test
    public void tooManyEqualsThrows() {
        assertPagingError("a=b=c");
    }

    @Test
    public void nonNumericOffsetThrows() {
        assertPagingError("items=x-5");
    }

    @Test
    public void nonNumericLimitThrows() {
        assertPagingError("items=1-abc");
    }

    @Test
    public void emptyOffsetThrows() {
        assertPagingError("items=-1--1");
    }

    // =====================================================================
    // off and lim mutators
    // =====================================================================

    @Test
    public void offWithValueSetsOffsetAndMarksRangeAsSet() {
        Range range = new Range(request(null, null));

        assertEquals(4, range.off(4));
        assertEquals(4, range.off(-1));
        assertTrue(range.isSet());
    }

    @Test
    public void offWithMinusOneReturnsStoredOffsetWithoutChangingIt() {
        Range range = new Range(request("items=2-3", null));

        assertEquals(2, range.off(-1));
        assertEquals(2, range.getOff());
    }

    @Test
    public void limWithValueSetsLimitAndMarksRangeAsSet() {
        Range range = new Range(request(null, null));

        assertEquals(7, range.lim(7));
        assertEquals(7, range.lim(-1));
        assertTrue(range.isSet());
    }

    @Test
    public void limWithMinusOneReturnsStoredLimitWithoutChangingIt() {
        Range range = new Range(request("items=2-3", null));

        assertEquals(2, range.lim(-1));
        assertEquals(2, range.getLim());
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static void assertPagingError(String header) {
        RqlException ex = assertThrows(RqlException.class, () -> new Range(request(header, null)));
        assertEquals("pagingError", ex.getErrorCode());
        assertEquals(400, ex.getStatusCode().value());
    }

    private static HttpServletRequest request(Object header, Object attribute) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Range")).thenReturn((String) header);
        when(request.getAttribute("Range")).thenReturn(attribute);
        return request;
    }
}
