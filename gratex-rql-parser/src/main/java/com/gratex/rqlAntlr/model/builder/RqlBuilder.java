package com.gratex.rqlAntlr.model.builder;

import com.gratex.rqlAntlr.RqlException;
import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ValueType;
import com.gratex.rqlAntlr.spring.RqlWebMvcConfigurationSupport;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class RqlBuilder<ArrayType> extends AbstractValueBuilder<Object> implements IRqlBuilder<ArrayType> {

	protected final Map<IOpType, IOperatorBuilder<?, ?>> operators = new HashMap<>();
	
	protected final Map<ValueType, IValueBuilder<?>> convertors = new HashMap<>();
	
	protected final boolean urlDecode;
	
	public RqlBuilder() {
		this(false);
	}
	
	public RqlBuilder(boolean urlDecode) {
		this.urlDecode = urlDecode;
	}

	public void registerFactory(IOperatorBuilder<?, ?> builder, IOpType... types) {
		for(IOpType t : types) {
			if(operators.put(t, builder) != null) {
				throw new RqlException(t + " " + builder).errorCode("undefinedFactory");
			}
		}
	}

	public void registerFactory(IValueBuilder<?> builder, ValueType... types) {
		for(ValueType t : types) {
			if(convertors.put(t, builder) != null) {
				throw new RqlException(t + " " + builder).errorCode("undefinedFactory");
			}
		}
	}

	// --------------------------------------------------------------------------------------------------------------------------

	@Override
	public Object createOperator(IRqlContext c, IOpType type) {
		IOperatorBuilder<?, ?> b = operators.get(type);
		if(b == null) {
			throw new RqlException("Undefined factory for " + type).errorCode("undefinedFactory");
		}
		return b.createOperator(c, type);
	}

	@Override
	public Object createOperator(IRqlContext c, IOpType type, String name, Object bvalue) {
		IOperatorBuilder<?, ?> b = operators.get(type);
		if(b == null) {
			throw new RqlException("Undefined factory for " + type).errorCode("undefinedFactory");
		}
		return b.createOperator(c, type, name, bvalue);
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void connect(IRqlContext c, IOpType parentType, Object parent, Object child) {
		IOperatorBuilder<Object, Object> b = (IOperatorBuilder) operators.get(parentType);
		if(b == null) {
			throw new RqlException("Undefined factory for " + parentType).errorCode("undefinedFactory");
		}
		b.connect(c, parentType, parent, child);
	}
	
	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public Object createOperator(IRqlContext c, IOpType type, List<Object> value) {
		IOperatorBuilder b = operators.get(type);
		if(b == null) {
			throw new RqlException("Undefined factory for " + type).errorCode("undefinedFactory");
		}
		return b.createOperator(c, type, value);
	}
		
	// ---------------------------------------------------------------------------------------------------------------------------
	
	protected String urlDecode(String value){
		if(urlDecode && value != null){
			try { value = org.springframework.web.util.UriUtils.decode(value, "UTF-8");
			} catch (Exception e) { throw new RqlException(e).errorCode("urlDecode"); }
		}
		return value;
	}

	@Override
	public String valueCallback(String value) {
		if("currentUser".equals(value)){
			return RqlWebMvcConfigurationSupport.SUPPORT().currentUser(null);
		}
		throw new RqlException("Invalid function " + value).httpStatus(400);
	}

	@Override
  public Object createValue(ValueType type, String value) {
    return value;
  }

  @Override
	public Object createValue(IOpType t,int index, ValueType type, String value) {
		value = urlDecode(value);
		IValueBuilder<?> b = convertors.get(type);
		if(b != null) {
			return b.createValue(t, index, type, value);
		}
		return super.createValue(t, index, type, value);
	}
	
	@Override
	public ArrayType createArray() {
		throw new UnsupportedOperationException();
	}

	@Override
	public void addArrayValue(ArrayType array, Object value) {
		throw new UnsupportedOperationException();
	}
	
}
