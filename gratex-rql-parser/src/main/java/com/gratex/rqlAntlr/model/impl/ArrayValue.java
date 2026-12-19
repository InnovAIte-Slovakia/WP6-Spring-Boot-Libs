package com.gratex.rqlAntlr.model.impl;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.RqlException;
import com.gratex.rqlAntlr.model.*;
import com.gratex.rqlAntlr.model.builder.IRqlBuilder;
import com.gratex.rqlAntlr.model.builder.RqlContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ArrayValue implements IArrayValue {

  @Override
	public IOpType get(String name) {
		return rql.get(name);
	}
	
	final Rql rql;
	
	public ArrayValue(Rql rql) {
		this.rql = rql;
	}

  private IOpType type;
  private int index;

  void typeIndex(IOpType t, int i){
    this.type = t;
    this.index = i;
  }

	private final List<IValue> values = new ArrayList<>();
	
	@Override
	public List<IValue> getValues() { return values; }
	
	public void add(IValue v){ values.add(v); }
	
	@Override
	public Object traverse(IRqlBuilder<?> b) {
		return traverse(b, new RqlContext(this));
	}
	
	@Override
	public Boolean isAfter(ITraverse t, IOpType... tp) {
		return null; // skip
	}
	
	@Override
	public Boolean isBefore(ITraverse t, IOpType... tp) {
		return null; // skip
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public Object traverse(IRqlBuilder<?> b, RqlContext c) {
		c.add(this);
		
		Object arr = b.createArray();
		
		for(IValue value : values){
			Object val;
			if(value instanceof IArrayValue a){
                val = a.traverse(b, c);
			}else if(value instanceof ITypedValue tv){
                val = b.createValue(type, index, tv.getType(), tv.getValue( b::valueCallback ));
			} else {
				throw new RqlException(value.toString()).errorCode("argumentError");
			}
			
			((IRqlBuilder)b).addArrayValue(arr, val);
		}
		
		c.remove();
		return arr;
	}
	
	@Override
	public List<ITraverse> lookup(Perdicate p) {
		return p.accept(this) ? Collections.singletonList(this) : Collections.EMPTY_LIST;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder("(");
		for(IValue v : values){
			if(sb.length() > 1) {
				sb.append(", ");
			}
			sb.append(v.toString());
		}
		sb.append(")");
		return sb.toString();
	}
	
}
