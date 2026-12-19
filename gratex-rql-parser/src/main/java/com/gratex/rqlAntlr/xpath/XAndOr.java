package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.RqlException;

import java.util.ArrayList;
import java.util.List;

public abstract class XAndOr extends XNode{
	
	protected final List<XNode> childs = new ArrayList<>();
	
	public XAndOr(List<Object> l){
		for(Object o : l){
			if(!(o instanceof XNode n)) {
				throw new RqlException("Unsuported type "+o).errorCode("argumentError");
			}
            if(n.order() != XNode.TRANSFORM) {
				throw new RqlException("Unsuported type "+o).errorCode("argumentError");
			}
			childs.add(n);
		}
	}
	
	@Override
	protected int order() { return TRANSFORM; }

	@Override
	public boolean simple() {
		for(XNode c : childs) {
			if(!c.simple()) {
				return false;
			}
		}
		return true;
	}
		
}
