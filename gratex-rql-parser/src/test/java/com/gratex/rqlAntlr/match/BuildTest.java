package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.Rql;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class BuildTest {

	@Test public void test01(){
		MtNode n = new RqlMatcher("*").build();
		Assertions.assertTrue(n.match(new Rql("a=1").parse()));		
		Assertions.assertTrue(n.match(new Rql("a=1&b=2").parse()));
		Assertions.assertTrue(n.match(new Rql("or(lt(a,1))").parse()));
	}
	
	@Test public void test02(){
		MtNode n = new RqlMatcher("eq('a','1')").build();
		Assertions.assertTrue(n.match(new Rql("a=1").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&a=1").parse()));
		Assertions.assertFalse(n.match(new Rql("a=2").parse()));
		Assertions.assertFalse(n.match(new Rql("b=1").parse()));
		Assertions.assertFalse(n.match(new Rql("a<1").parse()));
	}
	
	@Test public void test03(){
		MtNode n = new RqlMatcher("eq(`.*`,'1')&{eq,lt}('b',`.*`)").build();
		Assertions.assertTrue(n.match(new Rql("a=1&b=1").parse()));
		Assertions.assertFalse(n.match(new Rql("b=1").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));
	}

	@Test public void test03a(){
		MtNode n = new RqlMatcher("eq(`.*`,'1')&{eq,lt}('b',`[0-9]+`)").build();
		Assertions.assertTrue(n.match(new Rql("a=1&b=1").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&b=12").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&b=x").parse()));
	}

	@Test public void test04(){
		MtNode n = new RqlMatcher("and(eq('a','1')||{eq,lt}('b','2'))").build();
		Assertions.assertTrue(n.match(new Rql("a=1&b<2").parse()));
		Assertions.assertTrue(n.match(new Rql("b=1&b<2&c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("c=3").parse()));
	}
	
	@Test public void test05(){
		MtNode n = new RqlMatcher("or(eq('a','1'),and(eq('b','2'),eq('c','3')))").build();
		Assertions.assertTrue(n.match(new Rql("a=1|b=2&c=3").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1|c=3&b=2").parse()));
		Assertions.assertTrue(n.match(new Rql("c=3&b=2|a=1").parse()));
		Assertions.assertFalse(n.match(new Rql("c=3&b=2|a=2").parse()));
		Assertions.assertFalse(n.match(new Rql("c=3").parse()));
					
	}
	
	@Test public void test06(){
		MtNode n = new RqlMatcher("eq('a','1')|eq('b','2')").build();
		Assertions.assertTrue(n.match(new Rql("a=1|b=2").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2").parse()));
		Assertions.assertFalse(n.match(new Rql("b=1").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&b=2").parse()));
	}
	
	@Test public void test07(){
		MtNode n = new RqlMatcher("and(eq('a','1'),eq('b','2'))").build();
		Assertions.assertTrue(n.match(new Rql("a=1&b=2").parse()));		
		Assertions.assertTrue(n.match(new Rql("b=2&a=1").parse()));		
		Assertions.assertTrue(n.match(new Rql("and(eq(b,2),eq(a,1))").parse()));		
		Assertions.assertTrue(n.match(new Rql("and(eq(a,1),eq(b,2))").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|b=2").parse()));		
		Assertions.assertFalse(n.match(new Rql("a=1&b=3").parse()));		
	}
	
	@Test public void test08(){
		MtNode n = new RqlMatcher("and(eq('a','1'),eq('b','2')||eq('b','3'))").build();
		Assertions.assertTrue(n.match(new Rql("a=1&b=2").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&b=3").parse()));
		Assertions.assertFalse(n.match(new Rql("a=2&b=3").parse()));
	}
	
	@Test public void test09(){
		MtNode n = new RqlMatcher("and(eq('a','1'),*)").build();
		Assertions.assertTrue(n.match(new Rql("a=1&b=2").parse()));		
		Assertions.assertFalse(n.match(new Rql("a=2&b=2").parse()));		
	}
	
	@Test public void test10(){
		MtNode n = new RqlMatcher("?('a','1')").build();
		Assertions.assertTrue(n.match(new Rql("a=1").parse()));		
		Assertions.assertTrue(n.match(new Rql("a<1").parse()));					
	}
		
	@Test public void test11(){
		MtNode n = new RqlMatcher(":sort('a','b')").build();
		Assertions.assertTrue(n.match(new Rql("sort(a,b)&limit(1,2)").parse()));		
		Assertions.assertFalse(n.match(new Rql("sort(a)&limit(1,2)").parse()));					
		Assertions.assertFalse(n.match(new Rql("limit(1,2)").parse()));					
	}
	
	@Test public void test12(){
		MtNode n = new RqlMatcher("sort(*)||and(sort(*),limit(*))").build();
		Assertions.assertTrue(n.match(new Rql("sort(a)").parse()));
		Assertions.assertTrue(n.match(new Rql("sort(a)&limit(1,2)").parse()));
		Assertions.assertFalse(n.match(new Rql("limit(1,2)").parse()));					
		Assertions.assertFalse(n.match(new Rql("sort(a)&like(a,b)").parse()));
	}
	
	@Test public void test13(){
		MtNode n = new RqlMatcher("sort(*)[&limit(*)]").build();
		Assertions.assertTrue(n.match(new Rql("sort(a,b)&limit(1,2)").parse()));
		Assertions.assertTrue(n.match(new Rql("sort(a)").parse()));
		Assertions.assertFalse(n.match(new Rql("limit(1,2)").parse()));					
	}
	
	@Test public void test14(){
		MtNode n = new RqlMatcher("eq(*,'1')").build();
		Assertions.assertTrue(n.match(new Rql("eq(a,1)").parse()));
	}
	
	@Test public void test15(){
		MtNode n = new RqlMatcher("and(eq('a','1'),eq('b','2'))").build();
		Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)").parse()));		
	}
	
	@Test public void test16(){
		MtNode n = new RqlMatcher("eq('a','1')&eq('b','2')").build();
		Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)").parse()));	
		Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,3)").parse()));
	}
	
	@Test public void test17(){
		MtNode n = new RqlMatcher("eq('a','1')|eq('b','2')").build();
		Assertions.assertTrue(n.match(new Rql("eq(a,1)|b=2").parse()));	
		Assertions.assertFalse(n.match(new Rql("eq(a,1)").parse()));	
		Assertions.assertFalse(n.match(new Rql("eq(b,3)").parse()));
	}
	
	@Test public void test18(){
		MtNode n = new RqlMatcher("eq('a','1')&(eq('b','2')|eq('b','3'))").build();
		Assertions.assertTrue(n.match(new Rql("eq(a,1)&(eq(b,2)|eq(b,3))").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,2)").parse()));	
		Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,3)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(b,3)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(a,1)").parse()));
	}
	
	@Test public void test19(){
		MtNode n = new RqlMatcher("eq('b','2')|eq('b','3')").build();
		Assertions.assertTrue(n.match(new Rql("eq(b,3)|eq(b,2)").parse()));
		
		Assertions.assertFalse(n.match(new Rql("eq(b,2)").parse()));	
		Assertions.assertFalse(n.match(new Rql("eq(b,3)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(a,1)").parse()));		
	}
	
	@Test public void test20(){
		MtNode n = new RqlMatcher("eq('a','1')&eq('b','2')").build();
		Assertions.assertFalse(n.match(new Rql("eq(a,1)").parse()));	
		Assertions.assertFalse(n.match(new Rql("eq(b,2)").parse()));
		Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)").parse()));
		Assertions.assertTrue(n.match(new Rql("eq(b,2)&eq(a,1)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,2)&eq(c,3)").parse()));
	}
	
	@Test public void test21(){
		MtNode n = new RqlMatcher("eq('a','1')&eq('b','2')[&eq('c','3')]").build();
		Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,2)&eq(c,3)&eq(d,4)").parse()));
		Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)&eq(c,3)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(a,1)").parse()));	
		Assertions.assertFalse(n.match(new Rql("eq(b,2)").parse()));
		Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)").parse()));
		Assertions.assertTrue(n.match(new Rql("eq(b,2)&eq(a,1)").parse()));		
	}
	
	@Test public void test22(){
		MtNode n = new RqlMatcher("eq('a','1')?&?('b','2')").build();
		Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)").parse()));		
	}
	
	@Test public void test23(){
		MtNode n = new RqlMatcher("eq('a','%C3%A1')").build();
		Assertions.assertTrue(n.match(new Rql("eq(a,%C3%A1)").parse()));		
	}
	
	@Test public void test24(){
		MtNode n = new RqlMatcher("eq('a','1')&eq('b','2')[&eq('c','3')?&eq('d','4')]+").build();
		
		Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,2)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,2)&eq(c,3)&eq(d,4)&eq(e,5)").parse()));
		Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)&eq(c,3)&eq(d,4)").parse()));
		Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)&eq(c,3)").parse()));
		Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)&eq(d,4)").parse()));		
	}
	
	@Test public void test25(){
		MtNode n = new RqlMatcher("eq('a','1')|eq('b','2')").build();		
		
		Assertions.assertFalse(n.match(new Rql("b=1").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&b=2").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1|b=2").parse()));		
	}
	
	@Test public void test26(){
		MtNode n = new RqlMatcher("eq('a','1')?|eq('b','2')").build();		
		
		Assertions.assertFalse(n.match(new Rql("b=1").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&b=2").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1").parse()));
		Assertions.assertTrue(n.match(new Rql("b=2").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1|b=2").parse()));		
	}

	@Test public void test27(){
		MtNode n = new RqlMatcher("?(a,'1')").build();
		Assertions.assertTrue(n.match(new Rql("a=1").parse()));		
		Assertions.assertTrue(n.match(new Rql("a<1").parse()));					
	}
	
	@Test public void test28(){
		MtNode n = new RqlMatcher("?(a.b,'1')").build();
		Assertions.assertTrue(n.match(new Rql("a.b=1").parse()));		
		Assertions.assertTrue(n.match(new Rql("a.b<1").parse()));					
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));					
	}

	@Test public void test29(){
		MtNode n = new RqlMatcher("sort()").build();
		Assertions.assertTrue(n.match(new Rql("sort()").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(a)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(a,b)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(a,b)").parse()));
	}
	
	@Test public void test30(){
		MtNode n = new RqlMatcher("sort(a)").build();
		Assertions.assertFalse(n.match(new Rql("sort()").parse()));
		Assertions.assertTrue(n.match(new Rql("sort(a)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(a,b)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(a,b)").parse()));
	}
	
	@Test public void test31(){
		MtNode n = new RqlMatcher("[&eq(a,*)?&eq(b,*)]").build();
		Assertions.assertFalse(n.match(new Rql("sort()").parse()));		
		Assertions.assertTrue(n.match(new Rql("eq(a,1)").parse()));
	}
	
	@Test public void test32(){
		MtNode n = new RqlMatcher("[&sort()?&sort(b)]").build();
		Assertions.assertTrue(n.match(new Rql("sort()").parse()));	
		Assertions.assertTrue(n.match(new Rql("sort(b)").parse()));
		Assertions.assertTrue(n.match(new Rql("sort()&sort(b)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(a)").parse()));
	}
	
	@Test public void test33(){
		MtNode n = new RqlMatcher("sort()&eq(a,*)").build();
		Assertions.assertTrue(n.match(new Rql("sort()&eq(a,1)").parse()));	
		Assertions.assertFalse(n.match(new Rql("sort()").parse()));		
		Assertions.assertFalse(n.match(new Rql("eq(a,1)").parse()));
	}
	
	@Test public void test34(){
		MtNode n = new RqlMatcher("sort()?&eq(a,*)").build();
		Assertions.assertTrue(n.match(new Rql("sort()&eq(a,1)").parse()));	
		Assertions.assertTrue(n.match(new Rql("sort()").parse()));		
		Assertions.assertTrue(n.match(new Rql("eq(a,1)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(b,1)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort()&eq(b,1)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,1)").parse()));
	}
	
	@Test public void test35(){
		MtNode n = new RqlMatcher("sort()[&eq(a,*)]").build();
		Assertions.assertTrue(n.match(new Rql("sort()").parse()));		
		Assertions.assertTrue(n.match(new Rql("sort()&eq(a,1)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(c)&eq(a,1)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(a,1)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(c)&eq(a,1)").parse()));
	}

	@Test public void test36(){
		MtNode n = new RqlMatcher("eq(a,*)[&sort()]").build();
		Assertions.assertFalse(n.match(new Rql("sort()").parse()));		
		Assertions.assertTrue(n.match(new Rql("eq(a,1)").parse()));
		Assertions.assertTrue(n.match(new Rql("sort()&eq(a,1)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(c)&eq(a,1)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(c)&eq(a,1)").parse()));
	}
	
	@Test public void test37(){
		MtNode n = new RqlMatcher("eq(a,*)[&sort()?&eq(b,*)]").build();
		Assertions.assertFalse(n.match(new Rql("sort()").parse()));		
		Assertions.assertTrue(n.match(new Rql("eq(a,1)").parse()));
		Assertions.assertTrue(n.match(new Rql("sort()&eq(a,1)").parse()));
		Assertions.assertTrue(n.match(new Rql("sort()&eq(a,1)&eq(b,1)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(c)&eq(a,1)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(c)&eq(a,1)").parse()));
	}

	@Test public void test38(){
		MtNode n = new RqlMatcher("/([&eq(agentId,*)?&eq(coeff0,*)?&eq(coeff1,*)?&eq(coeff2,*)]+)[&sort(*)]").build();
		Assertions.assertFalse(n.match(new Rql("sort(abcde)").parse()));
		Assertions.assertTrue(n.match(new Rql("((agentId=1234)|(agentId=2345&coeff0=1.0)|(agentId=12345))&sort(abcde)").parse()));
		Assertions.assertTrue(n.match(new Rql("agentId=1234&sort(abcde)").parse()));
		Assertions.assertTrue(n.match(new Rql("(agentId=1234)").parse()));
		Assertions.assertTrue(n.match(new Rql("(agentId=1234)|(agentId=2345&coeff0=1.0)|(agentId=12345)").parse()));
		Assertions.assertFalse(n.match(new Rql("").parse()));
	}

	@Test public void test39(){
		MtNode n = new RqlMatcher("/([&eq(agentId,*)?&eq(coeff0,*)?&eq(coeff1,*)?&eq(coeff2,*)?&sort(*)])[&sort(*)]").build();
		Assertions.assertTrue(n.match(new Rql("sort(abcde)").parse()));
		Assertions.assertTrue(n.match(new Rql("((agentId=1234)|(agentId=2345&coeff0=1.0)|(agentId=12345))&sort(abcde)").parse()));
		Assertions.assertTrue(n.match(new Rql("agentId=1234&sort(abcde)").parse()));
		Assertions.assertTrue(n.match(new Rql("(agentId=1234)").parse()));
		Assertions.assertTrue(n.match(new Rql("(agentId=1234)|(agentId=2345&coeff0=1.0)|(agentId=12345)").parse()));
		Assertions.assertTrue(n.match(new Rql("").parse()));

		Assertions.assertTrue(n.match(new Rql("sort(abcde)&sort(defgh)").parse()));
	}

	@Test public void test40(){
		MtNode n = new RqlMatcher("/([&eq(agentId,*)?&eq(coeff0,*)?&eq(coeff1,*)?&eq(coeff2,*)])[&sort(*)]").build();
		Assertions.assertFalse(n.match(new Rql("sort(abcde)").parse()));
		Assertions.assertTrue(n.match(new Rql("((agentId=1234)|(agentId=2345&coeff0=1.0)|(agentId=12345))&sort(abcde)").parse()));
		Assertions.assertTrue(n.match(new Rql("agentId=1234&sort(abcde)").parse()));
		Assertions.assertTrue(n.match(new Rql("(agentId=1234)").parse()));
		Assertions.assertTrue(n.match(new Rql("(agentId=1234)|(agentId=2345&coeff0=1.0)|(agentId=12345)").parse()));
		Assertions.assertTrue(n.match(new Rql("").parse()));
	}

	@Test public void test41(){
		MtNode n = new RqlMatcher("(/([&eq(agentId,*)?&eq(coeff0,*)?&eq(coeff1,*)?&eq(coeff2,*)])?&sort(*))&&:0-1:sort(*)").build();
		Assertions.assertTrue(n.match(new Rql("sort(abcde)").parse()));
		Assertions.assertTrue(n.match(new Rql("((agentId=1234)|(agentId=2345&coeff0=1.0)|(agentId=12345))&sort(abcde)").parse()));
		Assertions.assertTrue(n.match(new Rql("agentId=1234&sort(abcde)").parse()));
		Assertions.assertTrue(n.match(new Rql("(agentId=1234)").parse()));
		Assertions.assertTrue(n.match(new Rql("(agentId=1234)|(agentId=2345&coeff0=1.0)|(agentId=12345)").parse()));
		Assertions.assertTrue(n.match(new Rql("").parse()));

		Assertions.assertFalse(n.match(new Rql("sort(abcde)&sort(defgh)").parse()));
		Assertions.assertFalse(n.match(new Rql("(agentId=1234)|(agentId=2345&coeff0=1.0&sort(abcde))|(agentId=12345)").parse()));
	}

	@Test public void test42(){
		MtNode n = new RqlMatcher(":|eq(lobId,*)[:&eq(account,*)?&eq(vsClientRem,*)][:&sort(*)]").build();
		Assertions.assertTrue(n.match(new Rql("((lobId=1&account=a)|(lobId=1&vsClientRem=b))&sort(asdf)").parse()));
	}
}
