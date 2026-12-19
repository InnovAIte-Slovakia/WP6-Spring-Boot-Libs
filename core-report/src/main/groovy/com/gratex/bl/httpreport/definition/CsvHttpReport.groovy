package com.gratex.bl.httpreport.definition

import java.util.function.Predicate

abstract class CsvHttpReport extends CsvReport implements HttpReport {

    @Override
    Map<String, Predicate<Map>> inputCombinations() { return null }


    @Override
    String requestName(Map parameterValues) {
        return name().toString()
    }
}
