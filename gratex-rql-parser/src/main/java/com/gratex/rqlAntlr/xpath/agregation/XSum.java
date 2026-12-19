package com.gratex.rqlAntlr.xpath.agregation;

import com.gratex.rqlAntlr.xpath.XContext;
import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.math.BigDecimal;
import java.util.List;

public class XSum extends ArgFunc{

	public XSum(String name, String toName) {
		super(name, toName);
	}

  @Override
  protected Object apply(CompiledExpression p, List l) {
  	BigDecimal s = new BigDecimal(0);
  	for(Object o : l){
			JXPathContext con = JXPathContext.newContext(XContext.sharedContext, o);
			con.setLenient(true);
  		Object tmp = p.getValue(con);
  		if(tmp != null) {
			s = s.add(new BigDecimal(tmp.toString()));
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
		return v.add(new BigDecimal(val.toString()) );
	}
  

}
