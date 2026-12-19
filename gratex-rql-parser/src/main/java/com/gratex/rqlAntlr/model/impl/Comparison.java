package com.gratex.rqlAntlr.model.impl;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.RqlException;
import com.gratex.rqlAntlr.model.*;
import com.gratex.rqlAntlr.model.builder.IRqlBuilder;
import com.gratex.rqlAntlr.model.builder.RqlContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Comparison implements IComparison {
	
	final Rql rql;
	
	@Override
	public IOpType get(String name) {
		return rql.get(name);
	}

	public static void validateName(String nm) {
		for(char c : nm.toCharArray()) {
			if(Character.isLetter(c)) continue;
			if(Character.isDigit(c)) continue;
			if(c == '.') continue;
			if(c == '_') continue;
			if(c == '-') continue;
			if(c == '/') continue;

			throw new RqlException("wrong name: "+nm).errorCode("argumentError");
		}
	}

	public Comparison(Rql rql, String name, IOpType type, IValue value) {
		this.rql = rql;
		this.name = name;
		this.type = type;
		this.value = value;
    	if(value instanceof ArrayValue) {
			((ArrayValue) value).typeIndex(type, 1);
		}
		validateName(name);
	}

	private final String name;	
	
	@Override
	public String getName() {
		return name;
	}

	private final IOpType type; // = Type.eq;
	
	@Override
	public IOpType getType() { return type; }

	private final IValue value;
	
	@Override
	public IValue getValue() { return value; }

	@Override
	public Object traverse(IRqlBuilder<?> b) {
		return traverse(b, new RqlContext(this));
	}
	
	@Override
	public Boolean isAfter(ITraverse t, IOpType... tp) {
		if(t == this) {
			return false;
		}
		IOpType q = getType();
		for(IOpType tmp : tp) {
			if(q == tmp) {
				return true;
			}
		}
		
		return null;
	}
	
	@Override
	public Boolean isBefore(ITraverse t, IOpType... tp) {
		return isAfter(t, tp);		
	}
	
	@Override
	public Object traverse(IRqlBuilder<?> b, RqlContext c) {
		c.add(this);
		
		Object val;
		if(value instanceof IArrayValue a) {
            val = a.traverse(b, c);
		} else if(value instanceof ITypedValue tv) {
            val = b.createValue(this.getType(), 1, tv.getType(), tv.getValue( b::valueCallback ));
		} else {
			throw new RqlException(value.toString()).errorCode("argumentError");
		}
		
		Object o;
		if(type.isComparator()){
			o = b.createOperator(c, this.type, this.name, val);	
		}else if(type.isConnect()){
			List<Object> l = new ArrayList<>(2);
			l.add(this.name); l.add(val);
			o = b.createOperator(c, type, l);
		}else{
			o = b.createOperator(c, type);
			b.connect(c, type, o, this.name);
			b.connect(c, type, o, val);			
		}
				
		c.remove();
		return o;
	}
	
	@Override
	public List<ITraverse> lookup(Perdicate p) {
		return p.accept(this) ? Collections.singletonList(this) : Collections.EMPTY_LIST;
	}

	@Override
	public String toString() {
		return type.getName()+"("+name+","+value+")";
	}
	
	
	
}
