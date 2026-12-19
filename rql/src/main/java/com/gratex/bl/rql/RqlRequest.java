// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.rql;

import com.gratex.bl.utils.Pair;
import com.gratex.rqlAntlr.conf.ConfUtils;
import com.gratex.rqlAntlr.model.IArgument;
import com.gratex.rqlAntlr.model.ICallOperator;
import com.gratex.rqlAntlr.model.IComparison;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.ITypedValue;
import com.gratex.rqlAntlr.model.Perdicate;
import com.gratex.rqlAntlr.xpath.XRql;
import com.gratex.rqlAntlr.xpath.XSelect;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Read-only facade over a servlet request that exposes the parsed RQL expression plus helpers for
 * inspecting, filtering and projecting it.
 *
 * <p>The RQL expression is parsed lazily from the request query string on first use. A filtered view
 * can be installed through {@link #remove(String, String)} without mutating the originally parsed
 * tree. The class also caches the HTTP {@link Range} and can maintain a temporary
 * {@link LocalDateTime} to {@code String} mapping used during response serialization.</p>
 */
@RequiredArgsConstructor
public class RqlRequest {

    /** Current HTTP request. */
    private final HttpServletRequest request;

    /** Current HTTP response, used to emit paging headers. */
    private final HttpServletResponse response;

    /** Lazily parsed RQL expression; {@code null} when absent or cleared. */
    private ITraverse traverse = null;

    /** Whether {@link #filteredTraverse} should be used instead of the original expression. */
    private boolean useFilteredTraverse = false;

    /** Expression with one predicate removed, installed by {@link #remove(String, String)}. */
    private ITraverse filteredTraverse = null;

    /** Cached parsed range. */
    private Range range = null;

    /** Whether {@link #traverse} has already been initialized. */
    private boolean traverseInit = false;

    /** Temporary date-to-string mapping maintained by {@link #map(LocalDateTime, String)}. */
    private List<Pair<LocalDateTime, String>> mapped = null;

    /**
     * Returns the underlying HTTP request.
     *
     * @return current request
     */
    public HttpServletRequest request() {
        return request;
    }

    /**
     * Returns the underlying HTTP response.
     *
     * @return current response
     */
    public HttpServletResponse response() {
        return response;
    }

    /**
     * Parses the RQL expression on first use, honoring the configured query-ignore suffix and the
     * configured ignore attribute.
     *
     * @return parsed expression, or {@code null} when the request carries no RQL
     */
    private ITraverse traverse() {
        if (traverseInit) {
            return traverse;
        }
        traverseInit = true;
        String qs = request.getQueryString();
        if (qs == null || qs.trim().isEmpty()) {
            return traverse;
        }
        String qi = RequestConfig.queryIgnore();
        if (qi != null && qi.equals(qs)) {
            return null;
        }
        qs = removeQueryIgnore(qs, qi);
        traverse = filterIgnored(new XRql(qs).parse());
        return traverse;
    }

    /**
     * Removes the configured query-ignore suffix from the end of a query string.
     *
     * @param qs query string
     * @param qi suffix to remove; may be {@code null}
     * @return query string without the trailing suffix
     */
    private static String removeQueryIgnore(String qs, String qi) {
        if (qi != null && qs.endsWith("&" + qi)) {
            return qs.substring(0, qs.length() - qi.length() - 1);
        }
        return qs;
    }

    /**
     * Applies the configured ignore attribute to a parsed traverse.
     *
     * <p>An expression that consists solely of the ignored comparison is dropped; otherwise the
     * ignored comparison is filtered out of the tree.</p>
     *
     * @param traverse parsed traverse
     * @return filtered traverse, or {@code null} when nothing remains
     */
    private static ITraverse filterIgnored(ITraverse traverse) {
        String i = RequestConfig.ignore();
        if (i == null) {
            return traverse;
        }
        if (traverse instanceof IComparison c && i.equals(c.getName())) {
            return null;
        }
        if (traverse == null) {
            return null;
        }
        return new Perdicate(false) {
            /**
             * Accepts the ignored {@code eq} comparison.
             *
             * @return {@code true} for the configured ignored attribute
             */
            @Override
            protected boolean doAccept() {
                return forType("eq") && forAttrName(i);
            }
        }.filterAll(traverse);
    }

    /**
     * Creates a predicate selecting {@code select} operators in a traverse.
     *
     * @return fresh select predicate
     */
    private static Perdicate selectPerdicate() {
        return new Perdicate() {
            /**
             * Accepts select operators.
             *
             * @return {@code true} for {@code select} operators
             */
            @Override
            protected boolean doAccept() {
                return forType("select");
            }
        };
    }

    /**
     * Returns the RQL expression, preferring the filtered view when one was installed.
     *
     * @return current expression, possibly filtered or {@code null}
     */
    public ITraverse getTraverse() {
        if (useFilteredTraverse) {
            return filteredTraverse;
        }
        return traverse();
    }

    /**
     * Returns the parsed HTTP range, creating it on first access.
     *
     * @return cached range
     */
    public Range getRange() {
        if (range == null) {
            range = new Range(request);
        }
        return range;
    }

    /**
     * Clears the parsed expression and marks parsing as completed, so that no reparse occurs.
     */
    public void clear() {
        traverseInit = true;
        traverse = null;
    }

    /**
     * Returns a request whose traverse has the matching operator/attribute comparison removed.
     *
     * <p>The removal is non-destructive: the filtered result is cached separately and used by
     * subsequent {@link #getTraverse()} calls.</p>
     *
     * @param op operator type to match, for example {@code eq}
     * @param prop attribute name to match
     * @return this request for fluent chaining
     */
    public RqlRequest remove(final String op, final String prop) {
        ITraverse t = getTraverse();
        if (t != null) {
            useFilteredTraverse = true;
            filteredTraverse = new Perdicate(false) {
                /**
                 * Accepts comparisons matching the removed operator and attribute.
                 *
                 * @return {@code true} for the comparison to remove
                 */
                @Override
                protected boolean doAccept() {
                    return forType(op) && forAttrName(prop);
                }
            }.filterAll(t);
        }
        return this;
    }

    /**
     * Reads the value of the first comparison matching the operator and attribute.
     *
     * @param op operator type to match
     * @param prop attribute name to match
     * @return value as text, or {@code null} when no matching comparison exists
     */
    public String value(String op, String prop) {
        ITraverse t = traverse();
        if (t == null) {
            return null;
        }
        return Perdicate.valueOf(t, op, prop);
    }

    /**
     * Reads and removes the value of the first matching comparison.
     *
     * @param op operator type to match
     * @param prop attribute name to match
     * @return the removed value, or {@code null} when no matching comparison exists
     */
    public String removeValue(String op, String prop) {
        String tmp = value(op, prop);
        if (tmp != null) {
            remove(op, prop);
        }
        return tmp;
    }

    /**
     * Reads all values of the comparisons matching the operator and attribute.
     *
     * @param op operator type to match
     * @param prop attribute name to match
     * @return list of values, or {@code null} when the request carries no expression
     */
    public List<String> array(String op, String prop) {
        ITraverse t = traverse();
        if (t == null) {
            return null;
        }
        return Perdicate.arrayValue(t, op, prop);
    }

    /**
     * Reads and removes all values of the comparisons matching the operator and attribute.
     *
     * @param op operator type to match
     * @param prop attribute name to match
     * @return the removed values, or {@code null} when the request carries no expression
     */
    public List<String> removeArray(String op, String prop) {
        List<String> tmp = array(op, prop);
        if (tmp != null) {
            remove(op, prop);
        }
        return tmp;
    }

    /**
     * Builds the select projection from the input RQL select clause.
     *
     * <p>Useful to filter out calculated properties that are not included in the original RQL.</p>
     *
     * @return select projection, or {@code null} when the request selects nothing
     */
    public XSelect xSelect() {
        return xSelect(null);
    }

    /**
     * Builds the select projection from the input RQL select clause, augmented with required
     * property names.
     *
     * @param req additional property names to include; may be {@code null}
     * @return select projection, or {@code null} when neither the RQL nor {@code req} selects
     *         anything
     */
    public XSelect xSelect(List<String> req) {
        List<String> sel = new ArrayList<>();

        ITraverse t = getTraverse();
        if (t != null) {
            collectSelected(t, sel);
        }

        if (sel.isEmpty()) {
            return null;
        }
        if (req != null) {
            sel.addAll(req);
        }

        return new XSelect(sel).nodeMode();
    }

    /**
     * Collects the property names referenced by select operators in a traverse.
     *
     * @param t traverse to inspect
     * @param sel target list receiving the names
     */
    private static void collectSelected(ITraverse t, List<String> sel) {
        List<ITraverse> l = t.lookup(selectPerdicate());
        if (l == null) {
            return;
        }
        for (ITraverse res : l) {
            if (res instanceof ICallOperator c) {
                addSelectedArgs(c, sel);
            }
        }
    }

    /**
     * Appends the typed-value arguments of a select call to a target list.
     *
     * @param c select call operator
     * @param sel target list receiving the names
     */
    private static void addSelectedArgs(ICallOperator c, List<String> sel) {
        List<IArgument> arg = c.getArguments();
        if (arg == null) {
            return;
        }
        for (IArgument a : arg) {
            if (a instanceof ITypedValue v) {
                sel.add(v.getValue(null));
            }
        }
    }

    /**
     * Tells whether the given property is included in the RQL select clause.
     *
     * <p>Select lookup results are scanned in order; the first {@link ICallOperator} found
     * determines the result.</p>
     *
     * @param nm property name to look for
     * @return {@code true} when there is no select call to inspect, or when the first select call
     *         contains {@code nm}; {@code false} when that call does not contain it
     */
    public boolean isSelected(String nm) {
        ITraverse t = getTraverse();
        if (t == null) {
            return true;
        }
        List<ITraverse> l = t.lookup(selectPerdicate());
        if (l == null) {
            return true;
        }
        for (ITraverse res : l) {
            if (res instanceof ICallOperator c) {
                return containsValue(c, nm);
            }
        }
        return true;
    }

    /**
     * Tells whether a call operator has a typed-value argument equal to {@code nm}.
     *
     * @param c call operator to inspect
     * @param nm value to look for
     * @return {@code true} when a matching typed value exists
     */
    private static boolean containsValue(ICallOperator c, String nm) {
        List<IArgument> arg = c.getArguments();
        if (arg == null) {
            return false;
        }
        for (IArgument a : arg) {
            if (a instanceof ITypedValue v && nm.equals(v.getValue(null))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tells whether the request asks for a total count.
     *
     * @return {@code true} when the count flag is set in the request configuration
     */
    public boolean hasCount() {
        if (request == null) {
            return false;
        }
        return ConfUtils.count(request);
    }

    /**
     * Emits the {@code Content-Range} header for a result without a known total count.
     *
     * @param col result collection; ignored when {@code null}
     */
    public void apply(Collection<?> col) {
        apply(col, -1);
    }

    /**
     * Emits the {@code Content-Range} header for a result, optionally with a known total count.
     *
     * @param col result collection; ignored when {@code null}
     * @param count total number of matching items, or {@code -1} when unknown
     */
    public void apply(Collection<?> col, long count) {

        if (col == null) {
            return;
        }

        Range r = getRange();
        if (r.isSet()) {
            int size = col.size();

            int off = r.off(-1);
            if (off < 0) {
                off = 0;
            }

            String c = (size == 0 && off == 0 ? "0" : "*");
            if (count != -1) {
                c = Long.toString(count);
            }

            response.setHeader("Content-Range", "items " + off + "-" + Math.max(off, off + size - 1) + "/" + c);
        }
    }

    /**
     * Registers a temporary mapping from a date-time value to its serialized form.
     *
     * @param t source date-time
     * @param v serialized value
     */
    public void map(LocalDateTime t, String v) {
        if (mapped == null) {
            mapped = new ArrayList<>();
        }
        mapped.add(new Pair<>(t, v));
    }

    /**
     * Looks up the serialized form previously registered for a date-time value.
     *
     * @param t date-time to look up
     * @return mapped string, or {@code null} when no mapping exists
     */
    public String unMap(LocalDateTime t) {
        if (mapped == null) {
            return null;
        }
        for (Pair<LocalDateTime, String> p : mapped) {
            if (Objects.equals(p.left(), t)) {
                return p.right();
            }
        }
        return null;
    }
}
