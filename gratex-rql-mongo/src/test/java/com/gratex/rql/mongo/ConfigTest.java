package com.gratex.rql.mongo;

import com.gratex.rqlAntlr.conf.ConfigLoader;
import org.gtx.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ConfigTest {

	@Test public void test01() throws Exception{
		Config a = new ConfigLoader().load("pa.policy.policy-node");
		Config b = new ConfigLoader().load("pa.policy.policy");
		assertEquals(a, b);
//		Object o = a.get(new Path("applicabilityConditions.operator"));
//		System.out.println(o);
	}
	
}
