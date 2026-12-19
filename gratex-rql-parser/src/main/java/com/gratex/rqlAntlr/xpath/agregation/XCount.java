package com.gratex.rqlAntlr.xpath.agregation;

import com.gratex.rqlAntlr.xpath.XContext;
import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.math.BigDecimal;
import java.util.List;

public class XCount extends ArgFunc{

	public XCount(String name, String toName) {
		super(name, toName);
	}

  @Override
  protected Object apply(CompiledExpression p, List l) {
  	long s = 0;
  	for(Object o : l){
			JXPathContext c = JXPathContext.newContext(XContext.sharedContext, o);
			c.setLenient(true);
  		Object tmp = p.getValue(c);
  		if(tmp != null) {
			s++;
		}
  	}
  	return s;
  }

	@Override
	public BigDecimal apply(BigDecimal v, JXPathContext c) {
		if(v == null) {
			v = new BigDecimal(0);
		}
		Object val = path().getValue(c);
		if(val == null) {
			return v;
		}
		return v.add(BigDecimal.ONE);
	}

}
