package com.gratex.rqlAntlr.javaBuilder;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.model.ITraverse;
import org.junit.jupiter.api.Test;

import static com.gratex.rqlAntlr.builder.JavaRql.and;
import static com.gratex.rqlAntlr.builder.JavaRql.eq;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class JavaRqlTest {

	@Test public void test01(){
		ITraverse r = new Rql("sort(x)").parse();
		ITraverse t = and(eq("a", 1), r).build();
		assertEquals("eq(a,number:1)&sort(x)", t.toString());
	}
	
}
