package com.gratex.rqlAntlr.match;

import java.util.ArrayList;
import java.util.List;

public abstract class AndOr implements MtNode {

	public AndOr(MtNode n){
		if(n != null) {
			childs.add(n);
		}
	}
	
	protected List<MtNode> childs = new ArrayList<>();
	public List<MtNode> getChilds() { return childs; }
	public void add(MtNode n){ childs.add(n); }
	
}
