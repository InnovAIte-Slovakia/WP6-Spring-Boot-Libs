package com.gratex.rqlAntlr.model.builder;

import java.util.ArrayList;
import java.util.List;

public class ListRqlBuilder<T> extends RqlBuilder<List<T>> {

	public ListRqlBuilder() {
		super();
	}

	public ListRqlBuilder(boolean urlDecode) {
		super(urlDecode);
	}

	@Override
	public List<T> createArray() {
		return new ArrayList<>();
	}

	@Override @SuppressWarnings("unchecked")
	public void addArrayValue(List<T> array, Object value) {
		array.add((T)value);
	}
	
}
