package com.gratex.rqlAntlr.model.builder;

import com.gratex.rqlAntlr.model.IOpType;

import java.util.List;

public abstract class AbstractOperatorBuilder<T, U> implements IOperatorBuilder<T, U>{

	@Override
	public T createOperator(IOpType type) {
		throw new UnsupportedOperationException();
	}

	@Override
	public T createOperator(IOpType type, String name, Object value) {
		throw new UnsupportedOperationException();
	}

	@Override
	public void connect(IOpType parentType, T parent, U child) {
		throw new UnsupportedOperationException();
	}

	@Override
	public T createOperator(IOpType type, List<U> value) {
		throw new UnsupportedOperationException();
	}
	
	// -----------------------------------------------------------------------------------------------------
	
	@Override
	public T createOperator(IRqlContext c, IOpType type) {
		return createOperator(type);
	}

	@Override
	public void connect(IRqlContext c, IOpType parentType, T parent, U child) {
		connect(parentType, parent, child);
	}

	@Override
	public T createOperator(IRqlContext c, IOpType type, String name, Object value) {
		return createOperator(type, name, value);
	}

	@Override
	public T createOperator(IRqlContext c, IOpType type, List<U> value) {
		return createOperator(type, value);
	}
	
}
