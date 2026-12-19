package com.gratex.rqlAntlr.mongo;

import com.gratex.rqlAntlr.mongo.conf.TypeInfo;
import groovy.sql.GroovyRowResult;
import org.gtx.config.Config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ObjectEvaluator extends AbstractEvaluator {

	public ObjectEvaluator(Config c){
		this.cnf(c);
	}
	
	public Object filter(Object o){
		if(o == null) return null;		
		
		resolveFilters();
		
		TypeInfo ti = root(root != null ? root : o.getClass());
		
		if(o instanceof List<?> l){
            List<Object> r = new ArrayList<>(l.size());
			for(Object tmp : l){
				if(tmp instanceof GroovyRowResult) tmp = new HashMap((GroovyRowResult)tmp);				
				r.add( filter(tmp, ti) );
			}
			
			return getFilterHandler().post(r);
		}
		
		return getFilterHandler().post( filter(o, ti) );
	}
	
}
