package com.gratex.rqlAntlr.match.toJson;

import com.gratex.rqlAntlr.match.MtNode;
import com.gratex.rqlAntlr.match.RqlMatcher;
import com.gratex.rqlAntlr.match.builder.JsonBuilder;
import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.ITerm;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

public class ToJsonTest {

    @Test public void test01(){
        MtNode n = new RqlMatcher("or(eq('a','1'),and(eq('b','2'),eq('c','3')))").build();
        System.out.println(JsonBuilder.traverse(n));
    }

    @Test public void test02(){
        Map<String, MtNode> custom = new HashMap<>();
        custom.put("date-time", new MtNode() {
            @Override public boolean match(ITerm t) { return false; }
            @Override public <T> T traverse(MtBuilder<T> b) { return null; }
        });
        MtNode n = new RqlMatcher("eq(endFrom,*date-time)", custom).build();
        System.out.println(JsonBuilder.traverse(n));
    }

}
