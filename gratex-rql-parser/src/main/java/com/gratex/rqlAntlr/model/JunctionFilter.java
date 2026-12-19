package com.gratex.rqlAntlr.model;

import java.util.ArrayList;
import java.util.List;

public abstract class JunctionFilter {

	private final IOpType type;
	private final List<Object> childs; // = new ArrayList<Object>();
	
	public JunctionFilter(IOpType type) {
		this(type, new ArrayList<>());
	}
	
	public JunctionFilter(IOpType type, List<Object> childs) {
		this.type = type;
		this.childs = childs;
	}
	
	public void add(Object c){
		childs.add(c);
	}
	
	public Object resolve(){
		if(childs.isEmpty()) {
			return null;
		}
		if(childs.size() == 1) {
			return childs.get(0);
		}
		return join(type, childs);
	}
	
	protected abstract Object join(IOpType type, List<Object> childs);
	
}
