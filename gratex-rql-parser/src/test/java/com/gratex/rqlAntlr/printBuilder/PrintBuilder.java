package com.gratex.rqlAntlr.printBuilder;

import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.Type;
import com.gratex.rqlAntlr.model.ValueType;
import com.gratex.rqlAntlr.model.builder.AbstractOperatorBuilder;
import com.gratex.rqlAntlr.model.builder.AbstractValueBuilder;
import com.gratex.rqlAntlr.model.builder.ListRqlBuilder;

import java.util.List;

public class PrintBuilder extends ListRqlBuilder<Object> {

	public PrintBuilder(){
		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
		
				@Override
				public Object createOperator(IOpType type) {
//					System.out.println("createOperator: "+type);
					return new StringBuilder("("+type.getName()+")");
				}
	
				@Override
				public Object createOperator(IOpType type, String name, Object bvalue) {
//					System.out.println("createOperator: "+type+" "+name+" "+bvalue);
					return new StringBuilder("@{"+name+"=>"+type+":"+bvalue+"}");
				}

				@Override
				public void connect(IOpType parentType, Object parent, Object child) {
//					System.out.println("connect: "+parentType+" "+parent+" "+child);
					((StringBuilder) parent).append("=>").append(parentType.getName()).append("#").append(child).append("$");
				}

				@Override
				public Object createOperator(IOpType type, List<Object> value) {
//					System.out.println("createOperator: "+type+" "+value);
					return new StringBuilder("{"+type+":"+value+"}");
				}				
				
			}, Type.values());
		
		registerFactory(new AbstractValueBuilder<Object>() {

			@Override
			public Object createValue(ValueType type, String value){
//				System.out.println("createValue: "+type+" -> "+value);
				return new StringBuilder("{"+type+"->"+value+"}");
			}
			
		}, ValueType.values());
	}

}
