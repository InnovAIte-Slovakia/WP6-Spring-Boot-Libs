package com.gratex.rqlAntlr;

import com.gratex.rqlAntlr.match.RqlMatcher;
import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.builder.AbstractOperatorBuilder;
import com.gratex.rqlAntlr.model.builder.IRqlContext;
import com.gratex.rqlAntlr.printBuilder.PrintBuilder;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

public class DynamicTest {
	
	class MyType implements IOpType{
		final String name;
		MyType(String nm){ this.name = nm; }
		
		@Override
		public String getName() { return name; }

		@Override
		public int getMinArgs() { return 0; }

		@Override
		public int getMaxArgs() { return N; }

		@Override
		public boolean isComparator() { return false; }

		@Override
		public boolean isConnect() { return true; }

		@Override
		public int hashCode() {
			return name.hashCode();
		}

		@Override
		public List<Integer> fieldIndex() { return Collections.emptyList(); }

    @Override
		public boolean equals(Object obj) {
			if(!(obj instanceof MyType t)) {
				return false;
			}
        return t.name.equals(name);
		}
		
	}
	
	@Test public void test01(){
		Rql rql = new Rql("some(a,b)"){
			@Override public IOpType get(String name){
				return new MyType(name);
			}
		};
		
		ITraverse t = rql.parse();

		Assertions.assertTrue(new RqlMatcher("*").build().match(t));
		Assertions.assertTrue(new RqlMatcher("some(*)").build().match(t));
		Assertions.assertTrue(new RqlMatcher("some(a,b)").build().match(t));

		Assertions.assertFalse(new RqlMatcher("some(a)").build().match(t));
		
		PrintBuilder b = new PrintBuilder();
		b.registerFactory(new AbstractOperatorBuilder<Object, Object>(){
			@Override
			public Object createOperator(IOpType type, List<Object> value) {
				return type.getName()+"=>"+value;
			}
		}, new MyType("some"));

		Assertions.assertEquals("some=>[a, b]",  t.traverse(b));
		
	}
	
	@Test public void test02(){
		Rql rql = new Rql("eq(x,y)&some(a,b)"){
			@Override public IOpType get(String name){
				if("some".equals(name)) {
					return new MyType(name);
				}
				return super.get(name);				
			}
		};
		
		ITraverse t = rql.parse();

		Assertions.assertTrue(new RqlMatcher("*").build().match(t));
		Assertions.assertTrue(new RqlMatcher("eq(x,y)&some(*)").build().match(t));
		Assertions.assertTrue(new RqlMatcher("eq(x,y)&some(a,b)").build().match(t));

		Assertions.assertFalse(new RqlMatcher("eq(x,y)").build().match(t));
		Assertions.assertFalse(new RqlMatcher("eq(x,y)&some(a)").build().match(t));
		
		final StringBuilder sb = new StringBuilder();
		
		PrintBuilder b = new PrintBuilder(){
			@Override public Object createOperator(IRqlContext c, IOpType type, String name, Object bvalue) {
				sb.append("<").append(type.getName()).append(">");
				return super.createOperator(c, type, name, bvalue);
			}			
			@Override public Object createOperator(IRqlContext c, IOpType type, List<Object> value) {
			// operators.get(some) - lookup ci existuje builder
				sb.append(">").append(type.getName()).append("<");
				return super.createOperator(c, type, value);
			}			
		};
		b.registerFactory(new AbstractOperatorBuilder<Object, Object>(){ // ak override-nes ten builder nemusis pridavat factory
			@Override
			public Object createOperator(IOpType type, List<Object> value) {
				return type.getName()+"=>"+value;
			}
		}, new MyType("some"));

		Assertions.assertEquals("(and)=>and#@{x=>eq:y}$=>and#some=>[a, b]$", t.traverse(b).toString() );
		Assertions.assertEquals("<eq>>some<", sb.toString());
		
	}

    @Test public void test03(){
        Rql rql = new Rql("text(abc)");
        ITraverse t = rql.parse();

        PrintBuilder b = new PrintBuilder();
		Assertions.assertEquals("{text:[abc]}", t.traverse(b).toString());
    }

}
