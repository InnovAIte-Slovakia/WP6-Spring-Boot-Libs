package com.gratex.rqlAntlr.mongo;

import com.gratex.rqlAntlr.mongo.conf.TypeInfo;

import org.gtx.config.Path;

import java.util.List;
import java.util.Map;

public class CustomFilter extends NoConfigFilter{

	public boolean doApply(Path p, TypeInfo i, Map<String, Object> parentStructure, Object cp, String k, FilterMode mode){
		return super.apply(p, i, parentStructure, cp, k, mode);
	}
	
	@Override
	public boolean apply(Path p, TypeInfo i, Map<String, Object> parentStructure, Object cp, String k, FilterMode mode) {
		if(p.elements().isEmpty()) return doApply(p, i, parentStructure, cp, k, mode);
		return super.apply(p, i, parentStructure, cp, k, mode);
	}

	public boolean doApply(Path p, TypeInfo i, List<Object> parentStructure, Object cp, int k, FilterMode mode) {
		return super.apply(p, i, parentStructure, cp, k, mode);
	}
	
	@Override
	public boolean apply(Path p, TypeInfo i, List<Object> parentStructure, Object cp, int k, FilterMode mode) {
		if(p.elements().isEmpty()) doApply(p, i, parentStructure, cp, k, mode);
		return super.apply(p, i, parentStructure, cp, k, mode);
	}

	public Object doApply(Path p, TypeInfo i, Object o, FilterMode mode) {
		return filter (asMap(o));
	}
	
	@Override
	public Object apply(Path p, TypeInfo i, Object o, FilterMode mode) {
		if(p.elements().isEmpty()) return doApply(p, i, o, mode);
		return super.apply(p, i, o, mode);
	}

	public Map<String,Object> filter (Map<String,Object> item) {
		return item;
	}
	
}
