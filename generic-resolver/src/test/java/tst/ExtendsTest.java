package tst;

import gtx.generic.resolver.ReflectClass;

public class ExtendsTest extends SimpleTest{

	public ExtendsGeneric<Long, String> eg;
	
	@Override
	protected ReflectClass sg() throws Exception{
		return new ReflectClass(ExtendsTest.class).field("eg").type().superclass();
	}
	
}
