package com.gratex.rqlAntlr.xpath;

import org.apache.commons.jxpath.JXPathContext;

import java.util.List;

public class XAnd extends XAndOr{
	
	public XAnd(List<Object> l) {
		super(l);
	}

	@Override
	public Object apply(JXPathContext inC, Object o) {
		if(!simple()) {
			inC = get(inC, o);
		}
		for(XNode n : childs) {
			if(n.apply(inC, o) == null) {
				return null;
			}
		}
		return o;
	}
	
}
