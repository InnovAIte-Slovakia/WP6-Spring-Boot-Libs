package com.gratex.rqlAntlr.printBuilder;

import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.Type;
import com.gratex.rqlAntlr.model.ValueType;
import com.gratex.rqlAntlr.model.builder.AbstractOperatorBuilder;
import com.gratex.rqlAntlr.model.builder.AbstractValueBuilder;
import com.gratex.rqlAntlr.model.builder.ListRqlBuilder;

import java.util.ArrayList;
import java.util.List;

public class Sample extends ListRqlBuilder<Object>{

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Sample(){
		
		registerFactory(new AbstractValueBuilder<Boolean>() {
			@Override
			public Boolean createValue(ValueType type, String value) {
				return Boolean.valueOf(value);
			}			
		}, ValueType.bool);
		
		registerFactory(new AbstractOperatorBuilder<String, Object>() {
			@Override
			public String createOperator(IOpType type, String name, Object value) {
				return "("+ name + "="+type+"=" + value +")";
			}			
		}, Type.eq, Type.ne);
		
		registerFactory(new AbstractOperatorBuilder<List<?>, Object>() {
			@Override
			public List<?> createOperator(IOpType type) {
				List<String> l = new ArrayList<>();
				l.add(""+type);
				return l;
			}
			
			@Override
			public void connect(IOpType parentType, List parent, Object child) {
				parent.add(child);
			}
		}, Type.and, Type.or);
		
		registerFactory(new AbstractOperatorBuilder<String, Object>() {
			@Override
			public String createOperator(IOpType type, String name, Object value) {
				return "{"+ name + "="+type+"=" + value +"}";
			}			
		}, Type.in);
		
//		registerFactory(new AbstractOperatorBuilder<String, Object>() {
//			@Override
//			public String createOperator(IOpType type, List<Object> value) {
//				return ""+type+value;
//			}				
//		}, Type.limit);
	}
	
}
