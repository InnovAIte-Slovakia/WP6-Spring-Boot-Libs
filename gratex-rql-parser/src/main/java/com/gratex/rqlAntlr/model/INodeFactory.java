package com.gratex.rqlAntlr.model;

import com.gratex.rqlAntlr.model.impl.AndOr;
import com.gratex.rqlAntlr.model.impl.CallOperator;

public interface INodeFactory {
	
	AndOr andOr(Object n);
	
//	public AndOr andOrTop(Object n);
	
	CallOperator callOperator(String name);
	
	Object comparison(String name, String simpleType, String type, Object value);
	
	Object typedValue(String type, String value);

	Object typedValue(String type, String value, boolean function);

	Object array();
	
	// void addToArray(Object arr, Object val);

	void addToArray(Object arr, Object val, boolean fn);

}