package com.gratex.rqlAntlr.conf;

import org.gtx.config.Config;
import org.gtx.config.Lookup;

import java.io.InputStream;
import java.util.concurrent.ConcurrentHashMap;


public class ConfigLoader implements IConfigLoader {
	private static final Config NULL = new Config();
	private static final ConcurrentHashMap<String, Config> loaded = new ConcurrentHashMap<>();
	
	protected InputStream resolveAsResource(String name){
		if(!name.startsWith("/")) name = "/"+name;
		if(!name.endsWith(".config")) name = name+".config";		
		return ConfigLoader.class.getResourceAsStream(name);
	}
	
	protected InputStream resolve(String name){
		return resolveAsResource(name);
	}
	
	protected void release(){
		loaded.clear();
	}
	
	@Override
	public Config load(Class<?> name) {
		return load(name.getName());
	}

	private Config importLookup(String nm){
		if(!nm.contains("."))nm += ".config"; 
		Config tmp = ConfigLoader.this.load(nm);
		if(tmp == null) throw new RuntimeException("Unable to load "+nm);
		return tmp;
	}
	
	@Override
	public Config load(final String name){
		try{
			Config c = loaded.get(name);
			if(c != null) return c == NULL ? null : c;
			
			InputStream is = resolve(name);
			if(is == null) c = NULL; else{
				c = Config.load(is);
				c = c.resolve(new Lookup(){
					@Override
					public Config load(String nm) {
						if(nm.contains("/")){
							return importLookup(nm);
						}else{
							int ind = name.lastIndexOf("/");
							if(ind > 0) return importLookup(name.substring(0, ind+1)+nm);							
							return importLookup(nm);
						}
					}					
				});
			}
			loaded.put(name, c);
			
			return c == NULL ? null : c;
		}catch(Exception exc){
			throw new RuntimeException("Unable to load "+name,exc);
		}
	}	
	
}
