package tst;

import gtx.generic.resolver.ReflectClass;
import gtx.generic.resolver.ReflectMethod;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SimpleTest {

	public SimpleGeneric<String> sg;
	
	protected ReflectClass sg() throws Exception{
		return new ReflectClass(SimpleTest.class).field("sg").type();
	}
	
	@Test public void filedType2() throws Exception{
		ReflectClass res = sg().field("abc").type();
		assertEquals(res.raw(), SimpleGeneric.class);
		
		assertEquals(res.generics().length, 1);
		ReflectClass t = res.generics()[0];
		assertEquals(t.raw(), List.class);
		
		assertEquals(t.generics().length, 1);
		ReflectClass v = t.generics()[0];
		assertEquals(v.raw(), String.class);
	}
	
	@Test public void filedType() throws Exception{
		ReflectClass res = sg().field("i").type();
		assertEquals(res.raw(), Integer.TYPE);
	}
	
	@Test public void filedT() throws Exception{
		ReflectClass res = sg().field("fld").type();
		assertEquals(res.raw(),String.class);
	}
	
	@Test public void filedList() throws Exception{
		ReflectClass res = sg().field("lst").type();
        assertEquals(res.raw(), List.class);
		assertEquals(res.generics().length, 1);
		assertEquals(String.class, res.generics()[0].raw());
	}
	
	@Test public void methodType() throws Exception{
		ReflectClass res = sg().method("get", 0).returnType();
		assertEquals(res.raw(),String.class);
	}
	
	@Test public void methodTypeT() throws Exception{
		ReflectClass res = sg().method("list", 0).returnType();
		assertEquals(res.raw(),List.class);
		assertEquals(res.generics().length, 1);
		assertEquals(String.class, res.generics()[0].raw());
	}
	
	@Test public void methodArgType() throws Exception{
		ReflectMethod res = sg().method("smpl", 1);
		assertEquals(res.returnType().raw(),Void.TYPE);
		assertEquals(res.parameters().length, 1);
		assertEquals(res.parameters()[0].raw(), String.class);
	}
	
	@Test public void methodArgT() throws Exception{
		ReflectMethod res = sg().method("gen", 1);
		assertEquals(res.returnType().raw(),Void.TYPE);
		
		assertEquals(res.parameters().length, 1);
		assertEquals(res.parameters()[0].raw(), List.class);
		assertEquals(res.parameters()[0].generics().length, 1);
		assertEquals(res.parameters()[0].generics()[0].raw(), String.class);				
	}

	@Test public void methodArgT2() throws Exception{
		ReflectClass x = new ReflectClass(Gen2.class).method("lst", 0).returnType();
		ReflectClass[] g = x.generics();
		assertEquals(g.length, 1);
		assertEquals(g[0].raw(), SimpleGeneric.class);
	}
}
