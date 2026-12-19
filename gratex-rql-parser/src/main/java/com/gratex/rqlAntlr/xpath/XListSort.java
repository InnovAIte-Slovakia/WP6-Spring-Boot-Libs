package com.gratex.rqlAntlr.xpath;

import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class XListSort extends XNode{

    private final String xPath;
    private final boolean simple;
    private final boolean itr;

    private final XSort sort;

    public XListSort(List<String> v) {
        xPath = v.get(0);
        simple = isSimple(xPath);
        itr = xPath.startsWith("[]");
        sort = new XSort(v.subList(1, v.size()));
    }

    private CompiledExpression p = null;

    @Override
    public Object apply(JXPathContext inC, Object o) {
        if(o == null) return o;

        if(itr){
            if (simple && o instanceof Map) {
                Object v = ((Map) o).get(xPath);
                sort.apply(null, v);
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
                        sort.apply(null, v);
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
                sort.apply(null, v);
            }
        }

        return o;
    }

    @Override
    protected int order() { return TRANSFORM; }

    @Override
    public boolean simple() { return simple; }

}
