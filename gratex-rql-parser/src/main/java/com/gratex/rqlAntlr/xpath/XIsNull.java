package com.gratex.rqlAntlr.xpath;

import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;

public class XIsNull extends XNode{

	private final String xPath;
	private final boolean simple;
	private final boolean itr;

	private final boolean nl;
	
	public XIsNull(String xPath, boolean nl) {
		this.xPath = xPath;

		itr = xPath.startsWith("[]");
		simple = isSimple(itr ? xPath.substring(2) : xPath);
		
		this.nl = nl;
	}

	protected CompiledExpression p = null;
	private String sp = null;

	@Override
	public Object apply(JXPathContext inC, Object o) {
		if(itr){
			Iterator<?> i;

			if(simple && o instanceof Map) {
				if(sp == null) sp = xPath.substring(2);
				Object v = ((Map) o).get(sp);
				if(v instanceof Iterable<?>){
					i = ((Iterable)v).iterator();
				}else if(v != null){
					i = Collections.singletonList(v).iterator();
				}else{
					i = Collections.emptyIterator();
				}
			}else {
				if (p == null) {
					if (itr) {
						p = JXPathContext.compile(xPath.substring(2));
					} else {
						p = JXPathContext.compile(xPath); // .newContext(o)
					}
				}

				i = p.iterate(get(inC, o));
			}

			if (nl) {
				if (!i.hasNext()) {
					return null;
				}
				return o;
			} else {
				if (!i.hasNext()) {
					return o;
				}
				return null;
			}

		}else {
			Object v;
			if (simple && o instanceof Map) {
				v = ((Map) o).get(xPath);
			} else {
				if (p == null) {
					p = JXPathContext.compile(xPath);
				}
				v = p.getValue(get(inC, o));
			}
			v = xConvert(v);

			if (nl) {
				if (v == null) {
					return null;
				}
				return o;
			} else {
				if (v == null) {
					return o;
				}
				return null;
			}
		}
	}
	
	@Override
	protected int order() { return TRANSFORM; }

	@Override
	public boolean simple() { return simple; }
		
}
