package com.gratex.rqlAntlr.model;

import java.util.List;

public interface ICallOperator extends IArgument, IType{

	@Override
    IOpType getType();
	
	List<IArgument> getArguments();
	
}
