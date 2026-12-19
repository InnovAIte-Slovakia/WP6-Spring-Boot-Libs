package com.gratex.rqlAntlr.javaBuilder;

import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.printBuilder.PrintBuilder;
import org.junit.jupiter.api.Test;

import static com.gratex.rqlAntlr.builder.JavaRql.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class BuildTest {

	@Test public void test01() throws Exception {
		ITraverse t = and(eq("a", 1), eq("b", 2)).build();
		assertNotNull(t);
	}
	
	@Test public void test02() throws Exception {
		ITraverse t = exists("a").build();
		assertNotNull(t);
	}
	
	@Test public void test03() throws Exception {
		ITraverse t = exists("a", false).build();
		assertNotNull(t);
		assertEquals("{exists:[a, {bool->false}]}", t.traverse(new PrintBuilder()).toString());		
	}
	
}
