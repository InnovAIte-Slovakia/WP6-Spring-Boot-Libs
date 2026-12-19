package com.gratex.rqlAntlr.model.builder;

import com.gratex.rqlAntlr.model.IOpType;

import java.util.List;

public interface IRqlBuilder<ArrayType> extends IValueBuilder<Object>{

	ArrayType createArray();
	
	void addArrayValue(ArrayType array, Object value);
	// 

	String valueCallback(String value);

	Object createOperator(IRqlContext c, IOpType type);
	
	void connect(IRqlContext c, IOpType parentType, Object parent, Object child);
	
	Object createOperator(IRqlContext c, IOpType type, String name, Object value);
	
	Object createOperator(IRqlContext c, IOpType type, List<Object> value);
	
}
