package com.gratex.rqlAntlr.xtest;

import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ValueType;
import com.gratex.rqlAntlr.model.builder.AbstractOperatorBuilder;
import com.gratex.rqlAntlr.model.builder.ListRqlBuilder;
import com.gratex.rqlAntlr.xtest.commands.IToValue;
import com.gratex.rqlAntlr.xtest.commands.XSelect;
import com.gratex.rqlAntlr.xtest.commands.XTransform;
import com.gratex.rqlAntlr.xtest.commands.XValue;

import java.util.List;

public class XBuilder extends ListRqlBuilder<Object>{

	public XBuilder(){
		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type, List<Object> value) {
				Object o = value.get(1);
				if(!(o instanceof IToValue)) {
					o = new XValue(o.toString());
				}
				return new XTransform(value.get(0).toString(), (IToValue)o);
			}			
		}, XType.xTransform);
		
		registerFactory(new AbstractOperatorBuilder<XSelect, Object>() {
			@Override
			public XSelect createOperator(IOpType type, String name, Object value) {
				return new XSelect(name);
			}			
		}, XType.xSelect);

    registerFactory(new AbstractOperatorBuilder<String, Object>() {

      @Override
	public String createOperator(IOpType type, String name, Object value) {
        return type.getName()+"("+name+","+value+")";
      }

      @Override
	public String createOperator(IOpType type, List<Object> value) {
        return type.getName()+value;
      }
    }, XType.nea, XType.neb);
	}

  @Override
  public Object createValue(ValueType type, String value) {
    return type+":"+value;
  }
}
