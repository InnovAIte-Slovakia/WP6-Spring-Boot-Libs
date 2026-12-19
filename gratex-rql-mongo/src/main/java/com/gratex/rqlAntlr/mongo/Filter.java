package com.gratex.rqlAntlr.mongo;

import com.gratex.rqlAntlr.mongo.conf.TypeInfo;
import org.gtx.config.Path;

import java.util.List;
import java.util.Map;

/** Config/Path moze bit null */
public interface Filter {
	
	boolean isConfig();
	
	boolean apply(Path p, TypeInfo i, Map<String, Object> parentStructure, Object cp, String k, FilterMode mode);
	
	boolean apply(Path p, TypeInfo i, List<Object> parentStructure, Object cp, int k, FilterMode mode);
	
	Object apply(Path p, TypeInfo i, Object o, FilterMode mode);

    /** post filter is mid filter */
    Object post(Object o);
	
}
