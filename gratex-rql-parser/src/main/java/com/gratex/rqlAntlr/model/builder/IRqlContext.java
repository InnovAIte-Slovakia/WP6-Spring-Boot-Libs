package com.gratex.rqlAntlr.model.builder;

import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.IType;

import java.util.List;

public interface IRqlContext {

	List<ITraverse> stack();
	List<IType> typeStack();
	
	boolean isIn(IOpType... t);
	boolean isAfter(IOpType... t);
	boolean isBefore(IOpType... t);
}
