package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.model.IOpType;

public interface IRqlTypeFactory {

	IOpType get(String name);
	
}
