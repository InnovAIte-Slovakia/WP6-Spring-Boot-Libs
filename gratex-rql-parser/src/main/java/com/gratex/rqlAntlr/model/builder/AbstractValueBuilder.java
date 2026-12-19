package com.gratex.rqlAntlr.model.builder;

import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ValueType;

public abstract class AbstractValueBuilder<T> implements IValueBuilder<T> {

  public abstract T createValue(ValueType type, String value);

  @Override
  public T createValue(IOpType t, int index, ValueType type, String value) {
    if(t.fieldIndex() == null) {
		return (T)value;
	}
    for(int i : t.fieldIndex()) {
		if(i == index) {
			return (T)value;
		}
	}
    return createValue(type, value);
  }
}
