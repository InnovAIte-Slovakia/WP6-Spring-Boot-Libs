package com.gratex.rqlAntlr.conf;

import org.gtx.config.Config;

public interface IConfigLoader {

	Config load(String name);
	
	Config load(Class<?> name);
	
}
