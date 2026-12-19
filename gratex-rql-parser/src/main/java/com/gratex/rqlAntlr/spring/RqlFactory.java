package com.gratex.rqlAntlr.spring;

import com.gratex.rqlAntlr.Rql;

public interface RqlFactory {
//	public static final String name = "com.gratex.rqlAntlr.spring.RqlFactory";
	
	Rql createRql(String s);
	
}
