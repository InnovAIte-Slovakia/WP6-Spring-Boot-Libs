package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.match.utils.CustomRegexpValue;
import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ITraverse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
  
 public class NewRqlTest {
         
	 private boolean match(String rqlTemplate, String rqlExpression) {
		 Map<String, MtNode> vars = new HashMap<String, MtNode>(){{
				put("date", new CustomRegexpValue(".*"));
				put("date-time", new CustomRegexpValue(".*"));
				put("time", new CustomRegexpValue(".*"));
				
			}};
			
		MtNode n = new RqlMatcher(rqlTemplate, vars).build();
		ITraverse t = new Rql(rqlExpression){
			@Override public IOpType get(String name) { return NewMatchType.get(name); }	 		
	 	}.parse();
	 	return n.match(t);
	 }
	
	//basic
	@Test public void test01() {
	    Assertions.assertTrue(match("sex=*", "sex=M"));
	    Assertions.assertTrue(match("eq(partnerType,*)", "partnerType=P"));
	    Assertions.assertTrue(match("beforeTitle=eq=*", "beforeTitle=12"));	//??
	    Assertions.assertTrue(match("or(eq(partnerType,*),eq(beforeTitle,*))", "partnerType=P|beforeTitle=12"));
	    Assertions.assertFalse(match("or(eq(partnerType,*),eq(beforeTitle,*))", "partnerType=P&beforeTitle=12"));
	    Assertions.assertFalse(match("or(eq(partnerType,*),eq(beforeTitle,*))", "beforeTitle=12"));
	    Assertions.assertTrue(match("eq(sex,*)|eq(beforeTitle,*)", "sex=M|beforeTitle=12"));
	    Assertions.assertTrue(match("in(partnerTypes,*)", "in(partnerTypes,(P,I))"));
	    Assertions.assertTrue(match("out(partnerTypes,*)", "out(partnerTypes,(P,I))"));
	    Assertions.assertTrue(match("ge(changed,*)&le(changed,*)", "ge(changed,1999-04-04T00:00:00.000+02:00)&le(changed,1999-04-09T00:00:00.000+02:00)"));
	    Assertions.assertTrue(match("ge(type,*)|le(type,*)", "ge(type,3)|le(type,5)"));
	}
	
	//optional operator
	@Test public void test02() {
	    Assertions.assertTrue(match("{eq,lt,gt}(a,*)", "a=2"));
	    Assertions.assertTrue(match("{eq,lt,gt}(b,*)", "gt(b,3)"));
	    Assertions.assertTrue(match("{eq,lt,gt}(c,*)", "lt(c,4)"));
	    Assertions.assertFalse(match("{eq,lt,gt}(c,*)", "lt(d,4)"));
	    Assertions.assertTrue(match("{eq,lt,gt}(a,*)&{eq,lt,gt}(b,*)&{eq,lt,gt}(c,*)", "a=2&gt(b,3)&lt(c,4)"));
	    Assertions.assertTrue(match("{eq,lt,gt}(a,*)&{eq,lt,gt}(b,*)&{eq,lt,gt}(c,*)", "gt(b,3)&lt(c,4)&a=2"));
	    Assertions.assertFalse(match("{eq,lt,gt}(a,*)&{eq,lt,gt}(b,*)&{eq,lt,gt}(c,*)", "a=2&lt(c,4)"));
	    Assertions.assertTrue(match("{eq,gt}(a,*)[&{lt,eq}(d,*)?&{lt,gt}(b,*)]", "a=2&lt(d,5)&gt(b,3)"));
	    Assertions.assertTrue(match("{eq,gt}(a,*)[&{lt,eq}(d,*)?&{lt,gt}(b,*)]", "a=2"));
	    Assertions.assertTrue(match("{eq,gt}(a,*)[&{lt,eq}(d,*)?&{lt,gt}(b,*)]", "a=2&gt(b,3)"));
	    Assertions.assertFalse(match("{eq,gt}(a,*)[&{lt,eq}(d,*)?&{lt,gt}(b,*)]", "gt(b,3)"));
	    Assertions.assertTrue(match("a=*[&{lt,eq}(d,*)?&{lt,gt}(b,*)]", "a=2&lt(d,5)&gt(b,3)"));
	    Assertions.assertTrue(match("[|{eq,lt}(a,*)?|{eq,lt,gt}(b,*)?|{eq,lt,gt}(c,*)]+", "a=2|gt(b,3)|lt(c,4)"));
	    Assertions.assertTrue(match("[|{eq,lt}(a,*)?|{eq,lt,gt}(b,*)?|{eq,lt,gt}(c,*)]+", "lt(c,4)"));
	    Assertions.assertTrue(match("a=*&{lt,eq}(a,*)", "a=2&lt(a,2)"));
	}
	
	//optional group
	@Test public void test03() {
		// optional group should be removed
	    Assertions.assertTrue(match("eq(partnerType,*)[&eq(arg1,*)?&eq(arg2,*)]", "partnerType=P"));
	    Assertions.assertTrue(match("eq(partnerType,*)[|eq(arg1,*)?|eq(arg2,*)]", "partnerType=P"));
	    Assertions.assertTrue(match("eq(partnerType,*)[|eq(arg1,*)?|eq(arg2,*)]", "partnerType=P|arg1=3"));
	    Assertions.assertFalse(match("eq(partnerType,*)[|eq(arg1,*)?|eq(arg2,*)]", "arg1=3|arg2=6"));
	    // at least one param in optional group
	    Assertions.assertTrue(match("eq(partnerType,*)[&eq(arg1,*)?&eq(arg2,*)?&eq(sex,*)]+", "partnerType=P&sex=M"));
	    Assertions.assertFalse(match("eq(partnerType,*)[&eq(arg1,*)?&eq(arg2,*)?&eq(sex,*)]+", "partnerType=P"));
	    Assertions.assertTrue(match("eq(partnerType,*)[|eq(arg1,*)?|eq(beforeTitle,*)?|eq(arg2,*)?|eq(sex,*)]+", "partnerType=P|beforeTitle=12|sex=M"));
	    Assertions.assertTrue(match("eq(partnerType,*)[|eq(arg1,*)?|eq(beforeTitle,*)]+[|eq(arg2,*)?|eq(sex,*)]+", "partnerType=P|beforeTitle=12|sex=M"));
	    Assertions.assertFalse(match("eq(partnerType,*)[|eq(arg1,*)?|eq(beforeTitle,*)]+[|eq(arg2,*)?|eq(sex,*)]+", "beforeTitle=12|sex=M"));
	    Assertions.assertFalse(match("eq(partnerType,*)[|eq(arg1,*)?|eq(beforeTitle,*)]+[|eq(arg2,*)?|eq(sex,*)]+", "partnerType=P|sex=M"));
	    Assertions.assertTrue(match("eq(partnerType,*)[|eq(arg1,*)?|eq(beforeTitle,*)]+[|eq(arg2,*)?|eq(sex,*)]+", "partnerType=P|beforeTitle=12|arg1=3|sex=M"));
	    Assertions.assertTrue(match("[|eq(partnerType,*)?|eq(arg1,*)?|eq(arg2,*)?|ge(type,*)?|le(type,*)]+", "partnerType=P|ge(type,3)|le(type,5)"));
	}
	
	//select/collapse/expand
	@Test public void test04() {
	    Assertions.assertTrue(match("select(*)", "select(partId,firstName,surname)"));
	    Assertions.assertTrue(match("collapse(*)", "collapse(*)"));
	    Assertions.assertTrue(match("expand(*)", "expand(addresses,marks)"));
	
	}
	
	//sort
	@Test public void test05() {
		Assertions.assertTrue(match("eq(partnerType,*)[&eq(sex,*)?&sort(*)]", "partnerType=P&sex=M&sort(+sex,-partId)"));
		Assertions.assertTrue(match("sort(*)", "sort(+sex,-partId)"));
	    Assertions.assertTrue(match("eq(partnerType,*)&sort(*)", "partnerType=P&sort(+sex,-partId)"));
	    Assertions.assertTrue(match("eq(partnerType,*)[&sort(*)]", "partnerType=P&sort(+sex,-partId)"));
	    Assertions.assertTrue(match("[&eq(beforeTitle,*)?&eq(sex,*)]+[&eq(partnerType,*)?&sort(*)]", "beforeTitle=12&sex=M&partnerType=P&sort(+sex,-partId)"));
	    Assertions.assertTrue(match("[&beforeTitle=*?&sex=*]+[&partnerType=*?&sort(*)]", "beforeTitle=12&sex=M&partnerType=P&sort(+sex,-partId)"));
	    Assertions.assertTrue(match("[&eq(partnerType,*)?&eq(sex,*)?&sort(*)]", "partnerType=P&sex=M&sort(+sex,-partId)"));
	    Assertions.assertTrue(match("sort(*)", "sort(-col,%2Bcol0,nullLast(-col1),nullFirst(-col2),nullLast(%2Bcol3),nullFirst(%2Bcol4),nullLast(%2Bcol5),nullFirst(%2Bcol6))"));
	    Assertions.assertTrue(match("sort(*)", "sort(*)"));
	    Assertions.assertTrue(match("[&sort(*)]", ""));
	
	}
	
	//resolved - has parameter either true or false or *
	@Test public void test06() {
	    Assertions.assertTrue(match("resolved(false)", "resolved(false)"));
	    Assertions.assertTrue(match("resolved(*)", "resolved(true)"));
	    Assertions.assertTrue(match("[&resolved(*)]", "resolved(true)"));
	}
	
	//eq-extended
	@Test public void test07() throws UnsupportedEncodingException {
	    Assertions.assertTrue(match("[&eqex(nonExistingProp,*,(as))]", ""));
	    Assertions.assertTrue(match("eqex(firstname,*,(as))", "eqex(firstname," + URLEncoder.encode("Katarína", StandardCharsets.UTF_8) + ",(as))"));
	    Assertions.assertTrue(match("eqex(city,*,(like))", "eqex(city,Br,(like))"));
	    Assertions.assertTrue(match("eqex(city,*,(trim))", "eqex(city,Br,(trim))"));
	    Assertions.assertTrue(match("eqex(firstname,*,(cs,ai,trim,like))", "eqex(firstname," + URLEncoder.encode("Katarína", StandardCharsets.UTF_8) + ",(cs,ai,trim,like))"));
	}
	
	//date-formatter
	@Test public void test08() throws UnsupportedEncodingException {
	    Assertions.assertTrue(match("[&eq(nonExistingProp,*date)]", ""));
	    Assertions.assertTrue(match("eq(dateOfBirth,*date)", "dateOfBirth=1999-09-10"));
	    Assertions.assertTrue(match("eq(dateOfBirth,*date-time)", "dateOfBirth=1999-09-10" + URLEncoder.encode("T20:10:30.000+02:00", StandardCharsets.UTF_8)));
	    Assertions.assertTrue(match("eq(dateOfBirth,*date-time)", "dateOfBirth=1999-09-10" + URLEncoder.encode("T00:00:00.000+02:00", StandardCharsets.UTF_8)));
	    Assertions.assertTrue(match("eq(dateOfBirth,*time)", "dateOfBirth=" + URLEncoder.encode("T20:10:30.000", StandardCharsets.UTF_8)));
	
	}
	
	//encoding
	@Test public void test09() throws UnsupportedEncodingException {
	    Assertions.assertTrue(match("birth=*", "birth=" + URLEncoder.encode("1999-09-10T20:10:30.000+02:00", StandardCharsets.UTF_8)));
	    Assertions.assertTrue(match("smp=*", "smp=" + URLEncoder.encode("क", StandardCharsets.UTF_8)));
	    Assertions.assertTrue(match("eq(smp,*)", "smp=" + URLEncoder.encode("क", StandardCharsets.UTF_8)));
	    Assertions.assertTrue(match("percent=*", "percent=" + URLEncoder.encode("100%", StandardCharsets.UTF_8)));
	    Assertions.assertTrue(match("zaba=*", "zaba=" + URLEncoder.encode("Žaba Ťava Vôl", StandardCharsets.UTF_8)));
	    Assertions.assertTrue(match("sort(*)", "sort(" + URLEncoder.encode("+Žaba", StandardCharsets.UTF_8) + ")"));
	
	}

	@Test public void test10() {
		MtNode n = new RqlMatcher("eq(lobId,*)[&in(branchId,*)?&eq(arrange,*)?&eq(personalNum,*)?&{eq,ciLike}(regNumber,*)?&{eq,ciLike}(firstName,*)?&{eq,ciLike}(name,*)?&{eq,ciLike}(agentNo,*)?&{eq,ciLike}(quoteExtRef,*)?&{eq,ciLike}(cisib,*)?&eq(freqId,*)?&eq(modeId,*)?&sort(*)]").build();
        Assertions.assertFalse(n.match(new Rql("(eq(lobId,4)&in(branchId,(28)))|(eq(lobId,4)&in(branchId,(28)))").parse()));
	}
	
	@Test public void test11() {
		MtNode n = new RqlMatcher(":|eq(a,*)[&eq(b,*)?&eq(c,*)]").build();
		Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)|eq(a,1)&eq(c,1)").parse()));
        Assertions.assertTrue(n.match(new Rql("eq(a,1)|eq(a,1)&eq(c,1)").parse()));
        Assertions.assertTrue(n.match(new Rql("or(and(eq(a,1),eq(b,1)),and(eq(a,1),eq(c,1)))").parse()));
        Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(e,1)|eq(a,1)&eq(c,1)").parse()));
        Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)&eq(c,1)").parse()));
        Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,1)|eq(c,1)").parse()));
        Assertions.assertFalse(n.match(new Rql("or(eq(a,1),eq(b,1),eq(c,1))").parse()));
        Assertions.assertTrue(n.match(new Rql("and(eq(a,1),eq(b,1),eq(c,1))").parse()));
	}
	
	@Test public void test12() {
		MtNode n = new RqlMatcher(":&eq(a,*)[&eq(b,*)?&eq(c,*)]").build();
        Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)&eq(c,1)").parse()));
	}
	
	@Test public void test13() {
		MtNode n = new RqlMatcher(":|eq(a,*)[&eq(b,*)?&eq(c,*)]").build();
        Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)&eq(c,1)").parse()));
        Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,1)&eq(c,1)").parse()));
	}

     @Test public void test14() {
         MtNode n = new RqlMatcher(":|eq(a,*)[&eq(b,*)][:|sort(*)]").build();
         Assertions.assertTrue(n.match(new Rql("eq(a,1)|eq(a,2)&sort(x)").parse()));

         Assertions.assertTrue(n.match(new Rql("eq(a,1)|sort(x)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)|sort(x)").parse()));

         Assertions.assertTrue(n.match(new Rql("eq(a,1)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)").parse()));

         Assertions.assertTrue(n.match(new Rql("eq(a,1)|eq(a,2)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)|eq(a,2)&eq(b,3)").parse()));

         Assertions.assertTrue(n.match(new Rql("eq(a,1)|eq(a,2)|sort(x)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)|eq(a,2)&eq(b,3)|sort(x)").parse()));

         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)|eq(a,2)&eq(b,3)&sort(x)").parse()));

         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,2)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,2)|sort(x)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,2)&sort(x)").parse()));
     }

     @Test public void test15() {
         MtNode n = new RqlMatcher(":|eq(a,*)[&eq(b,*)][:|sort(*)]+").build();
         Assertions.assertTrue(n.match(new Rql("eq(a,1)|eq(a,2)&sort(x)").parse()));

         Assertions.assertTrue(n.match(new Rql("eq(a,1)|sort(x)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)|sort(x)").parse()));

         Assertions.assertFalse(n.match(new Rql("eq(a,1)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,2)").parse()));

         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(a,2)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,2)|eq(a,2)&eq(b,3)").parse()));

         Assertions.assertTrue(n.match(new Rql("eq(a,1)|eq(a,2)|sort(x)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)|eq(a,2)&eq(b,3)|sort(x)").parse()));

         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)|eq(a,2)&eq(b,3)&sort(x)").parse()));

         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,2)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,2)|sort(x)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,2)&sort(x)").parse()));
     }

     @Test public void test16() {
         MtNode n = new RqlMatcher(":|eq(a,*)[&eq(b,*)][:|sort(x)?|sort(y)]{1-2}").build();
         Assertions.assertTrue(n.match(new Rql("eq(a,1)|eq(a,2)&sort(x)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)|eq(a,2)&sort(y)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)|eq(a,2)&sort(y)&sort(x)").parse()));

         Assertions.assertTrue(n.match(new Rql("eq(a,1)|sort(x)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)|sort(x)&sort(y)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)|sort(x)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)|sort(x)&sort(y)").parse()));

         Assertions.assertFalse(n.match(new Rql("eq(a,1)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&sort(y)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,2)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)&sort(y)").parse()));

         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(a,2)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)|eq(a,2)&sort(y)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,2)|eq(a,2)&eq(b,3)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)|eq(a,2)&eq(b,3)&sort(y)").parse()));

         Assertions.assertTrue(n.match(new Rql("eq(a,1)|eq(a,2)|sort(x)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)|eq(a,2)|sort(x)&sort(y)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)|eq(a,2)&eq(b,3)|sort(x)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)|eq(a,2)&eq(b,3)|sort(x)&sort(y)").parse()));

         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)|eq(a,2)&eq(b,3)&sort(x)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)|eq(a,2)&eq(b,3)&sort(x)&sort(y)").parse()));

         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,2)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,2)&sort(y)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,2)|sort(x)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,2)|sort(x)&sort(y)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,2)&sort(x)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,2)&sort(x)&sort(y)").parse()));
     }

     @Test public void test17() {
         MtNode n = new RqlMatcher(":|eq(a,*)[&eq(b,*)?&eq(c,*)]+[&eq(d,*)?&eq(e,*)]+").build();
         Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,1)&eq(c,1)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,1)&eq(c,1)").parse()));

         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)&eq(c,1)&eq(e,1)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)|(eq(b,1)&eq(c,1)&eq(d,1))").parse()));
     }

     @Test public void test18() {
         MtNode n = new RqlMatcher(":&eq(a,*)[:&eq(b,*)?&eq(c,*)]{2}").build();
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)&eq(c,1)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)|eq(b,1)&eq(c,1)").parse()));

         Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(c,1)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,1)&eq(c,1)&eq(e,1)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)|(eq(b,1)&eq(c,1)&eq(d,1))").parse()));
     }

     @Test public void test19() {
         MtNode n = new RqlMatcher(":|eq(a,*)[:|eq(b,*)?|eq(c,*)]+").build();
         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)&eq(c,1)").parse()));
     }

     @Test public void test20() {
         MtNode n = new RqlMatcher(":|eq(a,*)[:|eq(b,*)?|eq(c,*)]+[:|eq(d,*)?|eq(e,*)]+").build();
         Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,1)&eq(c,1)").parse()));
         Assertions.assertFalse(n.match(new Rql("eq(a,1)|eq(b,1)&eq(c,1)").parse()));

         Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)&eq(c,1)&eq(e,1)").parse()));
         Assertions.assertTrue(n.match(new Rql("eq(a,1)|(eq(b,1)&eq(c,1)&eq(d,1))").parse()));
     }
     
     @Test public void test21() {
       MtNode n = new RqlMatcher(":|(eq(lobId,*)&eq(ptrPkgId,*)&eq(effFrom,*))[:|in(branchId,*)?|eq(arrange,*)?|eq(personalNum,*)?|{eq,ciLike}(regNumber,*)?|{eq,ciLike}(firstName,*)?|{eq,ciLike}(name,*)?|{eq,ciLike}(agentNo,*)?|{eq,ciLike}(quoteExtRef,*)?|{eq,ciLike}(cisib,*)?|eq(freqId,*)?|eq(modeId,*)][:|sort(*)]{0-1}").build();
       Assertions.assertFalse(n.match(new Rql("eq(ptrPkgId,1)&eq(effFrom,1)").parse()));
       Assertions.assertFalse(n.match(new Rql("eq(lobId,1)&eq(effFrom,1)&sort(a)").parse()));
       
       Assertions.assertTrue(n.match(new Rql("eq(lobId,1)&eq(ptrPkgId,1)&eq(effFrom,1)").parse()));       
       Assertions.assertTrue(n.match(new Rql("eq(lobId,1)&eq(ptrPkgId,1)&eq(effFrom,1)&sort(a)").parse()));
       
       Assertions.assertTrue(n.match(new Rql("eq(lobId,1)&eq(ptrPkgId,1)&eq(effFrom,1)|eq(lobId,2)&eq(ptrPkgId,2)&eq(effFrom,2)").parse()));
       Assertions.assertTrue(n.match(new Rql("eq(lobId,1)&eq(ptrPkgId,1)&eq(effFrom,1)|eq(lobId,2)&eq(ptrPkgId,2)&eq(effFrom,2)&sort(a)").parse()));
       
       // -
       Assertions.assertTrue(n.match(new Rql("eq(lobId,1)&eq(ptrPkgId,1)&eq(regNumber,0)&eq(effFrom,1)").parse()));       
       Assertions.assertTrue(n.match(new Rql("eq(lobId,1)&eq(ptrPkgId,1)&eq(effFrom,1)&sort(a)&eq(regNumber,0)").parse()));
       
       Assertions.assertTrue(n.match(new Rql("eq(lobId,1)&eq(ptrPkgId,1)&eq(effFrom,1)&eq(regNumber,0)|eq(lobId,2)&eq(ptrPkgId,2)&eq(effFrom,2)").parse()));
       Assertions.assertTrue(n.match(new Rql("eq(lobId,1)&eq(ptrPkgId,1)&eq(effFrom,1)|eq(lobId,2)&eq(ptrPkgId,2)&eq(regNumber,0)&eq(effFrom,2)&sort(a)").parse()));
       
   }
     
     @Test public void test22() {
       MtNode n = new RqlMatcher(":|eq(a,*)[:&eq(b,*)?&eq(c,*)]").build();
       Assertions.assertTrue(n.match(new Rql("eq(a,1)&(eq(b,1)|eq(c,1))").parse()));
       Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)").parse()));
       Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)&(eq(b,3)|(eq(b,4)&eq(c,5)))").parse()));       
       Assertions.assertTrue(n.match(new Rql("eq(a,1)&(eq(b,1)|eq(c,1))").parse()));
       
       Assertions.assertFalse(n.match(new Rql("eq(a,1)&(eq(d,1)|eq(c,1))").parse()));
       
       Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,2)&(eq(b,3)|((eq(b,4)|eq(c,6))&eq(c,5)))").parse()));
   }
     
     @Test public void test23() {
       MtNode n = new RqlMatcher(":|eq(a,*)[:&eq(b,*)?&eq(c,*)][:|sort(*)]").build();
       Assertions.assertTrue(n.match(new Rql("eq(a,1)&(eq(b,1)|eq(c,1))&sort(x)").parse()));
       Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)&sort(x)").parse()));
       Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,2)&(eq(b,3)|(eq(b,4)&eq(c,5)))&sort(x)").parse()));       
       Assertions.assertTrue(n.match(new Rql("eq(a,1)&(eq(b,1)|eq(c,1))&sort(x)").parse()));
       
       Assertions.assertFalse(n.match(new Rql("eq(a,1)&(eq(d,1)|eq(c,1))&sort(x)").parse()));
       
       Assertions.assertFalse(n.match(new Rql("eq(a,1)&eq(b,2)&(eq(b,3)|((eq(b,4)|eq(c,6))&eq(c,5)))&sort(x)").parse()));
   }

 @Test public void test24() {
     MtNode n = new RqlMatcher("/(eq(a,*)||eq(b,*)||eq(c,*)||sort(*))").build();

     Assertions.assertTrue(n.match(new Rql("eq(a,1)").parse()));
     Assertions.assertFalse(n.match(new Rql("eq(d,1)").parse()));

     Assertions.assertTrue(n.match(new Rql("eq(a,1)&sort(a)").parse()));
     Assertions.assertFalse(n.match(new Rql("eq(d,1)&sort(a)").parse()));

     Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)").parse()));
     Assertions.assertFalse(n.match(new Rql("eq(d,1)&eq(b,1)").parse()));

     Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)&sort(a)").parse()));
     Assertions.assertFalse(n.match(new Rql("eq(d,1)&eq(b,1)&sort(a)").parse()));

     Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)|eq(c,1)").parse()));
     Assertions.assertFalse(n.match(new Rql("eq(d,1)&eq(b,1)|eq(c,1)").parse()));

     Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)|eq(c,1)&sort(a)").parse()));
     Assertions.assertFalse(n.match(new Rql("eq(d,1)&eq(b,1)|eq(c,1)&sort(a)").parse()));

 }

    @Test
    public void test25() {
        MtNode n = new RqlMatcher("[:&eq(a,*)?&eq(b,*)?&eq(c,*)][+&sort(*)]").build();

        Assertions.assertFalse(n.match(new Rql("eq(a,1)&(eq(b,1)&sort(a)|eq(c,1))").parse()));

        Assertions.assertTrue(n.match(new Rql("eq(a,1)").parse()));
        Assertions.assertFalse(n.match(new Rql("eq(d,1)").parse()));

        Assertions.assertTrue(n.match(new Rql("eq(a,1)&sort(a)").parse()));
        Assertions.assertFalse(n.match(new Rql("eq(d,1)&sort(a)").parse()));

        Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)").parse()));
        Assertions.assertFalse(n.match(new Rql("eq(d,1)&eq(b,1)").parse()));

        Assertions.assertTrue(n.match(new Rql("eq(a,1)&eq(b,1)&sort(a)").parse()));
        Assertions.assertFalse(n.match(new Rql("eq(d,1)&eq(b,1)&sort(a)").parse()));

        Assertions.assertTrue(n.match(new Rql("eq(a,1)&(eq(b,1)|eq(c,1))").parse()));
        Assertions.assertFalse(n.match(new Rql("eq(d,1)&eq(b,1)|eq(c,1)").parse()));

        Assertions.assertTrue(n.match(new Rql("eq(a,1)&(eq(b,1)|eq(c,1))&sort(a)").parse()));
        Assertions.assertFalse(n.match(new Rql("eq(d,1)&eq(b,1)|eq(c,1)&sort(a)").parse()));

     }

}
