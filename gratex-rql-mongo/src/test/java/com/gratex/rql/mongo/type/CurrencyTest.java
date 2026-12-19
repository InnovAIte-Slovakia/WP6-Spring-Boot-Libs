//package com.gratex.rql.mongo.type;
//
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.Test;
//
//import com.gratex.rql.mongo.Connection;
//import com.gratex.rqlAntlr.mongo.MongoEvaluator;
//
//public class CurrencyTest extends Connection{
//
//	public CurrencyTest(){
//		new TestConfig(); // hack
//	}
//	
//	@Test
//	public void currencyTest() throws Exception{
//		MongoEvaluator e = new MongoEvaluator(testCollection(), "type", null);
//		Object l = e.eval("");
//		Assert.assertNotNull(l);
//	}
//	
//}
