package com.gratex.bl.httpreport.definition

import java.util.function.Predicate

abstract class OutputChoosableHttpReport implements HttpReport {


    Map<String, Report> partials
    List<Map> outListItems
    Report defaultReport
    String defaultOutType

    /**
     * Create a multi-output report where the output is choosable
     * Parameters to constructors are "partial reports", which describe how to choose which report to generate based on params
     * Example of usage:
     *
     * class MyReport extends OutputChoosableHttpReport {
     *
     *     MyReport() {
     *         super(
     *              [
     *                  outputType: 'csv', // code of the output type item
     *                  outputTypeName: 'CSV', // name of the output type item, if missing defaults to its code
     *                  report: new MyCSVReport() // the actual report instance,
     *              ],
     *              [
     *                  outputType: 'xlsx',
     *                  outputTypeName: 'XLSX',
     *                  report: new MyXLSXReport()
     *              ]
     *         )
     *     }
     *
     * }
     *
     * For the first parameter, the report instance needs to be an instance of HttpReport to allow for parameter definitions.
     * For the other parameters, a Report instance is sufficient.
     *
     * @param defaultPartial
     * @param otherPartials
     */
    OutputChoosableHttpReport(Map defaultPartial, List<Map> otherPartials) {
        List<Map> allPartials = [ defaultPartial ] + otherPartials

        defaultOutType = defaultPartial.outputType as String
        defaultReport = defaultPartial.report as Report

        partials = allPartials.collectEntries {

            if (!(it.outputType instanceof String)) {
                throw new IllegalArgumentException("outputType for report ${getClass().getSimpleName()} not instanceof String")
            }

            if (!(it.report instanceof Report)) {
                throw new IllegalArgumentException(("report for report ${getClass().getSimpleName()} not instanceof Report"))
            }

            [ it.outputType, it.report ]
        }
        this.outListItems = allPartials.collect { [ code: it.outputType, name: it.outputTypeName ?: it.outputType ] }
    }

    Report getChosenReport(Map parameterValues) {
        if (!(parameterValues._outputType instanceof String)) {
            throw new IllegalArgumentException("Missing _outputType in report parameters for report ${getClass().getSimpleName()}")
        }

        Report report = partials[parameterValues._outputType as String]

        if (!(report instanceof Report)) {
            throw new IllegalStateException("Missing outputType ${parameterValues._outputType} for report ${getClass().getSimpleName()}")
        }

        report
    }

    @Override
    void process(String reportCode, Map parameterValues, OutputStream outputStream) {
        getChosenReport(parameterValues).process(reportCode, parameterValues, outputStream)
    }

    @Override
    final Map reportParameters() {
        parameters() + [
            _outputType: [ name: 'Output type', uiComponent: 'dropDown', items: outListItems, default: defaultOutType, required: true ]

        ]
    }

    abstract Map parameters()

    @Override
    String outputMediaType(Map parameterValues) {
        getChosenReport(parameterValues).outputMediaType(parameterValues)
    }

    @Override
    String outputType(Map parameterValues) {
        getChosenReport(parameterValues).outputType(parameterValues)
    }

    @Override
    Map<String, Predicate<Map>> inputCombinations() { return null }

    @Override
    String requestName(Map parameterValues) {
        return name().toString()
    }
}
