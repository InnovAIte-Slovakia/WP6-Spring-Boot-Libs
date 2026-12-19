package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.model.IOpType;

import java.util.Collections;
import java.util.List;

public enum XType implements IOpType{
	xAnd(2,N, false, true),
	xOr(2,N, false, true),
	
	xNot(1,1, false, true),

	xfLike(2, 2, true, true),
	xrLike(2, 2, true, true),
	xLike(2, 3, false, true),

	xIn(2, 2, true, true),
	xNin(2, 2, true, true),
	
	xEq(2, 2, true, true),
	xNe(2, 2, true, true),
	
	xLt(2, 2, true, true),
	xLe(2, 2, true, true),
	xGt(2, 2, true, true),
	xGe(2, 2, true, true),
	
	xNull(1, 2, false, true),
	
	xExclude(1, N, false, true),
	
	xSort(1, N, false, true),

    xListSort(2, N, false, true),
    xListFilter(2, 2, false, true),

    xGroup(1, N, false, true),

	xElemMatch(2, 2, false, true),
	xExtract(1, N, false, true),

	xSelect(1, N, false, true),
	
	now(0, 0, false, true),
	today(0, 0, false, true),
	toDate(1, 2, false, true),
	
	asList(0, 1, false, true),
	
//	/** principal name */
	currentUser(0, 1, false, true),
	
//	xArray(1, 1, true, true),
//	xValue(1, 1, true, true),
	xList(N, N, false, true),
//	xPair(2, 2, false, true),
	xMap(N, N, false, true);

//	xGroovy(1, 1, false, true);
//	xApply(N, N, false, true)
	
	
	final int min;
	final int max;
	final boolean comparator;
	final boolean connect;
	
	XType(int min, int max, boolean comparator, boolean connect) {
		this.min = min;
		this.max = max;
		this.comparator = comparator;
		this.connect = connect;
	}

	@Override
	public int getMinArgs() { return min; }

	@Override
	public int getMaxArgs() { return max; }

	@Override
	public boolean isComparator() { return comparator; }

	@Override
	public boolean isConnect() { return connect; }

  @Override
  public List<Integer> fieldIndex() { return Collections.emptyList(); }

  @Override
	public String getName() { return name(); }



	public static XType get(String name) {
		for (XType t : values()) {
			if (t.name().equals(name)) {
				return t;
			}
		}
		return null;
	}
	
//	@Override
//	public boolean isDefault() {
//		return true;
//	}
	
}
