package com.gratex.rqlAntlr.mongo.json;

import groovy.json.JsonBuilder;

public class JsonView {

	final Object o;
	final boolean pretty;
	
	public JsonView(Object o){
		this(o, true);
	}
	
	public JsonView(Object o, boolean pretty) {
		this.o = o;
		this.pretty = pretty;
	}

	private String out = null;
	
	@Override
	public String toString() {
		if(out == null){
			JsonBuilder b = new JsonBuilder(o);
			out = pretty ? b.toPrettyString() : b.toString();			
		}
		return out;
	}
	
}
