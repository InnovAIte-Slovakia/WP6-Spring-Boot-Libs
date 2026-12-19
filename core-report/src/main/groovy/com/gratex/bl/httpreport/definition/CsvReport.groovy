package com.gratex.bl.httpreport.definition

import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVPrinter


abstract class CsvReport implements Report {

    @Override
    void process(ReportContext context, OutputStream outputStream) {
        Map parameterValues = context.parameterValues()

        new CSVPrinter(
                new OutputStreamWriter(outputStream, charsetName),
                CSVFormat.EXCEL.withDelimiter(delimiter)
        ).withCloseable {
            generateCsv(parameterValues, it)
        }
    }

    String getCharsetName() {
        return 'utf8'
    }

    char getDelimiter() {
        ';' as char
    }

    @Override
    String outputMediaType(Map parameterValues) {
        'text/csv'
    }

    @Override
    String outputType(Map parameterValues) {
        'csv'
    }

    abstract void generateCsv(Map parameterValues, CSVPrinter printer)

}