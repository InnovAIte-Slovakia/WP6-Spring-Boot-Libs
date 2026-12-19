package com.gratex.bl.httpreport.definition;

import com.gratex.bl.interfaces.EntityContext;
import java.io.OutputStream;
import java.util.Map;

public interface Report {

    ReportContext createReportContext(String reportCode, Map parameterValues, OutputStream outputStream);

    default void process(String reportCode, Map parameterValues, OutputStream outputStream) {
        ReportContext c = createReportContext(reportCode, parameterValues, outputStream);
        process(c, outputStream);
    }
    void process(ReportContext context, OutputStream outputStream);

    String outputMediaType(Map parameterValues);
    String outputType(Map parameterValues);
    default void validate(EntityContext ctx, Map parameterValues) {}

}