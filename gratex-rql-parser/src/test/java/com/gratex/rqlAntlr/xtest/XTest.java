package com.gratex.rqlAntlr.xtest;

import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.xtest.commands.XTransform;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class XTest {

	@Test
	public void test01(){
		XTransform o = (XTransform)new XRql("xTransform(/a/b,xSelect(/a/b))").parse().traverse(new XBuilder());
		Assertions.assertNotNull(o);
	}
	
	@Test
	public void test02(){
		XTransform o = (XTransform)new XRql("xTransform(/a/b,123)").parse().traverse(new XBuilder());
		Assertions.assertNotNull(o);
	}
	
	@Test
	public void test03(){
		Object o = new XRql("eqex(a,1,(as))").parse();
		Assertions.assertNotNull(o);
	}

  @Test
  public void test04(){
    ITraverse o = new XRql("nea(a,b)").parse();
    Assertions.assertEquals("nea[a, null:b]", o.traverse(new XBuilder()));
  }

  @Test
  public void test05(){
    ITraverse o = new XRql("neb(a,b)").parse();
    Assertions.assertEquals("neb(a,null:b)", o.traverse(new XBuilder()));
  }

  @Test
  public void test06(){
    ITraverse o = new XRql("neb(a,(b,c))").parse();
    Assertions.assertEquals("neb(a,[null:b, null:c])", o.traverse(new XBuilder()));
  }

}
