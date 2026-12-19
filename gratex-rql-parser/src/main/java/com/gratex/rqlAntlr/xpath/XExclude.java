package com.gratex.rqlAntlr.xpath;

import org.apache.commons.jxpath.JXPathContext;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class XExclude extends XNode{
	
	private final List<Object> values;
	
	public XExclude(List<Object> values) {
		this.values = values;
	}
	
	@Override
	public Object apply(JXPathContext inC, Object o) {
		if(o instanceof Map){
			Map<Object, Object> m = (Map<Object, Object>)o;
			Map<Object, Object> ret = new LinkedHashMap<>();
			for(Map.Entry<Object, Object> e : m.entrySet()){
				if(values.contains(e.getKey())) {
					continue;
				}
				ret.put(e.getKey(), e.getValue());
			}
			return ret;
		}
		return o;
	}

	@Override
	protected int order() { return MODIFY; }
	
	@Override
	public boolean simple() {		
		return true;
	}
}
