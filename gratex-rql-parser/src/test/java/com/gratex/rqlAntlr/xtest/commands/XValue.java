package com.gratex.rqlAntlr.xtest.commands;

public class XValue implements IToValue{

	final String value;

	public XValue(String value) {
		super();
		this.value = value;
	}

	@Override
	public Object getValue(Object o) {
		return value;
	}
	
}
