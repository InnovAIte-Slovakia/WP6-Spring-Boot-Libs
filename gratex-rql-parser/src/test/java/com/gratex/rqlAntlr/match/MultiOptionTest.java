package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.Rql;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class MultiOptionTest {

	@Test public void test01(){
		MtNode n = new RqlMatcher("eq(a,*)&eq(b,*)[&eq(c,*)?&eq(d,*)]+[&eq(e,*)]").build();
		Assertions.assertTrue(n.match(new Rql("a=1&b=2&c=3").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&b=2&d=3").parse()));				
		Assertions.assertTrue(n.match(new Rql("a=1&b=2&c=3&d=3").parse()));		
		Assertions.assertTrue(n.match(new Rql("a=1&b=2&c=3&e=4").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&b=2&d=3&e=4").parse()));		
		Assertions.assertTrue(n.match(new Rql("a=1&b=2&c=3&d=3&e=4").parse()));
		
		Assertions.assertFalse(n.match(new Rql("a=1&b=2&c=3&x=y").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&b=2&d=3&x=y").parse()));				
		Assertions.assertFalse(n.match(new Rql("a=1&b=2&c=3&d=3&x=y").parse()));		
		Assertions.assertFalse(n.match(new Rql("a=1&b=2&c=3&e=4&x=y").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&b=2&d=3&e=4&x=y").parse()));		
		Assertions.assertFalse(n.match(new Rql("a=1&b=2&c=3&d=3&e=4&x=y").parse()));
		
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2").parse()));				
		Assertions.assertFalse(n.match(new Rql("a=1&b=2").parse()));		
		Assertions.assertFalse(n.match(new Rql("a=1&b=2&e=5").parse()));		
		Assertions.assertFalse(n.match(new Rql("a=1&c=3").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2&d=3").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&c=3&d=3&e=4").parse()));
	}
		
	@Test public void test02(){
		MtNode n = new RqlMatcher("eq(lobId,*)&eq(fntId,*)[&eq(uqPolicyId,*)?&eq(policyNumber,*)?&eq(branchId,*)?&eq(divisionId,*)?&eq(dateAnnualFrom,*)?&eq(dateAnnualTo,*)]+[&eq(inWip,*)?&eq(effDate,*)?&sort(*)]").build();
		Assertions.assertTrue(n.match(new Rql("lobId=4&fntId=1447&policyNumber=8010021238").parse()));
	}
	
	@Test public void test03(){
		MtNode n = new RqlMatcher("[&eq(lobId,*)]+[&eq(fntId,*)]+[&eq(uqPolicyId,*)?&eq(policyNumber,*)?&eq(branchId,*)?&eq(divisionId,*)?&eq(dateAnnualFrom,*)?&eq(dateAnnualTo,*)]+[&eq(inWip,*)?&eq(effDate,*)?&sort(*)]").build();
		Assertions.assertTrue(n.match(new Rql("lobId=4&fntId=1447&policyNumber=8010021238").parse()));
	}
	
	@Test public void test04(){
		MtNode n = new RqlMatcher("eq(a,*)[&eq(c,*)?&eq(d,*)]+[&eq(e,*)]").build();
		Assertions.assertTrue(n.match(new Rql("a=1&c=3").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&d=3").parse()));				
		Assertions.assertTrue(n.match(new Rql("a=1&c=3&d=3").parse()));		
		Assertions.assertTrue(n.match(new Rql("a=1&c=3&e=4").parse()));
		Assertions.assertTrue(n.match(new Rql("a=1&d=3&e=4").parse()));		
		Assertions.assertTrue(n.match(new Rql("a=1&c=3&d=3&e=4").parse()));
		
		Assertions.assertFalse(n.match(new Rql("a=1&c=3&x=y").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&d=3&x=y").parse()));				
		Assertions.assertFalse(n.match(new Rql("a=1&c=3&d=3&x=y").parse()));		
		Assertions.assertFalse(n.match(new Rql("a=1&c=3&e=4&x=y").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&d=3&e=4&x=y").parse()));		
		Assertions.assertFalse(n.match(new Rql("a=1&c=3&d=3&e=4&x=y").parse()));
		
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));
		Assertions.assertFalse(n.match(new Rql("b=2").parse()));				
		Assertions.assertFalse(n.match(new Rql("a=1&b=2").parse()));		
		Assertions.assertFalse(n.match(new Rql("a=1&e=5").parse()));				
	}
	
}
