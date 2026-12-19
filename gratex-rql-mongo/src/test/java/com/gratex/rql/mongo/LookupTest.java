package com.gratex.rql.mongo;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.mongo.MongoBuilder;
import org.junit.jupiter.api.Test;

public class LookupTest {

    @Test
    public void test01() throws Exception {
        MongoBuilder b = new MongoBuilder();
        Object o = new Rql("exists(milestone)&lookup(milestone,ne(dueDate,2017-01-01),sort(dueDate))&sort(abc)").traverse(b);
        System.out.println(o);
        System.out.println(b.getSort());
        System.out.println(b.getLookup().get(0).getSort());
    }

}
