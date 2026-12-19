package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.Rql;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class ChoiceTest {

	@Test public void test01(){
		MtNode n = new RqlMatcher("[&eq(a,b)]+[&eq(c,d)]+").build();
		Assertions.assertTrue(n.match(new Rql("a=b&c=d").parse()));
		Assertions.assertFalse(n.match(new Rql("a=b").parse()));
		Assertions.assertFalse(n.match(new Rql("c=d").parse()));
	}
	
	@Test public void test02(){
		MtNode n = new RqlMatcher("[&eq(a,b)]+[&eq(c,d)]").build();
		Assertions.assertTrue(n.match(new Rql("a=b&c=d").parse()));
		Assertions.assertTrue(n.match(new Rql("a=b").parse()));
		Assertions.assertFalse(n.match(new Rql("c=d").parse()));
		Assertions.assertFalse(n.match(new Rql("e=f").parse()));
	}
	
	@Test public void test03(){
		MtNode n = new RqlMatcher("eq(firstName,`.+`)").build();
		Assertions.assertFalse(n.match(new Rql("firstName=").parse()));					
		Assertions.assertTrue(n.match(new Rql("firstName=1").parse()));					
		Assertions.assertTrue(n.match(new Rql("firstName=ab").parse()));					
	}
	
	@Test public void test04(){
		MtNode n = new RqlMatcher("[&*]+").build();
		Assertions.assertTrue(n.match(new Rql("firstName=1").parse()));					
		Assertions.assertFalse(n.match(null));					
	}
	
	// + => `.+`
	@Test public void test05(){
		MtNode n = new RqlMatcher("eq(firstName,+)").build();
		Assertions.assertFalse(n.match(new Rql("firstName=").parse()));					
		Assertions.assertTrue(n.match(new Rql("firstName=1").parse()));					
		Assertions.assertTrue(n.match(new Rql("firstName=ab").parse()));					
	}

	@Test public void test06(){
		MtNode n = new RqlMatcher("[&eq(a,x)?&eq(b,y)]").build();
		
		Assertions.assertTrue(n.match(null));					
		Assertions.assertTrue(n.match( new Rql("a=x").parse()) );					
		Assertions.assertTrue(n.match( new Rql("b=y").parse()) );					
		Assertions.assertTrue(n.match( new Rql("a=x&b=y").parse()) );
		
		Assertions.assertFalse(n.match( new Rql("c=y").parse()) );					
	}
	
	@Test public void test07(){
		MtNode n = new RqlMatcher("/("+ // pre vsetky elementy
                                "    :{eq,like}(a,*) "+ //   
                                " || :{eq,like}(b,*) "+ //
                              ")").build();
		
		Assertions.assertFalse(n.match( new Rql("(eq(a,1)|like(b,2))&eq(c,3)").parse()) );
		Assertions.assertFalse(n.match( new Rql("eq(a,1)&eq(c,3)").parse()) );
		Assertions.assertTrue(n.match( new Rql("eq(a,1)|eq(b,2)").parse()) );					
		Assertions.assertTrue(n.match( new Rql("eq(a,1)").parse()) );		
		Assertions.assertFalse(n.match( new Rql("eq(c,1)").parse()) );
		
	}
	
	@Test public void test08(){
//		String rexp = "^(?!a$).*$";
//		System.out.println("b".matches(rexp));  // true
//		System.out.println("ab".matches(rexp)); // true
//		System.out.println("ba".matches(rexp)); // true
//		System.out.println("bab".matches(rexp)); // true
//		System.out.println("a".matches(rexp)); // false		
		
		MtNode n = new RqlMatcher("/("+ // pre vsetky elementy
                                "    :{eq,like}(a,*) "+ //   
                                " || :{eq,like}(b,*) "+ //
                              ") && ( :?(a,*) => :?(`^(?!a$).*$`,*) ) ").build();
		
		Assertions.assertFalse(n.match( new Rql("(eq(a,1)|like(b,2))&eq(c,3)").parse()) );
		Assertions.assertFalse(n.match( new Rql("eq(a,1)&eq(c,3)").parse()) );
		Assertions.assertTrue(n.match( new Rql("eq(a,1)|eq(b,2)").parse()) );					
		Assertions.assertFalse(n.match( new Rql("eq(a,1)").parse()) );		
		Assertions.assertFalse(n.match( new Rql("eq(c,1)").parse()) );
		
	}
	
	@Test public void test09(){
		MtNode n = new RqlMatcher("/("+ // pre vsetky elementy
	                              "    :{eq,like}(a,*) "+ //   
	                              " || :{eq,like}(b,*) "+ //
	                            ") && ( :?(a,*) => :?(!a,*) ) ").build();
		
		Assertions.assertFalse(n.match( new Rql("(eq(a,1)|like(b,2))&eq(c,3)").parse()) );
		Assertions.assertFalse(n.match( new Rql("eq(a,1)&eq(c,3)").parse()) );
		Assertions.assertTrue(n.match( new Rql("eq(a,1)|eq(b,2)").parse()) );					
		Assertions.assertFalse(n.match( new Rql("eq(a,1)").parse()) );		
		Assertions.assertFalse(n.match( new Rql("eq(c,1)").parse()) );
		
	}
	
	@Test public void test10(){
		MtNode n = new RqlMatcher("eq(!a,*)").build();
		
		Assertions.assertFalse(n.match( new Rql("eq(a,1)").parse()) );
		Assertions.assertTrue(n.match( new Rql("eq(b,1)").parse()) );		
	}
	
	@Test public void test11(){
		MtNode n = new RqlMatcher("eq(!`a.*`,*)").build();
		
		Assertions.assertFalse(n.match( new Rql("eq(a,1)").parse()) );
		Assertions.assertFalse(n.match( new Rql("eq(ab,1)").parse()) );
		Assertions.assertTrue(n.match( new Rql("eq(b,1)").parse()) );		
	}
	
}
