package com.gratex.rqlAntlr.xpath;

import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class XListFilter extends XNode{

    private final String xPath;
    private final boolean simple;
    private final boolean itr;

    private final XNode cond;

    public XListFilter(String s, XNode xNode) {
        xPath = s;
        simple = isSimple(xPath);
        itr = xPath.startsWith("[]");
        cond = xNode;
    }

    private CompiledExpression p = null;

    void cond(Object l){
        if(l instanceof List){
            Iterator<Object> it = ((List) l).iterator();
            while (it.hasNext()){
                if(cond.apply(null, it.next()) == null) it.remove();
            }
        }
    }

    @Override
    public Object apply(JXPathContext inC, Object o) {
        if(o == null) return o;

        if(itr){
            if (simple && o instanceof Map) {
                Object v = ((Map) o).get(xPath);
                cond(v);
            } else {
                if (p == null) {
                    if (itr) {
                        p = JXPathContext.compile(xPath.substring(2));
                    } else {
                        p = JXPathContext.compile(xPath); // .newContext(o)
                    }
                }

                Iterator<?> i = p.iterate(get(inC, o));
                while(i.hasNext()){
                    Object v = i.next();
                    if (v != null) {
                        cond(v);
                    }
                }
            }
        }else {
            Object v;
            if (simple && o instanceof Map) {
                v = ((Map) o).get(xPath);
            } else {
                if (p == null) {
                    if (itr) {
                        p = JXPathContext.compile(xPath.substring(2));
                    } else {
                        p = JXPathContext.compile(xPath); // .newContext(o)
                    }
                }
                JXPathContext c = get(inC, o);
                v = p.getValue(c);
            }

            if (v != null) {
                cond(v);
            }
        }

        return o;
    }

    @Override
    protected int order() { return TRANSFORM; }

    @Override
    public boolean simple() { return simple; }

}
