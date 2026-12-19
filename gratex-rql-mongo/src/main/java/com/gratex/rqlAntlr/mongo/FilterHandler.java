package com.gratex.rqlAntlr.mongo;

import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.mongo.conf.TypeInfo;

import org.gtx.config.Config;
import org.gtx.config.Path;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FilterHandler{
	
	private final List<Filter> filters = new ArrayList<>();
	public final void add(Filter f){ filters.add(f); }
	
	public final boolean apply(TypeInfo i, Map<String, Object> m, Config c, Path p, String k, FilterMode mode) {
		boolean b = false;
		if(c != null && p != null){
			Object cp = c.get(p);
			for(Filter f : filters){
				if(cp == null && f.isConfig() ) continue;
				if(f.apply(p, i, m, cp, k, mode)) b = true;
			}
		}
		return b;
	}
	
	public final boolean apply(TypeInfo i, List<Object> m, Config c, Path p, int k, FilterMode mode) {
		boolean b = false;
		if(c != null && p != null){
			Object cp = c.get(p);
			for(Filter f : filters){
				if(cp == null && f.isConfig() ) continue;
				if(f.apply(p, i, m, cp, k, mode)) b = true;
			}
		}
		return b;
	}

	
	public Object apply(Path p, TypeInfo i, Object o, FilterMode mode) {
		for(Filter f : filters) if(i != null || !f.isConfig() ) 
			o = f.apply(p, i, o, mode);	
		return o;
	}
	
	public ICustomHandler unApply(IOpType type, TypeInfo i, String name){
		return unApply(type, i, name, name);
	}

	public ICustomHandler unApply(IOpType type, TypeInfo i, String name, String baseName){
		return null;
	}

	public List<Filter> getFilters() {
		return filters;
	}
	
	public Object post(Object o){
		for(Filter f : filters) o = f.post(o);
		return o;
	}
	
}
