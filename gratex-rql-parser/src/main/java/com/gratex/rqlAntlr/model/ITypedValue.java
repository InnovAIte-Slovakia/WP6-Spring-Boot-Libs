package com.gratex.rqlAntlr.model;

import java.util.function.Function;

public interface ITypedValue extends IValue{

	ValueType getType();
	
	String getValue(Function<String, String> function);

	boolean isFunction();

}
