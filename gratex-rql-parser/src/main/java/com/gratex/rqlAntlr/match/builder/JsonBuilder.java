package com.gratex.rqlAntlr.match.builder;

import com.gratex.rqlAntlr.match.MtNode;
import groovy.json.JsonOutput;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class JsonBuilder implements MtBuilder<Map<String, Object>> {

    @Override
    public Map<String, Object> create(MtNode n, String nm) {
        HashMap<String, Object> m =  new LinkedHashMap<>();
        if(nm != null) m.put("_type", nm);
        return m;
    }

    @Override
    public void addProperty(Map<String, Object> o, String name, Object value) {
        o.put(name, value);
    }

    public static String traverse(MtNode n){
        Object o = n.traverse(new JsonBuilder());
        return JsonOutput.prettyPrint(JsonOutput.toJson(o));
    }
}
