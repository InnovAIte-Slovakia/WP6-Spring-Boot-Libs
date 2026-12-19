package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.xpath.convert.Convert;

import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public abstract class NinIn extends XNode{
	
	protected final String nm;
	protected final boolean simple;
	
	
	protected final List values;
	
	public NinIn(String nm, List values) {
		this.nm = nm;
		simple = isSimple(nm);
		
		this.values = values;
	}

	protected boolean equals(Object b, Object v){
		if(b instanceof BigDecimal bb && v instanceof BigDecimal vv){
            return bb.compareTo(vv) == 0;
		}
		return b.equals(v);
	}

	protected boolean compare(Object a, Object b) {
		if(b instanceof List l){
            for(Object tmp : l){
				if(a.equals(tmp.toString())) {
					return true;
				}
				Object v = Convert.convert(tmp, a.getClass());
				if(equals(a, v)) {
					return true;
				}
			}
			return false;
		}else{
			if(a.equals(b.toString())) {
				return true;
			}
			Object v = Convert.convert(b, a.getClass());
			return equals(a, v);
		}
	}

	protected CompiledExpression p = null;
	
	protected Object getValue(JXPathContext inC, Object o) {
		if(simple && o instanceof Map) {
			return xConvert( ((Map)o).get(nm) );
		}
		
		if(p == null) {
			p = JXPathContext.compile(nm);
		}
		JXPathContext c = get(inC, o);
		return xConvert( p.getValue(c) );
	}
	
	@Override
	protected int order() {
		return TRANSFORM;
	}

	@Override
	public boolean simple() { return simple; }	
	
}
