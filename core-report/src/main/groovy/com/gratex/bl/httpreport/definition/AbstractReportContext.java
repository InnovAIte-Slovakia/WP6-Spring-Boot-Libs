package com.gratex.bl.httpreport.definition;

import java.util.Map;

public abstract class AbstractReportContext implements ReportContext{

    final Map parameterValues;

    public AbstractReportContext(Map parameterValues) {
        this.parameterValues = parameterValues;
    }

    @Override
    public Map parameterValues() {
        return parameterValues;
    }

}
