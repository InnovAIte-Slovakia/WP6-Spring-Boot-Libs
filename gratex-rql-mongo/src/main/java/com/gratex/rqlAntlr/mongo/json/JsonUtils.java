package com.gratex.rqlAntlr.mongo.json;

import groovy.json.JsonBuilder;

public class JsonUtils extends XpathUtils {

//	private final Object self;
//	private transient MetaClass metaClass;
	
	public JsonUtils(Object self) {
		super(self);		
//		metaClass = InvokerHelper.getMetaClass(self.getClass());
	}

//	public Object xPath(String xpath){
//		return xPath(self, xpath);
//	}
//	
//	public Object xPath(Object o, String xpath){
//		return JXPathContext.newContext(o).getValue(xpath);
//	}
	
	public String print(){
		return print(self);
	}
	
	public String print(String xpath){
		return print( select(xpath) );
	}
	
	public String print(Object o){
		return new JsonBuilder(o).toString();
	}
	
	public String print(Object o, String xpath){
		return new JsonBuilder(select(o, xpath)).toString();
	}
	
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
