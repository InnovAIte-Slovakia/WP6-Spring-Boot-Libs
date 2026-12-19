package com.gratex.rqlAntlr.xtest;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.model.IOpType;

public class XRql extends Rql{

	public XRql(boolean asDnf, String q) {
		super(asDnf, q);
	}

	public XRql(String q) {
		super(q);
	}

	@Override
	public IOpType get(String name) {
		return XType.get(name);
	}
	
}
