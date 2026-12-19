package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.RqlException;
import org.apache.commons.jxpath.JXPathContext;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class XMap extends XNode{

	private final List<XPair> entry;
	
	public XMap(List<Object> entry) {
		this.entry = new ArrayList<>();
		for(Object o : entry){
			if(o instanceof XPair) {
				this.entry.add((XPair)o);
			} else if(o instanceof List<?> l){
                if(l.size() != 2) {
					throw new RqlException("Array entry must be (key,value) "+l).errorCode("argumentError");
				}
				this.entry.add( new XPair(l.get(0), l.get(1)) );
			} else {
				throw new RqlException("Wrong entry "+o).errorCode("argumentError");
			}
		}
	}
	
	@Override
	public Object apply(JXPathContext inC, Object o) {
		inC = get(inC, o);
		Map<Object, Object> m = new LinkedHashMap<>();
		for(XPair p : entry){
			p.apply(inC, m, o);
//			Object[] r = p.apply(o);
//			m.put(r[0], r[1]);
		}
		return m;
	}
	
	@Override
	protected int order() { return MODIFY; }

	@Override
	public boolean simple() {
		for(XPair p : entry) {
			if(!p.simple()) {
				return false;
			}
		}
		return true;
	}
		
}
