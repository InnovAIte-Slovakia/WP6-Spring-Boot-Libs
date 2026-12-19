package com.gratex.rqlAntlr.model.builder;

import com.gratex.rqlAntlr.model.IOpType;

import java.util.List;

public interface IOperatorBuilder<T, U> {

	T createOperator(IOpType type);
	
	void connect(IOpType parentType, T parent, U child);
	
	T createOperator(IOpType type, String name, Object value);
	
	T createOperator(IOpType type, List<U> value);
	
	// RqlContext
	
	T createOperator(IRqlContext c, IOpType type);
	
	void connect(IRqlContext c, IOpType parentType, T parent, U child);
	
	T createOperator(IRqlContext c, IOpType type, String name, Object value);
	
	T createOperator(IRqlContext c, IOpType type, List<U> value);
	
}
