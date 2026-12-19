package com.gratex.rqlAntlr.xpath;

import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.util.Iterator;

public class XElemMatch extends XNode {

    final String xPath;
    final XNode mtch;

    public XElemMatch(String xPath, XNode mtch) {
        this.xPath = xPath;
        this.mtch = mtch;

    }

    CompiledExpression p = null;

    @Override
    public Object apply(JXPathContext jxPathContext, Object o) {
        if (simple() && o instanceof java.util.Map) {
            if(mtch.apply(null, ((java.util.Map)o).get(xPath)) != null) return o;
        }else{
            JXPathContext ctx = XNode.get(jxPathContext, o);
            if(p == null) p = JXPathContext.compile(xPath);
            Iterator it = p.iterate(ctx);
            while(it.hasNext()) if(mtch.apply(null, it.next()) != null) return o;
        }
        return null;
    }

    @Override
    protected int order() {
        return XNode.TRANSFORM;
    }

    @Override
    public boolean simple() {
        return XNode.isSimple(xPath);
    }

}
