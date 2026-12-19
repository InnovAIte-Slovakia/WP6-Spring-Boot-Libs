package com.gratex.rqlAntlr.model;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.RqlException;
import com.gratex.rqlAntlr.model.impl.*;

//import com.gratex.rqlAntlr.model.impl.AndOrBuilder;
//import com.gratex.rqlAntlr.model.impl.CallOperatorBuilder;


public class NodeFactory implements INodeFactory {

	final Rql rql;

	public NodeFactory(Rql rql) {
		this.rql = rql;
	}
	
	@Override
	public AndOr andOr(Object n){
//		this.rql.invalidateDnf();
//		this.rql.invalidateSimple();
//		if(this.b == null) return new AndOrModel(n, false);
		return new AndOrModel(rql, n);
//		return new AndOrBuilder(b, n);
	}
	
//	@Override
//	public AndOr andOrTop(Object n) {
//		if(this.b == null) return new AndOrModel(n, true);
//		return new AndOrBuilder(b, n);
//	}
	
	/* (non-Javadoc)
	 * @see com.gratex.rqlAntlr.model.INodeFactory#callOperator(java.lang.String)
	 */
	@Override
	public CallOperator callOperator(String name){
//		this.rql.invalidateDnf();
		IOpType t = rql.get(name);
//		if(this.b == null) 
		return new CallOperatorModel(rql, t);
//		return new CallOperatorBuilder(t, b);
	}

	@Override
	public Object typedValue(String type, String value){
		return new TypedValue(rql, ValueType.get(type), value, false);
	}

	/* (non-Javadoc)
	 * @see com.gratex.rqlAntlr.model.INodeFactory#typedValue(java.lang.String, java.lang.String)
	 */
	@Override
	public Object typedValue(String type, String value, boolean function){
//		if(type != null)this.rql.invalidateDnf();
		ValueType t = type == null ? null : ValueType.get(type);
//		if(b == null)
		return new TypedValue(rql, t, value, function);
//		return b.createValue(t, value);
	}
	
	/* (non-Javadoc)
	 * @see com.gratex.rqlAntlr.model.INodeFactory#comparison(java.lang.String, java.lang.String, java.lang.Object)
	 */
	@Override
	public Object comparison(String name, String simpleType, String type, Object value){
		IOpType t; // = type == null ? Type.eq : Type.get(type);
		if(type == null){ 
//			if("!=".equals(simpleType)) t = Type.ne;
            switch (simpleType) {
                case "<>":
                    t = rql.get("ne");
                    break;
                case "<":
                    t = rql.get("lt");
                    break;
                case "<=":
                    t = rql.get("le");
                    break;
                case ">":
                    t = rql.get("gt");
                    break;
                case ">=":
                    t = rql.get("ge");
                    break;
                case "=":
                    t = rql.get("eq");
                    break;
                default:
                    throw new RqlException("Unexpected: " + simpleType).errorCode("operatorError");
            }
		} else {
			t = rql.get(type);
		}		
//		if(b == null) 
		return new Comparison(rql, name, t, (IValue)value);
//		return b.createOperator(t, name, value);
	}
	

	@Override
	public Object array(){
		return new ArrayValue(rql);
//		return b.createArray();
	}

	@Override
	public void addToArray(Object arr, Object val, boolean fn) {
		if(val instanceof TypedValue v){
			TypedValue tv = new TypedValue(rql, v.getType(), v.getValue(null), fn);
			((ArrayValue)arr).add(tv);
		} else {
			((ArrayValue)arr).add((IValue) val);
		}
	}

}
