package com.gratex.rqlAntlr.xtest;

import com.gratex.rqlAntlr.model.IOpType;

import java.util.Arrays;
import java.util.List;

public enum XType implements IOpType{
	and(0, N, false, false, new Integer[0]), or(0, N, false, false, new Integer[0]),
	
	xSelect(1, 1, true, true, new Integer[0]),
	xTransform(0, N, false, true, new Integer[0]),
	
	eqex(2, 3, false, true, new Integer[0]),

  nea(2, 2, false, true, new Integer[]{0}),
  neb(2, 2, true, true, new Integer[]{0});

	final int min;
	final int max;
	final boolean comparator;
	final boolean connect;
	
	XType(int min, int max, boolean comparator, boolean connect, Integer[] fi) {
		this.min = min;
		this.max = max;
		this.comparator = comparator;
		this.connect = connect;
    this.fi = fi;
	}

	@Override
	public int getMinArgs() { return min; }

	@Override
	public int getMaxArgs() { return max; }

	@Override
	public boolean isComparator() { return comparator; }

	@Override
	public boolean isConnect() { return connect; }

  final Integer[] fi;


	@Override
	public List<Integer> fieldIndex() { return Arrays.asList(fi); }

  @Override
	public String getName() { return name(); }
	
	public static XType get(String name) {
		for (XType t : values()) {
			if (t.name().equals(name)) {
				return t;
			}
		}
		throw new RuntimeException("wrong " + name);
	}



//	@Override
//	public boolean isDefault() {
//		return true;
//	}
	
}
