package com.gratex.rqlAntlr.model;

import com.gratex.rqlAntlr.model.builder.IRqlBuilder;
import com.gratex.rqlAntlr.model.builder.RqlContext;

import java.util.List;

public interface ITraverse extends ITerm {
	
	Object traverse(IRqlBuilder<?> b);
	
	Object traverse(IRqlBuilder<?> b, RqlContext c);
	
	/** null - neviem */
    Boolean isAfter(ITraverse t, IOpType... tp);
	Boolean isBefore(ITraverse t, IOpType... tp);
	
	List<ITraverse> lookup(Perdicate p);
}
