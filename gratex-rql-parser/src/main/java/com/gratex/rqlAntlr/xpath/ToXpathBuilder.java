package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.builder.IOperatorBuilder;
import com.gratex.rqlAntlr.model.builder.IRqlContext;

import java.util.List;

public class ToXpathBuilder implements IOperatorBuilder<Object, Object>{

	protected final IOperatorBuilder builder;
	public ToXpathBuilder(IOperatorBuilder builder) {
		this.builder = builder;
	}
	
	@Override
	public Object createOperator(IOpType type) {
		return builder.createOperator(type);
	}
	
	@Override
	public void connect(IOpType parentType, Object parent, Object child) {
		builder.connect(parentType, parent, child);
	}
	
	@Override
	public Object createOperator(IOpType type, String name, Object value) {
		return builder.createOperator(type, name.replace(".", "/"), value);
	}
	
	@Override
	public Object createOperator(IOpType type, List<Object> value) {
		return builder.createOperator(type, value);
	}
	
	// ------------------------------------------------------------------------------------------------
	
	@Override
	public Object createOperator(IRqlContext c, IOpType type) {
		return builder.createOperator(c, type);
	}
	
	@Override
	public void connect(IRqlContext c, IOpType parentType, Object parent, Object child) {
		builder.connect(c, parentType, parent, child);
	}
	
	@Override
	public Object createOperator(IRqlContext c, IOpType type, String name, Object value) {
		return builder.createOperator(c, type, name.replace(".", "/"), value);
	}
	
	@Override
	public Object createOperator(IRqlContext c, IOpType type, List<Object> value) {
		return builder.createOperator(c, type, value);
	}
	
}
