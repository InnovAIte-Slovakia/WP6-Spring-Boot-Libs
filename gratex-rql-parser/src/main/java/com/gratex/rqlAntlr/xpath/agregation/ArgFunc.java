package com.gratex.rqlAntlr.xpath.agregation;

import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.math.BigDecimal;
import java.util.List;

public abstract class ArgFunc {

  private final String toName;
  private final String name;

  public String toName(){ return toName; }

	public ArgFunc(String name, String toName) {
    this.name = name;
    this.toName = toName;
	}

  protected abstract Object apply(CompiledExpression p, List l);

  public abstract BigDecimal apply(BigDecimal v, JXPathContext c);
  
  private CompiledExpression p = null;
  protected CompiledExpression path(){
  	if(p == null){
    	String nm = name.startsWith("/") ? name : name.replace(".", "/");
    	p = JXPathContext.compile(nm); // .newContext(o)
    }
  	return p;
  }
  
	public Object apply(List l){
    return apply(path(), l);
	}
	
}
