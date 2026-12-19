package com.gratex.bl.httpreport.definition

import com.gratex.bl.xlsx.StreamXlsx

abstract class XlsxReport implements Report {

    @Override
    void process(ReportContext context, OutputStream outputStream) {
        Map parameterValues = context.parameterValues()
        InputStream template = getTemplate(parameterValues)

        if (template == null) {
            throw new IllegalArgumentException("No template found for report ${getClass().getSimpleName()}")
        }

        new StreamXlsx(getTemplate(parameterValues)).withCloseable (stream-> {
            generateXlsx(parameterValues, stream)
            stream.write(outputStream)
        })
    }

    @Override
    String outputMediaType(Map parameterValues) {
        'application/vnd.ms-excel'
    }

    @Override
    String outputType(Map parameterValues) {
        'xlsx'
    }

    abstract InputStream getTemplate(Map parameterValues)

    abstract generateXlsx(Map parameterValues, StreamXlsx xlsx)

}
