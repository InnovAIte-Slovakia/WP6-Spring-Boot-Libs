package com.gratex.bl.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class BuildControllerInfo{

    @Autowired
    Map<String, JsonRestRead> reads;

    Map<String, JsonRestRead> read;

    public synchronized Map<String, JsonRestRead> readOnly(){
        if(read == null && reads != null){
            read = new HashMap<>();
            for(Map.Entry<String, JsonRestRead> r : reads.entrySet()){
                if(r.getValue() instanceof JsonRestCreate) continue;
                if(r.getValue() instanceof JsonRestDelete) continue;
                if(r.getValue() instanceof JsonRestUpdate) continue;
                read.put(r.getKey(), r.getValue());
            }
        }
        return read;
    }

}
