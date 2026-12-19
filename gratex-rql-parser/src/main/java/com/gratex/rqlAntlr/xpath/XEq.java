package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.xpath.convert.Convert;
import com.gratex.rqlAntlr.xpath.convert.UniformComarable;

import java.math.BigDecimal;

public class XEq extends XCmp{

	public XEq(String xPath, Object value) {
		super(xPath, value);
		this.field = xPath;
		this.value = value;
	}

	private final String field;
	private final Object value;

	public String getField() {
		return field;
	}

	public Object getValue() {
		return value;
	}

	@Override
	protected boolean compare(Object a, Object b) {
		if(a == null && b == null) return true;
		if(a == null || b == null) return false;

		UniformComarable c = supprt.uniformComarable(a.getClass(), b.getClass());
		if(c != null) {
			return c.compaere(a, b) == 0;
		}
		
		c = supprt.uniformComarable(b.getClass(), a.getClass());
		if(c != null) {
			return c.compaere(b, a) == 0;
		}
				
		if(a.equals(b.toString())) {
			return true;
		}
		
		Object v = Convert.convert(a, b.getClass());
		if(b instanceof BigDecimal bb && v instanceof BigDecimal vv){
            return bb.compareTo(vv) == 0;
		}
		return b.equals(v);
	}
	
}
