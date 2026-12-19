package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.Rql;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class OptTest {

	@Test public void test01(){
		MtNode n = new RqlMatcher("or(eq('a','1'),eq('b','2'))|eq('a','1')|eq('b','2')?&eq('c','3')?&eq('d','4')").build();
			
		Assertions.assertFalse(n.match(new Rql("a=1|b=2").parse()));
		
		Assertions.assertTrue(n.match(new Rql("c=3").parse()));
		Assertions.assertTrue(n.match(new Rql("d=4").parse()));
		
		// --------------
		
		Assertions.assertFalse(n.match(new Rql("(a=1|b=2)&c=3&d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("(a=1|b=2)&d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("(a=1|b=2)&c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("a=1&c=3&d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("b=2&c=3&d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2&d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2&c=3").parse()));
				
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));	
		Assertions.assertFalse(n.match(new Rql("b=2").parse()));			

		Assertions.assertFalse(n.match(new Rql("(a=1|b=2)|c=3|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("(a=1|b=2)|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("(a=1|b=2)|c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("a=1|c=3|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("b=2|c=3|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2|c=3").parse()));
		
	}
	
	@Test public void test02(){    
		MtNode n = new RqlMatcher("(eq('a','1')?|eq('b','2'))?&eq('c','3')?&eq('d','4')").build();
		Assertions.assertTrue(n.match(new Rql("a=1").parse()));				
		Assertions.assertTrue(n.match(new Rql("b=2").parse()));				
		Assertions.assertTrue(n.match(new Rql("a=1|b=2").parse()));
		
		Assertions.assertTrue(n.match(new Rql("c=3").parse()));
		Assertions.assertTrue(n.match(new Rql("d=4").parse()));
		
		Assertions.assertTrue(n.match(new Rql("(a=1|b=2)&c=3&d=4").parse()));
		Assertions.assertTrue(n.match(new Rql("(a=1|b=2)&d=4").parse()));
		Assertions.assertTrue(n.match(new Rql("(a=1|b=2)&c=3").parse()));
		
		Assertions.assertTrue(n.match(new Rql("a=1&c=3&d=4").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&d=4").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&c=3").parse()));
		
		Assertions.assertTrue(n.match(new Rql("b=2&c=3&d=4").parse()));
		Assertions.assertTrue(n.match(new Rql("b=2&d=4").parse()));
		Assertions.assertTrue(n.match(new Rql("b=2&c=3").parse()));
		
		// --------------
		
		Assertions.assertFalse(n.match(new Rql("(a=1|b=2)|c=3&d=4").parse()));
		
		Assertions.assertFalse(n.match(new Rql("(a=1|b=2)|c=3|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("(a=1|b=2)|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("(a=1|b=2)|c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("a=1|c=3|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("b=2|c=3|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2|c=3").parse()));
		
	}
	
	/**
	 * Vsetky kombinacie su: 
	 * a&b
	 * a&b&c
	 * a&b&d 
	 * a&b&c&d 
	 */	
	@Test public void test03(){
		MtNode n = new RqlMatcher("(eq('a','1')&eq('b','2'))[&(eq('c','3')?&eq('d','4'))]").build();
		Assertions.assertTrue(n.match(new Rql("a=1&b=2").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&b=2&c=3").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&b=2&d=4").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&b=2&c=3&d=4").parse()));
		
		Assertions.assertFalse(n.match(new Rql("b=2").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2&c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2&d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2&c=3&d=4").parse()));
		
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&c=3&d=4").parse()));
		
		Assertions.assertFalse(n.match(new Rql("c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("c=3&d=4").parse()));
	}
	
	@Test public void test04(){
		MtNode n = new RqlMatcher("eq('a','1')[&(eq('c','3')?&eq('d','4'))]").build();
		Assertions.assertTrue(n.match(new Rql("a=1").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&c=3").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&d=4").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&c=3&d=4").parse()));
		
		Assertions.assertFalse(n.match(new Rql("b=2").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2&c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2&d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2&c=3&d=4").parse()));
		
		Assertions.assertFalse(n.match(new Rql("c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("c=3&d=4").parse()));
	}
	
	@Test public void test05(){    
		MtNode n = new RqlMatcher("eq('a','1')?|eq('b','2')").build();
		Assertions.assertTrue(n.match(new Rql("a=1").parse()));				
		Assertions.assertTrue(n.match(new Rql("b=2").parse()));				
		Assertions.assertTrue(n.match(new Rql("a=1|b=2").parse()));
		
		Assertions.assertFalse(n.match(new Rql("c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|b=2|c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|c=3").parse()));
	}
	
	@Test public void test06(){    
		MtNode n = new RqlMatcher("eq('a','1')|eq('b','2')").build();
		Assertions.assertTrue(n.match(new Rql("a=1|b=2").parse()));

		Assertions.assertFalse(n.match(new Rql("a=1").parse()));				
		Assertions.assertFalse(n.match(new Rql("b=2").parse()));				

		Assertions.assertFalse(n.match(new Rql("c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|b=2|c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|c=3").parse()));
	}
	
	@Test public void test07(){    
		MtNode n = new RqlMatcher("eq('a','1')?&eq('b','2')?&eq('c','3')").build();
		Assertions.assertTrue(n.match(new Rql("a=1").parse()));				
		Assertions.assertTrue(n.match(new Rql("b=2").parse()));				
		Assertions.assertTrue(n.match(new Rql("c=3").parse()));				
		Assertions.assertTrue(n.match(new Rql("a=1&b=2").parse()));
		Assertions.assertTrue(n.match(new Rql("b=2&c=3").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&c=3").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&b=2&c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|b=2|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|d=4").parse()));
	}
	
	@Test public void test08(){    
		MtNode n = new RqlMatcher("eq('a','1')&eq('b','2')&eq('c','3')").build();
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));				
		Assertions.assertFalse(n.match(new Rql("b=2").parse()));				
		Assertions.assertFalse(n.match(new Rql("c=3").parse()));				
		Assertions.assertFalse(n.match(new Rql("a=1&b=2").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2&c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&c=3").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&b=2&c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|b=2|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|d=4").parse()));
	}
	
	@Test public void test09(){    
		MtNode n = new RqlMatcher("eq('a','1')?&eq('b','2')?&eq('c','3')?+").build();
		Assertions.assertTrue(n.match(new Rql("a=1").parse()));				
		Assertions.assertTrue(n.match(new Rql("b=2").parse()));				
		Assertions.assertTrue(n.match(new Rql("c=3").parse()));				
		Assertions.assertFalse(n.match(new Rql("a=1&b=2").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2&c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&b=2&c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|b=2|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|d=4").parse()));
	}
	
	@Test public void test10(){    
		MtNode n = new RqlMatcher("eq('a','1')?&eq('b','2')?&eq('c','3')?{2}").build();
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));				
		Assertions.assertFalse(n.match(new Rql("b=2").parse()));				
		Assertions.assertFalse(n.match(new Rql("c=3").parse()));				
		
		Assertions.assertTrue(n.match(new Rql("a=1&b=2").parse()));
		Assertions.assertTrue(n.match(new Rql("b=2&c=3").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("a=1&b=2&c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|b=2|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|d=4").parse()));
	}
	
	@Test public void test11(){    
		MtNode n = new RqlMatcher("eq('a','1')?&eq('b','2')?&eq('c','3')?{2-3}").build();
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));				
		Assertions.assertFalse(n.match(new Rql("b=2").parse()));				
		Assertions.assertFalse(n.match(new Rql("c=3").parse()));				
		
		Assertions.assertTrue(n.match(new Rql("a=1&b=2").parse()));
		Assertions.assertTrue(n.match(new Rql("b=2&c=3").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&c=3").parse()));
		
		Assertions.assertTrue(n.match(new Rql("a=1&b=2&c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|b=2|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|d=4").parse()));
	}
	
	@Test public void test12(){    
		MtNode n = new RqlMatcher("eq('a','1')?&eq('b','2')?&eq('c','3')?{1-2}").build();
		Assertions.assertTrue(n.match(new Rql("a=1").parse()));				
		Assertions.assertTrue(n.match(new Rql("b=2").parse()));				
		Assertions.assertTrue(n.match(new Rql("c=3").parse()));				
		
		Assertions.assertTrue(n.match(new Rql("a=1&b=2").parse()));
		Assertions.assertTrue(n.match(new Rql("b=2&c=3").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("a=1&b=2&c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|b=2|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|d=4").parse()));
	}
	
	@Test public void test13(){    
		MtNode n = new RqlMatcher("eq('a','1')?&eq('b','2')?&eq('c','3')").build();
		Assertions.assertTrue(n.match(new Rql("a=1").parse()));				
		Assertions.assertTrue(n.match(new Rql("b=2").parse()));				
		Assertions.assertTrue(n.match(new Rql("c=3").parse()));				
		
		Assertions.assertTrue(n.match(new Rql("a=1&b=2").parse()));
		Assertions.assertTrue(n.match(new Rql("b=2&c=3").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&c=3").parse()));
		
		Assertions.assertTrue(n.match(new Rql("a=1&b=2&c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|b=2|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|d=4").parse()));
	}
	
	@Test public void test14(){    
		MtNode n = new RqlMatcher("eq(`.*`,'1')&&eq('b',`.*`)").build();
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));				
		Assertions.assertTrue(n.match(new Rql("b=1").parse()));				
		Assertions.assertFalse(n.match(new Rql("c=3").parse()));							
	}
	
	@Test public void test15(){    
		MtNode n = new RqlMatcher("eq('a','1')&eq('b','2')").build();
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));				
		Assertions.assertFalse(n.match(new Rql("b=2").parse()));				
		Assertions.assertTrue(n.match(new Rql("a=1&b=2").parse()));							
	}
	
	@Test public void test17(){
		MtNode n = new RqlMatcher("eq('agentNumber',*)?&?('firstName',*)?&(?('surname',*)&&eq(`.*`,`A.*`))").build();		
		Assertions.assertFalse(n.match(new Rql("agentNumber=123&firstName=Roman&surname=Xyz").parse()));
	}
	
	@Test public void test20(){
		MtNode n = new RqlMatcher("sort(*)").build();		
		Assertions.assertTrue(n.match(new Rql("sort(x,b,c)").parse()));		
	}
	
	@Test public void test19(){
		MtNode n = new RqlMatcher("eq('a')").build();		
		Assertions.assertTrue(n.match(new Rql("x=a").parse()));
	}
	
	@Test public void test18(){
		MtNode n = new RqlMatcher("sort('x','b','c',*)").build();		
		Assertions.assertTrue(n.match(new Rql("sort(x,b,c)").parse()));
		Assertions.assertTrue(n.match(new Rql("sort(x,b,c,d)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(a,b,c)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(x,b)").parse()));
	}
	
	@Test public void test16(){    
        MtNode n = new RqlMatcher("(eq('agentNumber',*)?&?('firstName',*)?&(?('surname',*)&&eq(*,`A.*`)))[&?('age',*)]").build();
        Assertions.assertTrue(n.match(new Rql("agentNumber=123&firstName=Roman&surname=Abc").parse()));                           
        Assertions.assertTrue(n.match(new Rql("agentNumber=123&firstName=Roman&surname=Abc&age=13").parse()));                          
        Assertions.assertTrue(n.match(new Rql("agentNumber=123&age=13&firstName=Roman&surname=Abc").parse()));                          
        Assertions.assertTrue(n.match(new Rql("surname=Abc&age=abc").parse()));       
        
        Assertions.assertFalse(n.match(new Rql("surname=Abc&age=abc&n=n").parse()));       
        
        Assertions.assertFalse(n.match(new Rql("agentNumber=123&firstName=Roman&surname=Xyz").parse()));
        Assertions.assertTrue(n.match(new Rql("agentNumber=123&firstName=Roman").parse()));
        Assertions.assertFalse(n.match(new Rql("age=abc").parse()));
  }

	@Test public void test21(){    
		MtNode n = new RqlMatcher("eq('a','1')?&eq('b','2')?{1}").build();
		Assertions.assertTrue(n.match(new Rql("a=1").parse()));				
		Assertions.assertTrue(n.match(new Rql("b=2").parse()));				
		Assertions.assertFalse(n.match(new Rql("c=3").parse()));				
		
		Assertions.assertFalse(n.match(new Rql("a=1&b=2").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2&c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("a=1&b=2&c=3").parse()));
		
		Assertions.assertFalse(n.match(new Rql("a=1|b=2|d=4").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1|d=4").parse()));
	}
	
	@Test public void test22(){    
		MtNode n = new RqlMatcher("[&sort(*)?&eq(a,x)]").build();
		Assertions.assertTrue(n.match(new Rql("").parse()));				
		Assertions.assertTrue(n.match(null));
		Assertions.assertTrue(n.match(new Rql("sort(a)").parse()));				
		Assertions.assertTrue(n.match(new Rql("eq(a,x)").parse()));
		Assertions.assertTrue(n.match(new Rql("sort(a)&eq(a,x)").parse()));				
		Assertions.assertTrue(n.match(new Rql("eq(a,x)&sort(a)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(c,3)").parse()));						
	}
	
	@Test public void test23(){    
		MtNode n = new RqlMatcher("sort(?`a|b`)").build();
		Assertions.assertTrue(n.match(new Rql("sort(a)").parse()));				
		Assertions.assertTrue(n.match(new Rql("sort(b)").parse()));
		Assertions.assertTrue(n.match(new Rql("sort(a,b)").parse()));
		Assertions.assertTrue(n.match(new Rql("sort(b,a)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(c)").parse()));
	}
	
	@Test public void test24(){    
		MtNode n = new RqlMatcher("sort(?`\\\\w+`)").build();
		Assertions.assertTrue(n.match(new Rql("sort(a)").parse()));				
		Assertions.assertTrue(n.match(new Rql("sort(abc)").parse()));
		Assertions.assertTrue(n.match(new Rql("sort(a,bac)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(b,a 3)").parse()));
		Assertions.assertFalse(n.match(new Rql("sort(c+)").parse()));
	}

	@Test public void test25(){
		MtNode n = new RqlMatcher("(eq(fntId,*))&([&eq(generation,*)?&eq(agentNo,*)?&eq(oldAgentNo,*)?&eq(channelId,*)?&eq(totalDebtFrom,*)?&eq(totalDebtTo,*)?&eq(statusId,*)?&eq(orderBy,*)]+)").build();
		Assertions.assertFalse(n.match(new Rql("eq(fntId,a)").parse()));
		Assertions.assertTrue(n.match(new Rql("eq(fntId,a)&eq(generation,a)").parse()));
		Assertions.assertTrue(n.match(new Rql("eq(fntId,a)&eq(generation,a)&eq(oldAgentNo,a)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(generation,a)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(fntId,a)&eq(generation,a)&eq(no,a)").parse()));
	}

	@Test public void test26(){
		MtNode n = new RqlMatcher("eq(fntId,*)[&eq(generation,*)?&eq(agentNo,*)?&eq(oldAgentNo,*)?&eq(channelId,*)?&eq(totalDebtFrom,*)?&eq(totalDebtTo,*)?&eq(statusId,*)?&eq(orderBy,*)]+").build();
		Assertions.assertFalse(n.match(new Rql("eq(fntId,a)").parse()));
		Assertions.assertTrue(n.match(new Rql("eq(fntId,a)&eq(generation,a)").parse()));
		Assertions.assertTrue(n.match(new Rql("eq(fntId,a)&eq(generation,a)&eq(oldAgentNo,a)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(generation,a)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(fntId,a)&eq(generation,a)&eq(no,a)").parse()));
	}

	@Test public void test27(){
		MtNode n = new RqlMatcher("[&eq(generation,*)?&eq(agentNo,*)?&eq(oldAgentNo,*)?&eq(channelId,*)?&eq(totalDebtFrom,*)?&eq(totalDebtTo,*)?&eq(statusId,*)?&eq(orderBy,*)]+&eq(fntId,*)").build();
		Assertions.assertFalse(n.match(new Rql("eq(fntId,a)").parse()));
		Assertions.assertTrue(n.match(new Rql("eq(fntId,a)&eq(generation,a)").parse()));
		Assertions.assertTrue(n.match(new Rql("eq(fntId,a)&eq(generation,a)&eq(oldAgentNo,a)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(generation,a)").parse()));
		Assertions.assertFalse(n.match(new Rql("eq(fntId,a)&eq(generation,a)&eq(no,a)").parse()));
	}

	@Test public void test28() {
		MtNode n = new RqlMatcher(":&eq(certnetId,*)[:&eq(certprintId,*)?&{eq,ciLike}(comment,*)?&eq(courseTypeId,*)][:&sort(*)]").build();		
		Assertions.assertTrue(n.match(new Rql("certnetId=1").parse()));		
		Assertions.assertTrue(n.match(new Rql("certnetId=1|comment=1").parse()));		
		Assertions.assertFalse(n.match(new Rql("comment=1").parse()));
		Assertions.assertTrue(n.match(new Rql("certnetId=1&certprintId=1").parse()));
		Assertions.assertFalse(n.match(new Rql("((certnetId=1&certprintId=1)|(certnetId=2&certprintId=2))").parse()));
		Assertions.assertTrue(n.match(new Rql("certnetId=1&((courseTypeId=1&certprintId=1)|(courseTypeId=2&certprintId=2))").parse()));
		Assertions.assertFalse(n.match(new Rql("((certnetId=1&certprintId=1)|(certnetId=2&certprintId=2))&sort(+certnetId)").parse()));
		Assertions.assertTrue(n.match(new Rql("certnetId=1&((courseTypeId=1&certprintId=1)|(courseTypeId=2&certprintId=2))&sort(+certnetId)").parse()));
		Assertions.assertFalse(n.match(new Rql("certnetId=1&((certnetId=1&certprintId=1)|(certnetId=2&certprintId=2))").parse()));
		Assertions.assertFalse(n.match(new Rql("certnetId=1&((certnetId=1&certprintId=1)|(certnetId=2&certprintId=2))&sort(+certnetId)").parse()));
	}

    @Test public void test29() {
      MtNode n = new RqlMatcher("[:&eq(a,*)?&eq(b,*)?&eq(c,*)]").build();
      Assertions.assertTrue(n.match(new Rql("eq(a,1)&(eq(b,1)|eq(c,1))").parse()));
      Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)").parse()));
      Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)&(eq(b,3)|(eq(b,4)&eq(c,5)))").parse()));
      Assertions.assertTrue(n.match(new Rql("eq(a,1)&(eq(b,1)|eq(c,1))").parse()));
      Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)&(eq(b,3)|((eq(b,4)|eq(c,6))&eq(c,5)))").parse()));
      Assertions.assertFalse(n.match(new Rql("eq(a,1)&(eq(d,1)|eq(c,1))").parse()));
    }

    @Test public void test30() {
      MtNode n = new RqlMatcher("[:&eq(a,*)?&eq(b,*)?&eq(c,*)][:&sort(*)]{0-1}").build();
      Assertions.assertTrue(n.match(new Rql("eq(a,1)&(eq(b,1)|eq(c,1))").parse()));
      Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)").parse()));
      Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)&(eq(b,3)|(eq(b,4)&eq(c,5)))").parse()));
      Assertions.assertTrue(n.match(new Rql("eq(a,1)&(eq(b,1)|eq(c,1))").parse()));
      Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)&(eq(b,3)|((eq(b,4)|eq(c,6))&eq(c,5)))").parse()));
      Assertions.assertFalse(n.match(new Rql("eq(a,1)&(eq(d,1)|eq(c,1))").parse()));

      Assertions.assertTrue(n.match(new Rql("eq(a,1)&(eq(b,1)|eq(c,1))&sort(x)").parse()));
      Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)&sort(x)").parse()));
      Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)&(eq(b,3)|(eq(b,4)&eq(c,5)))&sort(x)").parse()));
      Assertions.assertTrue(n.match(new Rql("eq(a,1)&(eq(b,1)|eq(c,1))&sort(x)").parse()));
      Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)&(eq(b,3)|((eq(b,4)|eq(c,6))&eq(c,5)))&sort(x)").parse()));
      Assertions.assertFalse(n.match(new Rql("eq(a,1)&(eq(d,1)|eq(c,1))&sort(x)").parse()));

      Assertions.assertFalse(n.match(new Rql("eq(a,1)&sort(x)&(eq(b,1)|eq(c,1)&sort(x))").parse()));
    }

  @Test public void test31() {
    MtNode n = new RqlMatcher("(/([&{eq,like}(code,*)?&{eq}(agentNo,*)?&like(agentName,*)?&eq(regionId,*)?&eq(categoryId,*)?&eq(ownerId,*)?&sort(*)]))&&:0-1:sort(*)").build();
    Assertions.assertFalse(n.match(new Rql("((code=a&agentNo=00000003&sort(+code))|(code=b&agentNo=00000009&sort(+code)))").parse()));
    Assertions.assertTrue(n.match(new Rql("((code=a&agentNo=00000003)|(code=b&agentNo=00000009&sort(+code)))").parse()));
  }

  @Test public void test32() {
    MtNode n = new RqlMatcher("(eq(month,*)||(lt(month,*)|eq(month,*)))&one()&select(*)[&sort(*)]").build();
    Assertions.assertTrue(n.match(new Rql("(lt(month,1)|eq(month,1))&one()&select(a)").parse()));
    Assertions.assertTrue(n.match(new Rql("eq(month,1)&one()&select(a)").parse()));
    Assertions.assertFalse(n.match(new Rql("lt(month,1)&one()&select(a)").parse()));
  }

}
