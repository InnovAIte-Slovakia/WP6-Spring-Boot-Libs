package com.gratex.rqlAntlr.cntx;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.Type;
import com.gratex.rqlAntlr.model.builder.AbstractOperatorBuilder;
import com.gratex.rqlAntlr.model.builder.IRqlContext;
import com.gratex.rqlAntlr.model.builder.ListRqlBuilder;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class CtxAfterTest extends ListRqlBuilder<Object>{
	
	public CtxAfterTest(){
		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type) {
				return null;
			}
		}, Type.and);
		
		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IRqlContext c, IOpType type, String name, Object value) {
				return null;
			}			
		}, Type.eq);
		
		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IRqlContext c, IOpType type, String name, Object value) {
				return c.isAfter(Type.eq);
			}			
		}, Type.ne);
	}
	
	@Test
	public void test01(){
		Assertions.assertTrue((Boolean)new Rql("a=1&b<>2").traverse(this));
	}
	
	@Test
	public void test02(){
		Assertions.assertFalse((Boolean)new Rql("b<>2&a=1").traverse(this));
	}
	
	@Test
	public void test03(){
		Assertions.assertFalse((Boolean)new Rql("b<>2").traverse(this));
	}
	
	@Test
	public void test04(){
		Assertions.assertTrue((Boolean)new Rql("(a=1|a=2)&b<>2").traverse(this));
	}
	
	@Test
	public void test05(){
		Assertions.assertFalse((Boolean)new Rql("b<>2&(a=1|a=2)").traverse(this));
	}
	
	@Test
	public void test06(){
		Assertions.assertTrue((Boolean)new Rql("and(eq(a,1),eq(a,1))&b<>2").traverse(this));
	}
	
	@Test
	public void test07(){
		Assertions.assertFalse((Boolean)new Rql("b<>2&and(eq(a,1),eq(a,1))").traverse(this));
	}
}
