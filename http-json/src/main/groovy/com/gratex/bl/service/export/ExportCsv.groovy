package com.gratex.bl.service.export

import com.gratex.bl.context.CoreRuleContext
import com.gratex.bl.dsl.*
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.FindOptions
import com.gratex.bl.object.MapExt
import com.gratex.bl.service.JsonEntityService
import com.gratex.bl.util.MapPathResolver
import com.gratex.bl.util.StringUtils
import com.gratex.bl.write.CsvWrite
import com.gratex.bl.write.DataWrite
import com.gratex.bl.write.HeaderColumn
import com.gratex.bl.write.XlsxWrite
import com.gratex.rqlAntlr.mongo.Lookup
import com.mongodb.client.model.Projections
import groovy.transform.CompileStatic
import jakarta.servlet.ServletOutputStream
import jakarta.servlet.http.HttpServletResponse
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.QuoteMode
import org.bson.Document

import java.util.function.Function

@CompileStatic
class ExportCsv implements Runnable {
    enum Format {
        CSV, XLSX
    }

    public static final String formatKey = "com.gratex.bl.service.export.ExportCsv.format"

    JsonEntityService.RqlResult rqlResult
    FindOptions options

    Function<Map, List<MapExt>> transform

    static class ColumnInfo {
        List<String> path
        DslProperty property
        Map<String, DslModelItem> resolveProps
        DslReference ref

    }

    ExportCsv(JsonEntityService.RqlResult rqlResult) {
        this(rqlResult, null)
    }

    ExportCsv(JsonEntityService.RqlResult rqlResult, FindOptions options, Function<Map, List<MapExt>> transform = null) {
        this.rqlResult = rqlResult
        this.options = options
        this.transform = transform
    }

    String getPropertyLabel(String propId, DslModelItem prop, EntityRepository mainRepo, TransactionContext ctx) {
        if (mainRepo != null) {
            String result = mainRepo.translate(propId, ctx)
            if (!result.is(propId))
                return result
        }
        return prop?.label ?: propId

    }

    void printHeaders(DataWrite printer, Map<String, ColumnInfo> columns, EntityRepository mainRepo) {
        List<String> cols = []

        TransactionContext ctx = mainRepo.tctx()
        for (entry in columns) {
            ColumnInfo col = entry.value
            DslProperty prop = col.property
            String header = entry.key
            if (prop != null) {
                header = getPropertyLabel(header, prop, mainRepo, ctx)
                col.ref = prop.ref
                if (prop.ref != null && col.resolveProps == null) {
                    DslReference propRef = prop.ref
                    Map<String, DslModelItem> resolveProps = propRef.resolvedProperties
                    if (resolveProps) {
                        col.resolveProps = resolveProps
                    }
                }
            }

            if (col.resolveProps != null) {
                for (resProp in col.resolveProps) {
                    String propId = col.path.join('.') + '.' + resProp.key
                    String result = mainRepo.translate(propId, ctx)
                    if (!result.is(propId))
                        cols << result
                    else if (col.resolveProps.size() == 1)
                        cols << header
                    else
                        cols << header + ' ' + getPropertyLabel(resProp.key, resProp.value, col.ref.repository, ctx)
                }
            } else
                cols << header
        }

        printer.header("Data", cols.collect { nm -> new HeaderColumn(nm) })
    }

    @Override
    void run() {
        if (rqlResult.result instanceof EntityFinder) {

            EntityFinder finder = (EntityFinder) rqlResult.result

            Document select = rqlResult.rql2Mongo.getProjection()
            if (select == null) {
                throw new FrameworkException(ApplicationExceptions.RQL_EXCEPTION, null,
                        "Rql select() clause is required in order to provide csv export")
            }

            DslObject model = rqlResult.model
            TransactionContext tctx = finder.repository.tctx()

            Map<String, ColumnInfo> columns = [:]
            List<Lookup> lookups = rqlResult.rql2Mongo.lookups
            List iterate = new ArrayList(select.keySet())
            for (String col : iterate) {
                List<String> colPath = col.split('\\.').toList()
                Lookup lookup
                if (lookups != null)
                    for (l in lookups) {
                        if (col != l.name && col.startsWith(l.name)) {
                            lookup = l
                            break
                        }
                    }


                DslModelItem propModel
                if (lookup == null) {
                    propModel = model.pathItems(col)
                    if (propModel == null) {
                        for (int c = colPath.size() - 1; c > 0; c--) {
                            List<String> subColPath = colPath.subList(0, c)
                            String subPath = subColPath.join('.')
                            propModel = model.pathItems(subPath)
                            if (propModel instanceof DslProperty && propModel.ref != null) {
                                select.remove(col)
                                select.put(subPath, 1)

                                DslReference refMap = propModel.ref
                                EntityRepository repo = refMap.repository
                                DslObject refRepoModel = repo.model()
                                String innerCol = colPath.subList(c, colPath.size()).join('.')
                                DslModelItem resModel = refRepoModel.pathItems(innerCol)
                                if (resModel instanceof DslProperty) {
                                    // specific setting of resolved properties
                                    ColumnInfo column = columns.get(subPath)
                                    if (column == null) {
                                        Map<String, DslModelItem> resolveProps = [:]
                                        resolveProps.put(innerCol, resModel.asProperty())
                                        columns.put(subPath, new ColumnInfo(
                                                path: subColPath,
                                                property: propModel.asProperty(),
                                                resolveProps: resolveProps,
                                                ref: resModel.ref
                                        ))
                                    } else {
                                        if (column.resolveProps == null)
                                            column.resolveProps = [:]
                                        column.resolveProps.put(innerCol, resModel.asProperty())
                                    }
                                }
                            }
                        }
                        //try to find parents, maybe it is resolved column
                    } else if (propModel instanceof DslProperty)
                        columns.put(col, new ColumnInfo(path: colPath, property: propModel.asProperty()))
                } else {
                    DslModelItem refModel = model.pathItems(lookup.name)

                    if (refModel instanceof DslProperty) {

                        DslReference refMap = refModel.ref
                        EntityRepository repo = refMap.repository
                        DslObject refRepoModel = repo.model()
                        String innerCol = col.substring(lookup.name.length() + 1)
                        propModel = refRepoModel.pathItems(innerCol)
                        if (propModel instanceof DslProperty)
                            columns.put(col, new ColumnInfo(path: colPath, property: propModel.asProperty()))
                    }
                }
            }

            HttpServletResponse response = tctx.httpContext?.response()

            def out = options?.outputStream ?: response.getOutputStream()

            DataWrite write = null
            OutputStreamWriter opw = null
            boolean convertToString = false
            Exception exc

            try {
                if (options.get(formatKey) == Format.XLSX) {
                    write = new XlsxWrite(out)
                }

                if (write == null) {
                    Bom.write(out)
                    opw = new OutputStreamWriter(out, 'UTF-8')
                    write = new CsvWrite(CSVFormat.EXCEL.withDelimiter(';' as char).withQuoteMode(QuoteMode.ALL_NON_NULL), opw)
                    convertToString = true
                }


                // headers
                String entityName = finder.repository.translate(finder.repository.beanName, tctx)
                if (response != null) {
                    if (options.get(formatKey) == Format.XLSX) {
                        response.setHeader("content-disposition", "attachment; filename=${entityName}.xlsx")
                    } else {
                        response.setHeader("content-disposition", "attachment; filename=${entityName}.csv")
                    }
                }

                // finder.limit(5000)
                boolean firstTime = true
                finder.cacheAdd(false).forEach(item -> {

                    if (firstTime) {
                        printHeaders(write, columns, finder.repository)
                        firstTime = false
                    }
                    //optional transformation called
                    List<MapExt> items = transform != null ? transform.apply(item) : [item]
                    for (act in items) {

                        List<Object> vals = new ArrayList<>()
                        for (entry in columns) {

                            ColumnInfo col = entry.value
                            Object val = act[entry.key]

                            //resolve value in code table
                            if (val != null && col.ref != null) {
                                List<MapExt> entities
                                if (col.ref.selectEntity != null || col.ref.validOn != null) {

                                    CoreRuleContext rctx = new CoreRuleContext(tctx, finder.repository, finder.repository.model())
                                    rctx.options = options

                                    rctx.push(act, null, act.getModel(), '$')
                                    List<String> pathSplit = StringUtils.split(entry.key, '.')

                                    for (pathItem in pathSplit) {
                                        Object rec = MapPathResolver.path(rctx.value, pathItem)
                                        DslModelItem meta = rctx.meta.pathItems(pathItem)
                                        rctx.push(rec, null, meta, pathItem)

                                    }

                                    if (val instanceof List) {
                                        List list = (List) val
                                        entities = []
                                        for (int i = 0; i < list.size(); i++) {
                                            rctx.push(list.get(i), null, rctx.meta.asArray().items, "[" + i + "]")

                                            MapExt entity = rctx.refEntity
                                            if (entity != null)
                                                entities.add(entity)
                                        }

                                    } else {

                                        MapExt entity = rctx.refEntity
                                        if (entity != null)
                                            entities = [entity]
                                    }

                                } else if (col.ref.repository != null) {

                                    List<MapExt> result = col.ref.repository.findByEntityIds(val instanceof List ? val : [val])
                                            .projection(Projections.include(col.resolveProps.keySet().toList())).toArray()

                                    if (!result.isEmpty()) {
                                        entities = result
                                    } else {
                                        vals.add(val.toString())
                                    }

                                } else if (col.ref.data != null) {
                                    MapExt entity = col.ref.data.lookupId(val)
                                    if (entity != null)
                                        entities = [entity]
                                }

                                resolveValRef(col, entities, vals)
                            } else { //no resolve
                                if (convertToString && col.property != null && val != null) {
                                    //type conversions for csv
                                    switch (col.property.type) {
                                        case DslType.Date:
                                            val = val.toString()    //ISO date
                                            break
                                        case DslType.Datetime:
                                            val = val.toString()    //ISO datetime with Z
                                            break
                                        case DslType.DatetimeOffset:
                                            val = val.toString()    //ISO datetime with Z
                                            break
                                    }
                                }
                                vals.add(val)
                            }

                        }
                        write.write(vals)
                    }
                })

                if (firstTime) {
                    printHeaders(write, columns, finder.repository)
                    firstTime = false
                }

                write.close()
            } catch (Exception ex) {
                exc = ex
                throw exc
            } finally {
                if (out instanceof ServletOutputStream) {
                    // ServletOutputStream wil be closed with Tomcat
                    if (exc == null && opw != null) opw.close()
                } else {
                    if (opw != null) opw.close()
                }

            }
        }
    }

    void resolveValRef(ColumnInfo col, List<MapExt> entities, List<Object> vals) {

        if (entities)
            for (prop in col.resolveProps) {
                if (entities.size() == 1)
                    vals.add(entities.first()[prop.key])
                else {
                    List<Object> array = []
                    for (refEntity in entities)
                        array.add(refEntity[prop.key])
                    vals.add(array.join(','))
                }
            }
        else
            for (prop in col.resolveProps) {
                if (vals.isEmpty()) {
                    vals.add(null)
                }
            }
    }
}
