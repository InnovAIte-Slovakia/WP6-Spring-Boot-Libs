package com.gratex.rqlAntlr.builder.impl;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.IValue;
import com.gratex.rqlAntlr.model.impl.Comparison;

public class SimpleElm extends RqlElement{
	
	private final IOpType type;
	private final String name;
	private final Object value;
	
	public SimpleElm(IOpType type, String name, Object value) {
		this.type = type;
		this.name = name;
		this.value = value;
	}

	@Override
	public ITraverse build(Rql rql){
		return new Comparison(rql, name, type, (IValue)convert(rql, value));
	}
	
}
