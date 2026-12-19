package com.gratex.rqlAntlr.mongo;

import com.gratex.rqlAntlr.mongo.conf.TypeInfo;
import com.mongodb.DBObject;

import org.gtx.config.Path;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AbstractFilter implements Filter{

	@Override
	public boolean isConfig(){ return true; }
	
	@Override
	public boolean apply(Path p, TypeInfo i, Map<String, Object> parentStructure, Object cp, String k, FilterMode mode) {
		return false;
	}

	@Override
	public boolean apply(Path p, TypeInfo i, List<Object> parentStructure, Object cp, int k, FilterMode mode) {
		return false;
	}

	@Override
	public Object apply(Path p, TypeInfo i, Object o, FilterMode mode) {
		return o;
	}

	public Map<String, Object> asMap(Object o){
		if(o instanceof DBObject db){
            Map m = new LinkedHashMap<>();
			for(String k : db.keySet())m.put(k, db.get(k));
			return m;
		}
		if(o instanceof Map) return (Map)o;		
		return null;
	}

	@Override
	public Object post(Object o) {
		return o;
	}
	
}
