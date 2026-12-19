package com.gratex.bl.test

import groovy.json.JsonOutput
import groovy.transform.CompileStatic

@CompileStatic
class TestPrint {
    static String printJson(Object value){
        String json = JsonOutput.toJson(value)
        String pretty = JsonOutput.prettyPrint(json)
        println ( pretty )
        return pretty
    }
}
