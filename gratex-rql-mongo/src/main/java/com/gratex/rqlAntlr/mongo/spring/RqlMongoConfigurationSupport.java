package com.gratex.rqlAntlr.mongo.spring;

import com.fasterxml.jackson.databind.JavaType;
import com.gratex.rqlAntlr.conf.ConfigLoader;
import com.gratex.rqlAntlr.conf.IConfigLoader;
import com.gratex.rqlAntlr.model.Type;
import com.gratex.rqlAntlr.mongo.*;
import com.gratex.rqlAntlr.mongo.conf.ITypeNameScanner;
import com.gratex.rqlAntlr.mongo.conf.TypeInfo;
import com.gratex.rqlAntlr.spring.RqlWebMvcConfigurationSupport;
import com.gratex.rqlAntlr.xpath.IDateHandler;
import org.bson.Document;
import org.gtx.config.Config;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;

import java.util.List;

public class RqlMongoConfigurationSupport extends RqlWebMvcConfigurationSupport{
	private static volatile RqlMongoConfigurationSupport support; 
	public static RqlMongoConfigurationSupport SUPPORT(){
		if(support == null) support = new RqlMongoConfigurationSupport();
		return support;
	}

  private static void SUPPORT(RqlMongoConfigurationSupport s){ support = s; }

	public RqlMongoConfigurationSupport() { SUPPORT(this); }
	
	public boolean hasFuzzy(){
		return false;
	}
	
	public FilterHandler getFilterHandler(){
		return null;
	}
	
	public ITypeNameScanner getTypeNameScanner(){
		return null;
	}
	
	protected static IConfigLoader configLoader = null; 
	
	public static void setConfigLoader(IConfigLoader l){
		configLoader = l;
	}
	
	public IConfigLoader getConfigLoader(){
		if(configLoader != null) return configLoader;
		return new ConfigLoader();
	}

	public Document onRlike(Type t, TypeInfo ti, Document obj, MongoBuilderValidator mbv){
		return obj;
	}

	@Override
	protected void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
		super.addArgumentResolvers(argumentResolvers);
		argumentResolvers.add(new RequestArrumentResolver()); // rqlArgumentResolver
	}

	public String regexStart(){
		return "";
	}

	public String regexEnd(){
		return "";
	}
	
	public ObjectEvaluator objectEvaluator(Config c){
		return new ObjectEvaluator(c);
	}
	
//	/** global default offset value
//	 * -1 no default limit  */
//	public int offset(Class<?> domainRoot){
//		return -1;
//	}
//	
//	/** override user offset input */
//	public int offset(Class<?> domainRoot, int act){ 
//		return act; 
//	}	
	
//	@Value("${rql.limit:100}")
	protected int rqlLim = 100;
	
	/** global default limit value 
	 * -1 no default limit */
	public int limit(){
		return rqlLim;
	}
	
//	@Value("${rql.max.limit:500}")
	protected int rqlMaxLim = 500;
	
	/** global default limit value 
	 * -1 no default limit */
	public int maxLimit(){
		return rqlMaxLim;
	}

	public Filter getFilter(String string) {
		return null;
	}
	
	protected boolean count = false;
	
	public boolean hasToken(String token){
		return false;
	}

	public boolean count(){
		return count;
	}
	
	public boolean jdbc(){
		return false;
	}
	
//	/** override user limit input */
//	public int limit(Class<?> domainRoot, int act){
//		return act;
//	}

	public JavaType getPropertyType(Class<?> rootClass, String path){
		return null;
	}

	public MongoBuilder createMongoBuilder(TypeInfo i, FilterHandler fh, IDateHandler dh){
		return new MongoBuilder(i, fh, dh);
	}
	
}
