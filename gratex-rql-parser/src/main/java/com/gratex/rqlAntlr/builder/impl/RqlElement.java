package com.gratex.rqlAntlr.builder.impl;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.builder.IRqlElement;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.IValue;
import com.gratex.rqlAntlr.model.ValueType;
import com.gratex.rqlAntlr.model.impl.ArrayValue;
import com.gratex.rqlAntlr.model.impl.TypedValue;
import com.gratex.rqlAntlr.spring.RqlWebMvcConfigurationSupport;

import java.util.Collection;

public abstract class RqlElement implements IRqlElement {

	abstract ITraverse build(Rql rql);
	
	@Override
	public ITraverse build() {
		Rql r = RqlWebMvcConfigurationSupport.SUPPORT().createRql(null);
		return build(r);
	}

  Object convert(Rql rql, Object o){
    if(o instanceof IRqlElement) {
      return ((IRqlElement) o).build();
    }else if(o instanceof Collection<?>){
      ArrayValue al = new ArrayValue(rql);
      for(Object tmp : (Collection<?>)o) {
		al.add((IValue)convert(rql, tmp));
	}
      return al;
    }else if(o instanceof Boolean){
      return new TypedValue(rql, ValueType.bool, o.toString(), false);
    }else if(o instanceof Long){
      return new TypedValue(rql, ValueType.number, o.toString(), false);
    }else if(o instanceof Integer){
      return new TypedValue(rql, ValueType.number, o.toString(), false);
    }else{
      String v = RqlWebMvcConfigurationSupport.SUPPORT().rqlValue(o);
      try { v = org.springframework.web.util.UriUtils.encodeQuery(v, "UTF-8");
      } catch (Exception e) { throw new RuntimeException(e); }
      return new TypedValue(rql, null, v, false);
    }
  }

}
