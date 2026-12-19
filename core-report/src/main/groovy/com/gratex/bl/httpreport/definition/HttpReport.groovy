package com.gratex.bl.httpreport.definition

import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic

import java.util.function.Predicate

@CompileStatic
interface HttpReport extends Report {

    List<String> categories()

    LocalizedString name()
    String requestName(Map parameterValues)
    Map<String, Map> reportParameters()
    String filename(Map parameterValues)
    Map<String,Predicate<Map>> inputCombinations()

}