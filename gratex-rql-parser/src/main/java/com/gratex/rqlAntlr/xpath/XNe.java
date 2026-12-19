package com.gratex.rqlAntlr.xpath;

import org.apache.commons.jxpath.JXPathContext;

public class XNe extends XEq{

	public XNe(String xPath, Object value) {
		super(xPath, value);
	}

	@Override
	public Object apply(JXPathContext inC, Object o) {
		Object r = super.apply(inC, o);
		return r == null ? o : null;
	}
	
}
