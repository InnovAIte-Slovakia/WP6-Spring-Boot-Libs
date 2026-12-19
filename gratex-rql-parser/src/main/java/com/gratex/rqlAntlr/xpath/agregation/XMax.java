package com.gratex.rqlAntlr.xpath.agregation;

import com.gratex.rqlAntlr.xpath.XContext;
import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.math.BigDecimal;
import java.util.List;

public class XMax extends ArgFunc{

	public XMax(String name, String toName) {
		super(name, toName);
	}

  @Override
  protected Object apply(CompiledExpression p, List l) {
    Comparable c = null;

    for(Object o : l){
      JXPathContext con = JXPathContext.newContext(XContext.sharedContext, o);
      con.setLenient(true);
      Comparable a = (Comparable)p.getValue(con);
      if(c == null || c.compareTo(a) < 0) {
		c = a;
	}
    }

    return c;
  }
  
  @Override
	public BigDecimal apply(BigDecimal v, JXPathContext c) {
		Object val = path().getValue(c);
		if(val == null) {
			return v;
		}
		if(v == null) {
			return new BigDecimal(val.toString());
		}
		
		return v.max(new BigDecimal(val.toString()));
		
	}
}
