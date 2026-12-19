package com.gratex.rqlAntlr.mongo;

public abstract class AbstractCustomHandler implements ICustomHandler{

	@Override
	public Object unapply(Object value) {
		return value;
	}

}
