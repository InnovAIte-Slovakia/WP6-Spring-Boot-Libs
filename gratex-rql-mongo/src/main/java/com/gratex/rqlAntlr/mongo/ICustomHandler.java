package com.gratex.rqlAntlr.mongo;

public interface ICustomHandler {

	String name();
	
	Object unapply(Object value);
	
}
