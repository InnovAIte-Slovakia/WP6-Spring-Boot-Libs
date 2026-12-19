package org.gtx.config.impl;

import java.util.*;

public class PairArray {

	private final List<Pair> v = new ArrayList<>();
	public void add(Pair p){ v.add(p); }
	
	private boolean empty = false;
	public void empty(){ empty = true; }
	
	public Object value(){
		if(empty) return Collections.emptyMap();
		if(v.isEmpty()) return Collections.emptyList();
		
		boolean map = v.get(0).b() != null;
		if(map){
			Map<Object, Object> m = new LinkedHashMap<>(v.size());
			for(Pair p : v){
				if(p.b() == null) throw new RuntimeException();
				m.put(p.a(), p.b());
			}
			return m;
		}else{
			List<Object> l = new ArrayList<>(v.size());
			for(Pair p : v){
				if(p.b() != null) throw new RuntimeException();
				l.add(p.a());
			}
			return l;
		}
		
	}
	
}
