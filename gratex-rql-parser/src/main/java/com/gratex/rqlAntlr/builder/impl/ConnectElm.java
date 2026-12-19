package com.gratex.rqlAntlr.builder.impl;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.impl.CallOperatorModel;

import java.util.Arrays;
import java.util.List;

public class ConnectElm extends RqlElement{

	private final IOpType type;
	private final List<?> values;
	
	public ConnectElm(IOpType type, List<?> values) {
		this.type = type;
		this.values = values;
	}

	public ConnectElm(IOpType type, Object... values) {
		this.type = type;
		this.values = Arrays.asList(values);
	}
	
	@Override
	ITraverse build(Rql rql) {
		CallOperatorModel m = new CallOperatorModel(rql, type);
		for(Object o : values) {
			m.add(convert(rql, o));
		}
		return m;
	}

}
