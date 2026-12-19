package com.gratex.rqlAntlr.model;

import com.gratex.rqlAntlr.RqlException;

public enum ValueType {

	string("string"),
	number("number"),
	bool("bool"),
	epoch("epoch");

	private final String name;

	ValueType(String name) {
		this.name = name;
	}

	public static ValueType get(String name) {
		if(name == null) {
			return null;
		}
		for(ValueType t : values()) {
			if(t.name.equals(name)) {
				return t;
			}
		}
		throw new RqlException("Wrong value type:" + name).errorCode("argumentError");
	}
}
