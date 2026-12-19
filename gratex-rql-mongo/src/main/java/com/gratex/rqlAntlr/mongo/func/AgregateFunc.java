package com.gratex.rqlAntlr.mongo.func;

import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.util.Iterator;
import java.util.Map;

public abstract class AgregateFunc {

	final String name;
	final String toName;
	
	public AgregateFunc(String name, String toName) {
		this.name = name;
		this.toName = toName;
	}
	
	public void eval(Map o){
		String nm = name.startsWith("/") ? name : name.replace(".", "/");
		CompiledExpression p = JXPathContext.compile(nm); // .newContext(o)
		Iterator<?> i = p.iterate(JXPathContext.newContext(o));
		Object r = doEval(i);
		if(r != null) o.put(toName, r);
	}
	
	public abstract Object doEval(Iterator<?> i); 
	
}