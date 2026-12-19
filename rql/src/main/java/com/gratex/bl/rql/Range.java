// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.rql;

import com.gratex.rqlAntlr.RqlException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;

/**
 * Parsed HTTP {@code Range} request header describing an offset/window over a result set.
 *
 * <p>The expected syntax is {@code Range: <unit>=<offset>-<last>}; the parsed window is exposed as
 * a zero-based {@link #off(int) offset} and a {@link #lim(int) limit} (number of items). When the
 * header is missing or malformed the instance is either left unset or a {@link RqlException} with
 * error code {@code pagingError} is thrown.</p>
 */
@Getter
public class Range {

    /** Zero-based offset of the first requested item; {@code -1} when unset. */
    private int off;

    /** Number of requested items; {@code -1} means "to the end". */
    private int lim;

    /** Whether an explicit range was supplied or set programmatically. */
    private boolean set = false;

    /**
     * Parses the range from the {@code Range} header, falling back to the {@code Range} request
     * attribute when the header is absent.
     *
     * @param request current HTTP request
     * @throws RqlException if a range is present but malformed
     */
    public Range(HttpServletRequest request) {
        String r = resolveRange(request);
        if (r == null) {
            off = -1;
            lim = -1;
            return;
        }
        set = true;
        parse(r);
    }

    /**
     * Resolves the raw range value from the request header or, when the header is missing, from the
     * {@code Range} request attribute.
     *
     * @param request current HTTP request
     * @return raw range value, or {@code null} when the request carries none
     */
    private static String resolveRange(HttpServletRequest request) {
        String r = request.getHeader("Range");
        if (r == null) {
            Object tmp = request.getAttribute("Range");
            if (tmp instanceof String) {
                r = (String) tmp;
            }
        }
        return r;
    }

    /**
     * Parses a raw range value into {@link #off} and {@link #lim}.
     *
     * @param r raw value in the form {@code unit=offset-last}
     * @throws RqlException if the value does not follow the expected syntax
     */
    private void parse(String r) {
        String[] tmprr = r.split("=");
        if (tmprr.length != 2) {
            throw new RqlException("Invalid range").errorCode("pagingError");
        }
        String[] rr = tmprr[1].split("-");
        off = parseOffset(rr[0]);
        lim = rr.length == 2 ? parseLimit(rr[1]) : -1;
    }

    /**
     * Parses the offset component of a range.
     *
     * @param value decimal offset text
     * @return parsed offset
     * @throws RqlException if {@code value} is not an integer
     */
    private static int parseOffset(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exc) {
            throw new RqlException("Invalid range", exc).errorCode("pagingError");
        }
    }

    /**
     * Parses the inclusive last-index component and converts it into a limit relative to the
     * already parsed {@link #off}.
     *
     * @param value decimal last-index text
     * @return number of items in the requested window
     * @throws RqlException if {@code value} is not an integer or is smaller than the offset
     */
    private int parseLimit(String value) {
        try {
            int tmp = Integer.parseInt(value);
            if (tmp < off) {
                throw new RqlException("Invalid range").errorCode("pagingError");
            }
            return 1 + tmp - off;
        } catch (NumberFormatException exc) {
            throw new RqlException("Invalid range", exc).errorCode("pagingError");
        }
    }

    /**
     * Gets or overrides the offset.
     *
     * @param i new offset, or {@code -1} to leave the current value unchanged
     * @return the new offset when {@code i != -1}, otherwise the current offset
     */
    public int off(int i) {
        if (i != -1) {
            off = i;
            set = true;
            return i;
        }
        return off;
    }

    /**
     * Gets or overrides the limit.
     *
     * @param i new limit, or {@code -1} to leave the current value unchanged
     * @return the new limit when {@code i != -1}, otherwise the current limit
     */
    public int lim(int i) {
        if (i != -1) {
            lim = i;
            set = true;
            return i;
        }
        return lim;
    }
}
