package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.model.IOpType;

public class XRql extends Rql{

	public XRql(String q) {
		super(q);		
	}

	@Override
	public boolean allowFunction(){
		return true;
	}
	
	@Override
	public IOpType get(String name) {
		XType t = XType.get(name);
		if(t != null) {
			return t;
		}
		return super.get(name);
	}
	
}
