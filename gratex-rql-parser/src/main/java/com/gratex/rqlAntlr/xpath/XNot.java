package com.gratex.rqlAntlr.xpath;

import org.apache.commons.jxpath.JXPathContext;

public class XNot extends XNode{
	
	private final XNode n;
	
	public XNot(XNode n) {
		this.n = n;
	}

	@Override
	public Object apply(JXPathContext inC, Object o) {
		Object r = n.apply(inC, o);
		return r == null ? o : null;
	}
	
	@Override
	protected int order() { return TRANSFORM; }

	@Override
	public boolean simple() { return n.simple(); }	

}
