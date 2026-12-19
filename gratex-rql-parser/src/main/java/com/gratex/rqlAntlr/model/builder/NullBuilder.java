package com.gratex.rqlAntlr.model.builder;

import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ValueType;

import java.util.List;

public class NullBuilder<T> implements IRqlBuilder<T> {

	@Override
	public T createArray() {
		return null;
	}

	@Override
	public void addArrayValue(T array, Object value) {
	}

	@Override
	public String valueCallback(String value) {
		return value;
	}

	@Override
	public Object createOperator(IRqlContext c, IOpType type) {
		return null;
	}

	@Override
	public void connect(IRqlContext c, IOpType parentType, Object parent, Object child) {
	}

	@Override
	public Object createOperator(IRqlContext c, IOpType type, String name, Object value) {
		return null;
	}

	@Override
	public Object createOperator(IRqlContext c, IOpType type, List<Object> value) {
		return null;
	}

  @Override
  public Object createValue(IOpType t, int index, ValueType type, String value) {
    return null;
  }
}
