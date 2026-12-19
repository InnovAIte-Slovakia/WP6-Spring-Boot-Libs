package com.gratex.rqlAntlr.model.impl;

import com.gratex.rqlAntlr.model.IOpType;

public abstract class CallOperator {

	protected final IOpType type;
	
	public IOpType getType() { return type; }
	
	public CallOperator(IOpType type) {
		this.type = type;
	}

	public abstract void add(Object a);

	public abstract Object check();
	
}
