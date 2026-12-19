package com.gratex.rqlAntlr.model;

import java.util.List;

public interface IArrayValue extends IValue, ITraverse{

	List<IValue> getValues();
	
}
