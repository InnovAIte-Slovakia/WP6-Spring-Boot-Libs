package com.gratex.rqlAntlr.builder;

import com.gratex.rqlAntlr.builder.impl.ConnectElm;
import com.gratex.rqlAntlr.builder.impl.ListElm;
import com.gratex.rqlAntlr.builder.impl.SimpleElm;
import com.gratex.rqlAntlr.model.Type;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class JavaRql {

	public static IRqlElement eq(String name, Object value) {
		return new SimpleElm(Type.eq, name, value);
	}

	public static IRqlElement ge(String name, Object value) {
		return new SimpleElm(Type.ge, name, value);
	}

	public static IRqlElement ne(String name, Object value) {
		return new SimpleElm(Type.ne, name, value);
	}
	
	public static IRqlElement gt(String name, Object value) {
		return new SimpleElm(Type.gt, name, value);
	}
	
	public static IRqlElement lt(String name, Object value) {
		return new SimpleElm(Type.lt, name, value);
	}
	
	public static IRqlElement le(String name, Object value) {
		return new SimpleElm(Type.le, name, value);
	}

	public static IRqlElement in(String name, Object value) {
		return new SimpleElm(Type.in, name, value);
	}
	
	public static IRqlElement nin(String name, Object value) {
		return new SimpleElm(Type.nin, name, value);
	}
	
	public static IRqlElement like(String name, Object value) {
		return new SimpleElm(Type.like, name, value);
	}

	public static IRqlElement rlike(String name, Object value) {
		return new SimpleElm(Type.rlike, name, value);
	}
	
	public static IRqlElement one() {
		return new ConnectElm(Type.one);
	}
	
	public static IRqlElement first() {
		return new ConnectElm(Type.first);
	}
	
	public static IRqlElement elemMatch(String name, IRqlElement value) {
		return new ConnectElm(Type.elemMatch, name, value);
	}
	
	public static IRqlElement size(String name, int value) {
		return new ConnectElm(Type.size, name, value);
	}
	
	public static IRqlElement select(String... values) {
		return new ConnectElm(Type.select, Arrays.asList(values));
	}

	public static IRqlElement lookup(String values) {
		return new ConnectElm(Type.lookup, Collections.singletonList(values));
	}

	public static IRqlElement select(List<String> values) {
		return new ConnectElm(Type.select, values);
	}
	
	public static IRqlElement sort(String... values) {
		return new ConnectElm(Type.sort, Arrays.asList(values));
	}
	
	public static IRqlElement sort(List<String> values) {
		return new ConnectElm(Type.sort, values);
	}
	
	public static IRqlElement exists(String name, boolean value) {
		return new ConnectElm(Type.exists, name, value);
	}
	
	public static IRqlElement exists(String name) {
		return new ConnectElm(Type.exists, name);
	}
	
	public static IRqlElementList and(Object... elms) {
		ListElm e = new ListElm("&");
		for(Object t : elms) {
			e.add(t);
		}
		return e;
	}

	public static IRqlElementList andOp(List<?> elms) {
		ListElm e = new ListElm("&");
		for(Object t : elms) {
			e.add(t);
		}
		return e;
	}

	public static IRqlElementList or(Object... elms) {
		ListElm e = new ListElm("|");
		for(Object t : elms) {
			e.add(t);
		}
		return e;
	}

	public static IRqlElementList orOp(List<?> elms) {
		ListElm e = new ListElm("|");
		for(Object t : elms) {
			e.add(t);
		}
		return e;
	}
	
}
