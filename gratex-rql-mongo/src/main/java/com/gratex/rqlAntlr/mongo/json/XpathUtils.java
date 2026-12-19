package com.gratex.rqlAntlr.mongo.json;

import groovy.lang.GroovyObjectSupport;
import org.apache.commons.jxpath.JXPathContext;

public class XpathUtils extends GroovyObjectSupport{

	protected final Object self;
//	private transient MetaClass metaClass;
	
	public XpathUtils(Object self) {
		this.self = self;
//		metaClass = InvokerHelper.getMetaClass(self.getClass());
	}

	public Object select(String xpath){
		return select(self, xpath);
	}
	
	public Object select(Object o, String xpath){
		return JXPathContext.newContext(o).getValue(xpath);
	}
	
//	public String json(){
//		return json(self);
//	}
//	
//	public String json(Object o){
//		return new JsonBuilder(o).toString();
//	}
//	
//	// ---------------------------------------------
//	
//	public Object methodMissing(String name, Object args) {
//		return metaClass.invokeMethod(self, name, args);
//	}
//	
//	public Object propertyMissing(String name) { 
//		return metaClass.getProperty(self, name);
//	}
	
}
