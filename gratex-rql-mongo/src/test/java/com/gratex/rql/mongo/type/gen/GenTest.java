package com.gratex.rql.mongo.type.gen;

import com.gratex.rqlAntlr.mongo.conf.FieldInfo;
import com.gratex.rqlAntlr.mongo.conf.TypeInfo;
import com.gratex.rqlAntlr.mongo.conf.TypeInfoCache;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GenTest {

	@Test public void test(){
		TypeInfo t = TypeInfoCache.get(Obj.class);

		TypeInfo kv = t.property("kv").typeInfo();
		assertEquals(KeyVal.class, kv.typeClass());
		
		TypeInfo key = kv.property("key").typeInfo();
		assertEquals(Integer.class, key.typeClass());
		
		TypeInfo val = kv.property("val").typeInfo();
		assertEquals(String.class, val.typeClass());
		
		FieldInfo o = t.path("abc");
		assertEquals(List.class, o.memberClass());
	}
	
}
