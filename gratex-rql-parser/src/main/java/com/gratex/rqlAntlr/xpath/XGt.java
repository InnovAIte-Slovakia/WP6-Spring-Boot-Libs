package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.xpath.convert.Convert;
import com.gratex.rqlAntlr.xpath.convert.UniformComarable;

public class XGt extends XCmp{

	public XGt(String xPath, Object value) {
		super(xPath, value);
	}

	@Override
	protected boolean compare(Object a, Object b) {
//		if(a == null && b == null) return true;
		if(a == null || b == null) return false;


		UniformComarable cx = supprt.uniformComarable(a.getClass(), b.getClass());
		if(cx != null) {
			return cx.compaere(a, b) < 0;
		}
		
		cx = supprt.uniformComarable(b.getClass(), a.getClass());
		if(cx != null) {
			return cx.compaere(b, a) > 0;
		}
		
		if(b instanceof Comparable<?>){
			Comparable c = (Comparable)b;
			Object v = Convert.convert(a, b.getClass());
			if(c.getClass().equals(v.getClass())) {
				return c.compareTo(v) > 0;
			}
		}
		return false;
	}
	
}
