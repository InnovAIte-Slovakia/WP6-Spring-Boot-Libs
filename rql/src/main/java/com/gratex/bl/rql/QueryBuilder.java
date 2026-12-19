// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.rql;

import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.Perdicate;
import com.gratex.rqlAntlr.model.Type;
import com.gratex.rqlAntlr.xpath.XEvalBuilder;
import com.gratex.rqlAntlr.xpath.XType;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Applies an RQL request to an in-memory collection and computes range/count information for the
 * response.
 *
 * <p>The builder wraps a {@link RqlRequest}, optionally filters the produced items with a
 * {@link Predicate}, and delegates the actual traversal and projection to an internal
 * {@link XEvalBuilder}. It also reports the number of matching items through {@link #count()} when
 * the request asks for a count.</p>
 */
public class QueryBuilder {

    /** Source request supplying the RQL traverse and range. */
    @Getter private final RqlRequest req;

    /** Property names that callers require in addition to those named by the RQL select clause. */
    @Getter private final List<String> reqProj = new ArrayList<>();

    /** Optional item filter applied before the RQL projection runs. */
    @Setter private Predicate predicate;

    /** Number of items produced by the last {@link #call(Function)} invocation. */
    @Setter @Getter private long count = 0;

    /**
     * Creates a builder for the given request.
     *
     * @param req source request
     * @throws IllegalArgumentException if {@code req} is {@code null}
     */
    public QueryBuilder(RqlRequest req) {
        if (req == null) {
            throw new IllegalArgumentException("traverse is null");
        }
        this.req = req;
    }

    /**
     * Adds property names that must be projected in addition to the RQL select clause.
     *
     * @param required names to append to the projection
     */
    public void addReqProj(List<String> required) {
        this.reqProj.addAll(required);
    }

    /**
     * Returns the number of matched items when the request asks for a count.
     *
     * @return the last computed count, or {@code -1} when the request does not ask for one
     */
    public long count() {
        if (req.hasCount()) {
            return count;
        }
        return -1;
    }

    /**
     * Applies the RQL request to the data produced by {@code func}.
     *
     * <p>The supplied function receives {@code true} when the RQL contains a select clause, which
     * tells the data source whether entities must be projected/cloned. When the result is a
     * collection, its size is recorded as {@link #count}, the configured range window is applied,
     * and {@link RqlRequest#apply(Collection, long)} is called to emit the {@code Content-Range}
     * header.</p>
     *
     * @param func data supplier receiving the "has select" flag
     * @return the projected and paginated result, or the plain result when it is not a collection
     */
    public Object call(Function<Boolean, Object> func) {
        setCount(0);

        Range range = req.getRange();

        EvalBuilder builder = new EvalBuilder(range, predicate, reqProj);

        boolean hasSelect = new Perdicate(true) {
            /**
             * Accepts {@code select} operators in either representation.
             *
             * @return {@code true} for select operators
             */
            @Override
            protected boolean doAccept() {
                return forType(Type.select) || forType(XType.xSelect);
            }
        }.filterAll(req.getTraverse()) != null;

        Object l = builder.apply(req.getTraverse(), func.apply(hasSelect));
        if (l instanceof Collection) {
            count = ((Collection<?>) l).size();
            l = paginate(l, builder);
            req.apply((Collection<?>) l, count);
        }
        return l;
    }

    /**
     * Applies the range window discovered by {@code builder} to a collection result.
     *
     * @param l result to paginate
     * @param builder builder supplying the resolved limit and offset
     * @return the original value when no limit is set, otherwise a sub-list view of the window
     */
    private static Object paginate(Object l, EvalBuilder builder) {
        if (builder.lim == -1) {
            return l;
        }
        if (builder.off < 0) {
            builder.off = 0;
        }
        List<?> r = l instanceof List ? (List<?>) l : new ArrayList<>((Collection<?>) l);
        return r.subList(Math.min(builder.off, r.size()), Math.min(builder.off + builder.lim, r.size()));
    }

    /**
     * RQL evaluator that keeps the request range and item predicate in scope while delegating the
     * traversal to {@link XEvalBuilder}.
     */
    private static final class EvalBuilder extends XEvalBuilder {

        /** Request range used to resolve limit and offset. */
        private final Range range;

        /** Optional item filter. */
        private final Predicate predicate;

        /** Resolved limit, filled after the traversal completes. */
        private int lim = -1;

        /** Resolved offset, filled after the traversal completes. */
        private int off = -1;

        /**
         * Creates the evaluator.
         *
         * @param range request range
         * @param predicate optional item filter
         * @param reqProj additional property names to project
         */
        EvalBuilder(Range range, Predicate predicate, List<String> reqProj) {
            this.range = range;
            this.predicate = predicate;
            select.addAll(reqProj);
        }

        /**
         * Disables built-in limiting so that {@link #paginate(Object, EvalBuilder)} can apply the
         * range after the full result is known.
         *
         * @return always {@code -1}
         */
        @Override
        protected int limit() {
            return -1;
        }

        /**
         * Disables built-in offsetting so that {@link #paginate(Object, EvalBuilder)} can apply the
         * range after the full result is known.
         *
         * @return always {@code -1}
         */
        @Override
        protected int offset() {
            return -1;
        }

        /**
         * Filters a single item with the configured predicate.
         *
         * @param o item to test
         * @return {@code o} when no predicate is set or the predicate accepts it; {@code null}
         *         otherwise
         */
        @Override
        public Object applyItem(Object o) {
            if (predicate != null && !predicate.test(o)) {
                return null;
            }
            return o;
        }

        /**
         * Applies the traversal, pre-filtering list inputs with {@link #applyItem(Object)} and
         * capturing the resolved range afterward.
         *
         * @param t traverse to apply
         * @param o input data
         * @return traversal result
         */
        @Override
        public Object apply(ITraverse t, Object o) {
            boolean filterPredicate = true;
            if (predicate != null && o instanceof List<?> l) {
                filterPredicate = false;
                List<Object> al = new ArrayList<>(l.size());
                for (Object i : l) {
                    Object x = applyItem(i);
                    if (x != null) {
                        al.add(x);
                    }
                }
                o = al;
            }
            Object r = super.apply(t, o, filterPredicate);
            lim = range.lim(limit);
            off = range.off(offset);
            return r;
        }
    }
}
