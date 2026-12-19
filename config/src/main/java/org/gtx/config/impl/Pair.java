package org.gtx.config.impl;

public class Pair {
	
	private Object a = null;
	private Object b = null;
	
	public Pair(Object a) {
		this.a = a;
	}
	
	public Object a() { return a; }
	
	public Object b() { return b; }
	public void set(Object b) { this.b = b; }
		
}
