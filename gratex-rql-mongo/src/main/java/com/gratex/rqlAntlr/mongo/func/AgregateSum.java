package com.gratex.rqlAntlr.mongo.func;

import java.math.BigDecimal;
import java.util.Iterator;

public class AgregateSum extends AgregateFunc{

	public AgregateSum(String name, String toName) {
		super(name, toName);
	}

	@Override
	public Object doEval(Iterator<?> i) {
		BigDecimal s = new BigDecimal(0);
		
		while(i.hasNext()){
			BigDecimal q = new BigDecimal(i.next().toString());
//			System.out.println(">"+q);
			s = s.add(q);
		}
//		System.out.println(s);
		return s;
	}

}
