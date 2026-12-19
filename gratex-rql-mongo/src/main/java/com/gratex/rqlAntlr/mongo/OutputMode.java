package com.gratex.rqlAntlr.mongo;

import com.gratex.rqlAntlr.mongo.conf.TypeInfo;
import org.gtx.config.Path;

public interface OutputMode{

	Object convert(Path p, TypeInfo i, Object v);
	
}
