//package com.gratex.rql.mongo.type;
//
//import org.gtx.config.Path;
//
//import com.gratex.rqlAntlr.mongo.AbstractFilter;
//import com.gratex.rqlAntlr.mongo.conf.TypeInfo;
//import com.mongodb.DBObject;
//
//public class CurrencyResolver extends AbstractFilter{
//
//	@Override
//	public Object apply(Path p, TypeInfo i, Object o, boolean x) {
//		Class<?> c = i.typeClass();
//		if(com.gratex.rql.mongo.type.Currency.class.equals(c)){
//			if(o instanceof DBObject){
//				DBObject dbo = (DBObject)o;
//				return dbo.get("value")+" "+dbo.get("currency");
//			}else{
////				System.out.println(c+" "+o);
//			}
//		}
//		return o;
//	}
//
//}
