package com.gratex.rql.mongo;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.xpath.XEvalBuilder;
import org.junit.jupiter.api.Test;

public class BuildTests {

    @Test
    public void test01() throws Exception{
        Object o = new Rql("rlike(a,1,i)").traverse(new XEvalBuilder());
        System.out.println(o);
    }

}
