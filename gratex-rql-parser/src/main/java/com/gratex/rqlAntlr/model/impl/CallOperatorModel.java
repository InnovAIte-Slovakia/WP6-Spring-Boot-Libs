package com.gratex.rqlAntlr.model.impl;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.RqlException;
import com.gratex.rqlAntlr.model.*;
import com.gratex.rqlAntlr.model.builder.IRqlBuilder;
import com.gratex.rqlAntlr.model.builder.RqlContext;

import java.util.ArrayList;
import java.util.List;

public class CallOperatorModel extends CallOperator implements ICallOperator{
	
	private final Rql rql;
	
	@Override
	public IOpType get(String name) {
		return rql.get(name);
	}

	public CallOperatorModel(Rql rql, IOpType type) {
		super(type);
		this.rql = rql;
	}

	private final List<IArgument> arguments = new ArrayList<>();
	
	@Override
	public List<IArgument> getArguments() { return arguments; }
	
	@Override
	public void add(Object a){
		if(type.isComparator() ){ // additional check
			if( arguments.isEmpty() ){
				if(a instanceof ITypedValue tv){
                    if(tv.getType() != null) {
						throw new RqlException("Expecting name in:"+type.getName()).errorCode("argumentError");
					}
					Comparison.validateName(tv.getValue(null));
				} else {
					throw new RqlException("Expecting name in:"+type.getName()).errorCode("argumentError");
				}
			}else{
				if(!rql.allowFunction() && !(a instanceof IValue) ) {
					throw new RqlException("Expecting value in:"+type.getName()).errorCode("argumentError");
				}
			}
		}
    if( ("and".equals(this.type.getName()) || "or".equals(this.type.getName()) ) && a instanceof IValue ) {
		throw new RqlException(this.type.getName()+" can't have value "+a+" at "+arguments.size()).errorCode("argumentError");
	}

    if(a instanceof ArrayValue) {
		((ArrayValue) a).typeIndex(this.getType(), arguments.size());
	}
    arguments.add((IArgument)a);

		int max = this.type.getMaxArgs(); 
		if(max != IOpType.N && arguments.size() > max) {
			throw new RqlException("Incorrect argument count:"+this.type.getName()+" actual:" +arguments.size()+", max:"+max).errorCode("argumentError");
		}
	}
	
	@Override
	public Object check(){
		int min = this.type.getMinArgs();
		if(min != IOpType.N && arguments.size() < min) {
			throw new RqlException("Incorrect argument count:"+this.type.getName()+" actual:" +arguments.size()+", min:"+min).errorCode("argumentError");
		}
		return this;
	}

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
		
		for(IArgument a : arguments) {
			if(a instanceof ITraverse tr){
                Boolean b = tr.isAfter(t, tp);
				if(b != null) {
					return b;
				}
			}
		}
		
		return null;
	}
	
	@Override
	public Boolean isBefore(ITraverse t, IOpType... tp) {
		if(t == this) {
			return false;
		}
		IOpType q = getType();
		for(IOpType tmp : tp) {
			if(q == tmp) {
				return true;
			}
		}
		
		for(int j = arguments.size() - 1; j >= 0; j--){
			IArgument a = arguments.get(j);
			if(a instanceof ITraverse tr){
                Boolean b = tr.isBefore(t, tp);
				if(b != null) {
					return b;
				}
			}
		}
		
		return null;
	}
	
	@Override
	public Object traverse(IRqlBuilder<?> b, RqlContext c) {
		c.add(this);
		
//		if(!type.isDefault()){
//			Object o = b.createOperator(c, type);
//			for(Object a : arguments){
//				Object q = resolveArgument(a, b, c);
//				if(q != null) b.connect(c, type, o, q);
//			}
//			c.remove();
//			
//			if(o instanceof JunctionFilter) return ((JunctionFilter)o).resolve();
//			return o;	
//		}
		
		if(type == rql.get("and") || type == rql.get("or")){ // || type == Type.in
			if( arguments.isEmpty() ){
				c.remove();
				return null;
			}else if(arguments.size() == 1){
				Object o = resolveArgument(arguments.get(0), 0, b, c);
				c.remove();
				
				if(o instanceof JunctionFilter) {
					return ((JunctionFilter)o).resolve();
				}
				return o;
			}
		}else if(type.isComparator()){
			ITypedValue t = (ITypedValue)arguments.get(0);
			if(type.getMinArgs() == 1){
				Object o = b.createOperator(c, type, t.getValue(b::valueCallback), null);
				c.remove();
				
				if(o instanceof JunctionFilter) {
					return ((JunctionFilter)o).resolve();
				}
				return o;
			} else {
				Object arg = arguments.get(1);
				Object o = null;
				
				if(arg instanceof IValue v){
                    o = b.createOperator(c, type, t.getValue(b::valueCallback), resolveValue(v, 1, b, c));
				}else if(arg instanceof ITraverse m){
                    Object val = m.traverse(b, c);
					o = b.createOperator(c, type, t.getValue(b::valueCallback), val);
				}
				
				c.remove();				
				if(o instanceof JunctionFilter) {
					return ((JunctionFilter)o).resolve();
				}
				return o;
			}
		}
		
		if(type.isConnect()){
			List<Object> l = new ArrayList<>();
      int arg = 0;
			for(Object a : arguments){
				Object q = resolveArgument(a, arg, b, c);
				l.add(q);
        arg ++;
			}
			Object o = b.createOperator(c, type, l);
			c.remove();
			
			if(o instanceof JunctionFilter) {
				return ((JunctionFilter)o).resolve();
			}
			return o;
		}else{
			Object o = b.createOperator(c, type);
			int arg = 0;
      for(Object a : arguments){
				Object q = resolveArgument(a, arg, b, c);
				if(q != null) {
					b.connect(c, type, o, q);
				}
        arg ++;
			}
			c.remove();
			
			if(o instanceof JunctionFilter) {
				return ((JunctionFilter)o).resolve();
			}
			return o;	
		}
	}
	
	private Object resolveValue(IValue a, int index, IRqlBuilder<?> b, RqlContext c){
		if(a instanceof IArrayValue av){
            return av.traverse(b, c);
		}else if(a instanceof ITypedValue v){
            return b.createValue(this.getType(), index, v.getType(), v.getValue(b::valueCallback));
		}
		throw new RqlException(a.toString()).errorCode("argumentError");
	}
	
	private Object resolveArgument(Object a, int index, IRqlBuilder<?> b, RqlContext c){
		if(a instanceof ICallOperator o){
            return o.traverse(b, c);
		}else if(a instanceof IValue) {
			return resolveValue((IValue)a, index, b, c);
		}
		throw new RqlException(a.toString()).errorCode("argumentError");
	}
	
	@Override
	public List<ITraverse> lookup(Perdicate p) {
		List<ITraverse> l = new ArrayList<>();
		if(p.accept(this)) {
			l.add(this);
		}
		for(IArgument a : arguments) {
			if(a instanceof ITraverse t){
                l.addAll(t.lookup(p));
			}
		}
		return l;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append(type.getName()).append("(");
		boolean f = true;
		for(IArgument a: arguments){
			if(f) { f = false;
			} else { sb.append(","); }
			sb.append(a.toString());
		}
		sb.append(")");
		return sb.toString();
	}
	
	
	
}
