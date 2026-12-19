package com.gratex.rqlAntlr;

import com.gratex.rqlAntlr.builder.JavaRql;
import com.gratex.rqlAntlr.model.INodeTree;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.Perdicate;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class PerdicateTest {

	@Test public void test01(){
		assertNull(new Perdicate() { // filter a
            @Override protected boolean doAccept() {
                return forAttrName("a");
            }
        }.filter(new Rql("a=1").parse()));		
	}
	
	@Test public void test02(){
		assertEquals("eq(b,1)",new Perdicate() { // filter a
            @Override protected boolean doAccept() {
                return forAttrName("a") && forType("eq");
            }
        }.filter(new Rql("b=1").parse()).toString());		
	}
	
	@Test public void test03(){
		assertEquals("eq(b,1)",new Perdicate() { // filter a
            @Override protected boolean doAccept() {
                return forAttrName("a");
            }
        }.filter(new Rql("a=1&b=1").parse()).toString());		
	}
	
	@Test public void test04(){
		assertEquals("eq(a,1)",new Perdicate(true) { // get a
            @Override protected boolean doAccept() {
                return forAttrName("a");
            }
        }.filter(new Rql("a=1").parse()).toString());		
	}
	
	@Test public void test05(){
		assertNull(new Perdicate(true) { // get a
            @Override protected boolean doAccept() {
                return forAttrName("a");
            }
        }.filter(new Rql("b=1").parse()));		
	}
	
	@Test public void test06(){
		assertEquals("eq(a,1)",new Perdicate(true) { // get a
            @Override protected boolean doAccept() {
                return forAttrName("a");
            }
        }.filter(new Rql("a=1&b=1").parse()).toString());		
	}
	
	// ------------------------------------------------------------
	
	@Test public void test07(){
		assertNull(new Perdicate() { // filter a
            @Override protected boolean doAccept() {
                return forAttrName("a");
            }
        }.filterAll(new Rql("a=1").parse()));		
	}
	
	@Test public void test08(){
		assertEquals("eq(b,1)",new Perdicate() { // filter a
            @Override protected boolean doAccept() {
                return forAttrName("a");
            }
        }.filterAll(new Rql("b=1").parse()).toString());		
	}
	
	@Test public void test09(){
		assertEquals("eq(b,1)",new Perdicate() { // filter a
            @Override protected boolean doAccept() {
                return forAttrName("a");
            }
        }.filterAll(new Rql("a=1&b=1").parse()).toString());		
	}
	
	@Test public void test10(){
		assertEquals("eq(a,1)",new Perdicate(true) { // get a
            @Override protected boolean doAccept() {
                return forAttrName("a");
            }
        }.filterAll(new Rql("a=1").parse()).toString());		
	}
	
	@Test public void test11(){
		assertNull(new Perdicate(true) { // get a
            @Override protected boolean doAccept() {
                return forAttrName("a");
            }
        }.filterAll(new Rql("b=1").parse()));		
	}
	
	@Test public void test12(){
		assertEquals("eq(a,1)",new Perdicate(true) { // get a
            @Override protected boolean doAccept() {
                return forAttrName("a");
            }
        }.filterAll(new Rql("a=1&b=1").parse()).toString());		
	}
	
	@Test public void test13(){
		assertEquals("eq(a,1)&eq(c,1)", new Perdicate() { // filter b
            @Override protected boolean doAccept() {
            	if(actual instanceof INodeTree) {
					return false;
				}
                return forAttrName("b");
            }
        }.filterAll(new Rql("a=1&(b=1|c=1)").parse()).toString());		
	}
	
	@Test public void test14(){
		assertEquals("eq(b,1)|eq(c,1)", new Perdicate() { // filter a
            @Override protected boolean doAccept() {
            	if(actual instanceof INodeTree) {
					return false;
				}
                return forAttrName("a");
            }
        }.filterAll(new Rql("a=1&(b=1|c=1)").parse()).toString());		
	}
	
	@Test public void test15(){
		assertEquals("eq(b,1)",new Perdicate(true) { // get b
            @Override protected boolean doAccept() {
            	if(actual instanceof INodeTree) {
					return true;
				}
                return forAttrName("b");
            }
        }.filterAll(new Rql("a=1&(b=1|c=1)").parse()).toString());		
	}
	
	@Test public void test16(){
		assertEquals("eq(a,1)",new Perdicate(true) { // get a
            @Override protected boolean doAccept() {
            	if(actual instanceof INodeTree) {
					return true;
				}
                return forAttrName("a");
            }
        }.filterAll(new Rql("a=1&(b=1|c=1)").parse()).toString());		
	}
	
	@Test public void test17(){
		assertEquals("eq(a,1)&eq(b,1)",new Perdicate(true) { // get a | b
            @Override protected boolean doAccept() {
            	if(actual instanceof INodeTree) {
					return true;
				}
                return forAttrName("a") || forAttrName("b");
            }
        }.filterAll(new Rql("a=1&(b=1|c=1)").parse()).toString());		
	}
	
	@Test public void test18(){
		assertEquals("eq(b,1)|eq(c,1)",new Perdicate(true) { // get b | c
            @Override protected boolean doAccept() {
            	if(actual instanceof INodeTree) {
					return true;
				}
                return forAttrName("c") || forAttrName("b");
            }
        }.filterAll(new Rql("a=1&(b=1|c=1)").parse()).toString());
	}

    @Test public void test19(){
        ITraverse t = new Rql("a=1&(eq(readOnly,true)|c=1)").parse();
        Object x = Perdicate.valueOf(t, "eq", "readOnly");
        System.out.println(x);
        ITraverse nt = new Perdicate(true) { // get b | c
            @Override protected boolean doAccept() {
                if(actual instanceof INodeTree) {
                    return true;
                }
                return !( forType("eq") && forAttrName("readOnly") );
            }
        }.filterAll(t);
        System.out.println(nt);
        ITraverse r = JavaRql.and(nt, JavaRql.in("userRole", new ArrayList<Object>(){
            { add("123"); }
        })).build();
        System.out.println(r);
    }

    @Test public void test20(){
        ITraverse t = new Rql("a=1&(eq(readOnly,true)|c=1)").parse();
        Object x = Perdicate.valueOf(t, "eq", "readOnly");

        ITraverse nt = new Perdicate(true){
            @Override
            protected boolean doAccept() {
                return forType("eq") && forAttrName("readOnly");
            }
        }.replace(t, JavaRql.in("userRole", new ArrayList<Object>(){ { add("123"); } }).build());
        System.out.println(nt);
    }

    @Test public void test21(){
        ITraverse t = new Rql("eq(readOnly,true)").parse();
        Object x = Perdicate.valueOf(t, "eq", "readOnly");

        ITraverse nt = new Perdicate(true){
            @Override
            protected boolean doAccept() {
                return forType("eq") && forAttrName("readOnly");
            }
        }.replace(t, JavaRql.in("userRole", new ArrayList<Object>(){ { add("123"); } }).build());
        System.out.println(nt);
    }

    @Test public void test22(){
        ITraverse t = new Rql("eq(a,true)").parse();
        Object x = Perdicate.valueOf(t, "eq", "readOnly");

        ITraverse nt = new Perdicate(true){
            @Override
            protected boolean doAccept() {
                return forType("eq") && forAttrName("readOnly");
            }
        }.replace(t, JavaRql.in("userRole", new ArrayList<Object>(){ { add("123"); } }).build());
        System.out.println(nt);
    }

}
