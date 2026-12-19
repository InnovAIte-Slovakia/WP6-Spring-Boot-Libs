package com.gratex.rqlAntlr.builder.impl;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.builder.IRqlElementList;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.impl.AndOrModel;

import java.util.ArrayList;
import java.util.List;

public class ListElm extends RqlElement implements IRqlElementList{
	private final List<Object> childs = new ArrayList<>();

	private final String op;
	
	public ListElm(String op) {
		this.op = op;
	}

	@Override
	public IRqlElementList add(Object e) {
		childs.add(e);
		return this;
	}
	
	private Object build(Object o, Rql rql){
		if(o instanceof RqlElement) {
			return ((RqlElement)o).build(rql);
		}
		return o;
	}
	
	@Override
	public ITraverse build(Rql rql) {
		AndOrModel m = new AndOrModel(rql, build(childs.get(0), rql));
		for(int i = 1; i < childs.size(); i++) {
			m.add(op, build(childs.get(i), rql));
		}
		return m;
	}
	
}
