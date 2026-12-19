package com.gratex.bl.rql.match

import com.gratex.rqlAntlr.model.IComparison
import com.gratex.rqlAntlr.model.ITraverse
import com.gratex.rqlAntlr.model.IValue
import com.gratex.rqlAntlr.model.ValueType
import com.gratex.rqlAntlr.model.impl.ArrayValue
import com.gratex.rqlAntlr.model.impl.TypedValue
import com.gratex.rqlAntlr.xpath.XRql
import groovy.transform.CompileStatic

/**
 * Package-local fixtures shared by the match-package suites; kept in one place so the parser
 * input shape and value construction do not drift between suites.
 */
@CompileStatic
final class MatchFixtures {

    private MatchFixtures() {}

    static ITraverse tr(String q) {
        new XRql(q).parse()
    }

    static IValue typed(ValueType type, String value) {
        new TypedValue(null, type, value, false)
    }

    static IValue string(String value) {
        typed(ValueType.string, value)
    }

    static ArrayValue array(IValue... values) {
        ArrayValue a = new ArrayValue(null)
        for (IValue v : values) a.add(v)
        a
    }

    static IValue comparisonValue(ITraverse t) {
        t instanceof IComparison ? ((IComparison) t).value : null
    }
}
