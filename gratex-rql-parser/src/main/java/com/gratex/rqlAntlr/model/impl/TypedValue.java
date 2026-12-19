package com.gratex.rqlAntlr.model.impl;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ITypedValue;
import com.gratex.rqlAntlr.model.ValueType;

import java.util.function.Function;


public class TypedValue implements ITypedValue {

	final Rql rql;

	final boolean function;

	@Override
	public IOpType get(String name) {
		return rql.get(name);
	}

	public TypedValue(Rql rql, ValueType type, String value, boolean function) {
		this.rql = rql;
		this.type = type;
		this.value = value;
		this.function = function;
	}
	
	private final ValueType type;
	
	@Override
	public ValueType getType() { return type; }
		
	private final String value;
	
	@Override
	public String getValue(Function<String, String> function) {
		if(this.function && function != null){
			return function.apply(value);
		}
		return value;
	}

	@Override
	public boolean isFunction() {
		return false;
	}

	@Override
	public String toString() {
		return type == null ? value : type.name()+":"+value + (function ? "()" : "");
	}
	
}
