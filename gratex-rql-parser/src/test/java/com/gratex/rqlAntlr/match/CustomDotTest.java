package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.match.utils.CustomRegexpValue;
import com.gratex.rqlAntlr.match.utils.CustomValue;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

public class CustomDotTest {

	@Test public void test01(){
		Map<String, MtNode> vars = new HashMap<String, MtNode>(){{
			put("my", new CustomValue() {				
				@Override
				protected boolean match(String v) {
					return "b".equals(v);
				}

                @Override
                public <T> T traverse(MtBuilder<T> b) { return null; }
            });
		}};
		
		MtNode n = new RqlMatcher("eq('a',*my)", vars).build();
		
		Assertions.assertTrue(n.match(new Rql("a=b").parse()));
		Assertions.assertFalse(n.match(new Rql("a=c").parse()));
	}
	
	@Test public void test02(){
		Map<String, MtNode> vars = new HashMap<String, MtNode>(){{
			put("my", new CustomRegexpValue("b"));
		}};
		
		MtNode n = new RqlMatcher("eq('a',*my)", vars).build();
		
		Assertions.assertTrue(n.match(new Rql("a=b").parse()));
		Assertions.assertFalse(n.match(new Rql("a=c").parse()));
	}
	
	@Test public void test03(){
		Map<String, MtNode> vars = new HashMap<String, MtNode>(){{
			put("my", new CustomRegexpValue(".*"));
		}};
		
		MtNode n = new RqlMatcher("eq('a',*my)", vars).build();
		
		Assertions.assertTrue(n.match(new Rql("a=b").parse()));
		Assertions.assertTrue(n.match(new Rql("a=c").parse()));
		
		Assertions.assertFalse(n.match(new Rql("b=c").parse()));
	}
	
	@Test public void test04(){
		Map<String, MtNode> vars = new HashMap<String, MtNode>(){{
			put("my", new CustomRegexpValue(".*"));
		}};
		
		MtNode n = new RqlMatcher("eq(a/my)", vars).build();
		
		Assertions.assertTrue(n.match(new Rql("a=b").parse()));
		Assertions.assertTrue(n.match(new Rql("a=c").parse()));
		
		Assertions.assertFalse(n.match(new Rql("b=c").parse()));
	}
	
	@Test public void test05(){
		MtNode n = new RqlMatcher("select('firstname',*,`as|like`)").build();
		Assertions.assertTrue( n.match( new Rql("select(firstname,a,(as))").parse() ) );		
		Assertions.assertFalse( n.match( new Rql("select(firstname,a,(as1))").parse() ) );		
	}

	@Test public void test06(){
		MtNode n = new RqlMatcher("select(?`[+-]?(x|y|z)`)").build();
		Assertions.assertTrue( n.match( new Rql("select(x,+y)").parse() ) );
		Assertions.assertTrue( n.match( new Rql("select(z,-x,y)").parse() ) );
		Assertions.assertFalse( n.match( new Rql("select(z,w)").parse() ) );
		Assertions.assertFalse( n.match( new Rql("select(w,z)").parse() ) );
	}

}
