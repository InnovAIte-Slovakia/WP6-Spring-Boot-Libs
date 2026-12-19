package com.gratex.rqlAntlr.mongo.func;

import java.math.BigDecimal;
import java.util.Iterator;

public class AgregateMin extends AgregateFunc{

	public AgregateMin(String name, String toName) {
		super(name, toName);
	}

	@Override
	public Object doEval(Iterator<?> i) {
		BigDecimal s = null; //new BigDecimal(0);
		
		while(i.hasNext()){
			BigDecimal q = new BigDecimal(i.next().toString());
			if(s == null) s = q;
			else s = s.min(q);
		}
		
		return s;
	}
	
}
