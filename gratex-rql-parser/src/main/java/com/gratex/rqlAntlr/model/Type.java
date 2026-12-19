package com.gratex.rqlAntlr.model;

import com.gratex.rqlAntlr.RqlException;

import java.util.Collections;
import java.util.List;

public enum Type implements IOpType{
	
	eq("eq", true),
	ne("ne", true),
	lt("lt", true),
	gt("gt", true),
	le("le", true),
	ge("ge", true),
	
	in("in", true),
	nin("nin", true),

	or("or"),
	and("and"),
	
	select("select"),
	limit("limit", 1, 2, true),

	like("like", true),
	rlike("rlike", 2, 3, true),
	flike("flike", true),

	contains("contains", true),
	startsWith("startsWith", true),

    text("text", 1, 1, true),

	one("one", 0, 0, false),

	distinct("distinct", 0, 1, true),

	first("first", 0, 0, false),
	
	elemMatch("elemMatch", 2, 2, true),
	not("not", 1, 1, true),
    lookup("lookup", 1, 4, true),

	exists("exists", 1, 2, true),
	size("size", 2, true),
	
//	aggregate("aggregate"), // to iste vie select:  select(departmentId)&sum(sales)
	sum("sum", 1, 2, true),
	max("max", 1, 2, true),
	min("min", 1, 2, true),
	count("count", 0, 1, true),
	
	sort("sort"),

    filter("filter");
	
//	like("like", 2, 3, true)
//	startsWith("startsWith", 2, 3, true),
//	endsWith("endsWith", 2, 3, true),
//	contains("contains", 2, 3, true), 
	
//	sum("sum", false),
//	max("max", false),
//	min("min", false),
//	count("count", false),
	
//	sort("sort"),
//	select("select"),
//	aggregate("aggregate"),
//	distinct("distinct", 0),
//	limit("limit", 2, true)
	
//	bug("bug");
	
	
//	public static final int N = -1;

	
	private final String name;
	@Override
	public String getName() { return name; }


	private final int minArgs;
	@Override
	public int getMinArgs() { return minArgs; }

	
	private final int maxArgs;
	@Override
	public int getMaxArgs() { return maxArgs; }

	
	private final boolean comparator;
	@Override
	public boolean isComparator() { return comparator; }

	
	private final boolean connect;
	@Override
	public boolean isConnect() { return connect; }

  @Override
  public List<Integer> fieldIndex() { return Collections.emptyList(); }

  Type(String name) {
		this(name, N);
	}

	Type(String name, int count) {
		this.connect = this.comparator = false;
		this.name = name;
		this.minArgs = this.maxArgs = count;
	}

	Type(String name, boolean comparator) {
		this.connect = false;
		this.comparator = true;
		this.name = name;
		this.maxArgs = this.minArgs = comparator ? 2 : 1;
	}

	Type(String name, int fields, boolean connect) {
		this.connect = connect;
		this.comparator = false;
		this.name = name;
		this.minArgs = this.maxArgs = fields;
	}

	Type(String name, int min, int max, boolean connect) {
		this.connect = connect;
		this.comparator = false;
		this.name = name;
		this.minArgs = min;
		this.maxArgs = max;
	}

	public static Type get(String name) {
		for (Type t : values()) {
			if (t.name.equals(name)) {
				return t;
			}
		}
		throw new RqlException("Wrong: " + name).errorCode("argumentError");
	}



//	@Override
//	public boolean isDefault() {
//		return true;
//	}
	
}
