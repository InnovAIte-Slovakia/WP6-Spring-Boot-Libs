// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.repository

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.database.SqlQuery
import com.gratex.bl.database.SqlQueryCollection
import com.gratex.bl.dsl.*
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.CoreClientFactory
import com.gratex.bl.interfaces.persistence.EntityAggregateFinder
import com.gratex.bl.interfaces.persistence.EntityAggregateRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.type.LocalizedString
import com.gratex.bl.util.MapPathResolver
import com.gratex.bl.util.MapUtils
import com.gratex.bl.util.ObjectTraverse
import com.mongodb.client.FindIterable
import com.mongodb.client.MongoCollection
import com.mongodb.client.result.DeleteResult
import com.mongodb.client.result.UpdateResult
import groovy.transform.CompileStatic
import org.bson.conversions.Bson
import org.springframework.util.Assert

import java.sql.Connection
import java.sql.PreparedStatement

@CompileStatic
abstract class DriverSpecificRepositoryBase extends AbstractEntityRepository implements EntityAggregateRepository {

    String connectionName
    String collection
    String pkIndexName

    DriverSpecificRepositoryBase(EntityModel modelBean) {
        super(modelBean)
    }

    void analyzeIndexes(CoreClientFactory clientFactory) {

    }

    boolean arrayIndexSupport() {
        return false
    }

    abstract String specificName(String name, DslModelItem current)

    abstract void bindStatementParam(PreparedStatement statement, int index, DslType type, Object value)

    int bindStatementParam(PreparedStatement statement, int index, DslProperty prop, Object value) {
        DslType type = prop.type
        if (prop.localized && ApplicationEnvironment.allowedLanguageIds.size() > 1) {
            Assert.isInstanceOf(LocalizedString, value, "Localized property ${prop.propertyId} value must be of type LocalizedString")
            LocalizedString map = (LocalizedString) value
            for (lang in ApplicationEnvironment.allowedLanguageIds) {
                bindStatementParam(statement, ++index, type, map.localized.get(lang))
            }
        } else {
            bindStatementParam(statement, ++index, type, value)

        }
        return index
    }

    @Override
    EntityAggregateFinder aggregate(List<Bson> stages) {
        return ((EntityAggregateFinder) find()).aggregate(stages)
    }

    FindIterable findIterable(MongoCollection collection, Bson filter, SqlQuery sqlQuery) {
        if (sqlQuery) {
            SqlQueryCollection sqlQueryCollection = (SqlQueryCollection) collection
            return (FindIterable) sqlQueryCollection.find(sqlQuery, filter)
        }

        FindIterable result = filter ? collection.find(filter) : collection.find()
        return result
    }

    boolean isColumnSkipped(DslModelItem item, boolean isUpdate) {
        !item.persistent || (item instanceof DslProperty &&
                (item.identity || item.type == DslType.Any ||
                        (isUpdate && (item.entityId || item.itemId || item.parentId))))
    }

    boolean isColumnJson(DslModelItem item) {

        if (item instanceof DslArray) {
            DslModelItem items = item.items
            if (items instanceof DslProperty)
                return true
            else if (items instanceof DslObject && items.subCollection == null)
                return true
            else if (items instanceof DslOneOf)
                for (one in items.types) {
                    if (one.subCollection == null)
                        return true
                }

        } else if (item.jsonStorage != null)
            return item.jsonStorage

        return false
    }

    static class CommandStrContext {
        StringBuilder cmdStr
        boolean isJson
        List<DslType> typeInfo
        Set<String> updateColumns
    }

    void removeUpdateColumns(DslObject model, Set<String> columns, String prefix) {
        if (model.objectProperties == null)
            return

        for (entry in model.objectProperties) {
            DslModelItem item = entry.value
            if (isColumnSkipped(item, model.subCollection != null))
                continue

            if (isColumnJson(item)) {
                columns.add('data')
                continue
            }
            String column = specificName(entry.key, item) ?: entry.key
            if (item instanceof DslProperty) {
                String colName = prefix == null ? column : prefix + '_' + column
                columns.add(colName)
            } else if (item instanceof DslObject) {
                String subPrefix = prefix == null ? column : prefix + '_' + column
                removeUpdateColumns(item, columns, subPrefix)
            }
        }
    }

    @Override
    void mergeUpdateColumns(MapExt dbDiff, Set<String> columns, String prefix) {
        DslObject model = dbDiff.getModel()
        for (entry in dbDiff) {

            DslModelItem item = model.selectOne(entry.key)
            if (item == null) {
                if (model.additionalProperties != null || model.additionalPropertiesAny) {
                    columns.add('data')
                    continue
                }

                throw new IllegalStateException("not found " + entry.key + ' in ' + model + ' for ' + columns)
            }

            if (isColumnSkipped(item, model.subCollection != null))
                continue

            if (isColumnJson(item)) {
                columns.add('data')
                continue
            }
            String column = specificName(entry.key, item) ?: entry.key
            if (item instanceof DslProperty) {
                String colName = prefix == null ? column : prefix + '_' + column
                columns.add(colName)
            } else if (item instanceof DslObject && item.subCollection == null) {
                Object sub = entry.value
                String subPrefix = prefix == null ? column : prefix + '_' + column
                if (sub instanceof MapExt)
                    mergeUpdateColumns(sub, columns, subPrefix)
                else if (sub == ObjectTraverse.ReturnValue.REMOVE) {
                    removeUpdateColumns(item, columns, subPrefix)
                }
            }
        }
    }


    int makeInsertCommandStr(CommandStrContext ctx, int cnt, DslObject meta, String prefix) {
        if (meta.additionalProperties || meta.additionalPropertiesAny)
            ctx.isJson = true

        Map<String, DslModelItem> props = meta.objectProperties
        if (props == null)
            return cnt

        for (entry in props) {
            DslModelItem item = entry.value
            if (isColumnSkipped(item, false))
                continue

            if (isColumnJson(item)) {
                ctx.isJson = true
                continue
            }

            String column = specificName(entry.key, item) ?: entry.key
            if (item instanceof DslProperty) {

                String colName = prefix == null ? column : prefix + '_' + column
                if (item.localized && ApplicationEnvironment.allowedLanguageIds.size() > 1) {
                    for (lang in ApplicationEnvironment.allowedLanguageIds) {
                        if (cnt > 0)
                            ctx.cmdStr.append(',')
                        String localizedCol = colName + '_' + lang
                        if (ctx.typeInfo != null)
                            ctx.typeInfo.add(item.type)
                        ctx.cmdStr.append(objectNameLiteral(localizedCol))
                        cnt++
                    }
                } else {
                    if (cnt > 0)
                        ctx.cmdStr.append(',')
                    if (ctx.typeInfo != null)
                        ctx.typeInfo.add(item.type)
                    ctx.cmdStr.append(objectNameLiteral(colName))
                    cnt++
                }
            } else if (item instanceof DslObject && item.subCollection == null) {
                cnt = makeInsertCommandStr(ctx, cnt, item,
                        prefix == null ? column : prefix + '_' + column
                )
            }
        }
        return cnt
    }


    int makeUpdateCommandStr(CommandStrContext ctx, int cnt, DslObject meta, String prefix) {
        if (meta.additionalProperties || meta.additionalPropertiesAny)
            ctx.isJson = true

        Map<String, DslModelItem> props = meta.objectProperties
        if (props == null)
            return cnt

        for (entry in props) {
            DslModelItem item = entry.value
            if (isColumnSkipped(item, meta.subCollection != null))  //here identity is expected
                continue

            if (isColumnJson(item)) {
                ctx.isJson = true
                continue
            }
            String colName = specificName(entry.key, item) ?: entry.key
            if (item instanceof DslProperty) {

                String columnName = prefix == null ? colName : prefix + '_' + colName
                if (!ctx.updateColumns.contains(columnName))
                    continue

                if (item.localized && ApplicationEnvironment.allowedLanguageIds.size() > 1) {
                    for (lang in ApplicationEnvironment.allowedLanguageIds) {
                        if (cnt > 0)
                            ctx.cmdStr.append(',')
                        String localizedCol = columnName + '_' + lang
                        ctx.cmdStr.append(objectNameLiteral(localizedCol))
                        ctx.cmdStr.append(typeCast('=?', item.type))
                        cnt++
                    }
                } else {
                    if (cnt > 0)
                        ctx.cmdStr.append(',')
                    ctx.cmdStr.append(objectNameLiteral(columnName))
                    ctx.cmdStr.append(typeCast('=?', item.type))
                    cnt++
                }

            } else if (item instanceof DslObject && item.subCollection == null) {
                cnt = makeUpdateCommandStr(ctx, cnt, item,
                        prefix == null ? colName : prefix + '_' + colName
                )
            }
        }

        return cnt

    }


    PreparedStatement getInsertStatement(String colName, DslObject meta, Connection connection, TransactionContext ctx) {
        PreparedStatement statement = (PreparedStatement) ctx.getCloseable(colName + '-insert')
        if (statement == null || statement.isClosed()) {
            statement = connection.prepareStatement(getInsertCommandStr(colName, meta))
            ctx.putCloseable(colName + '-insert', statement)
        }
        return statement
    }

    PreparedStatement getUpdateStatement(String colName, DslObject meta, Connection connection, TransactionContext ctx, Set<String> updateColumns) {
        PreparedStatement statement = (PreparedStatement) ctx.getCloseable(colName + '-update')
        if (statement == null || statement.isClosed()) {
            statement = connection.prepareStatement(getUpdateCommandStr(colName, meta, updateColumns))
            ctx.putCloseable(colName + '-update', statement)
        }
        return statement
    }


    PreparedStatement getDeleteStatement(String colName, DslObject meta, Connection connection, TransactionContext ctx) {
        PreparedStatement statement = (PreparedStatement) ctx.getCloseable(colName + '-delete')
        if (statement == null || statement.isClosed()) {
            statement = connection.prepareStatement(getDeleteCommandStr(colName, meta))
            ctx.putCloseable(colName + '-delete', statement)
        }
        return statement
    }

    static class StatementParamsContext {
        PreparedStatement statement
        boolean isUpdate
        MapExt jsonData
        DslObject jsonMeta
        List<String> path
        boolean isJson
        Set<String> updateColumns
        List<String> prefixes
    }

    void initStrContext(CommandStrContext ctx) {}

    String getInsertCommandStr(String colName, DslObject meta) {

        StringBuilder cmdStr = new StringBuilder()
        cmdStr.append('INSERT INTO ')
        cmdStr.append(colName)
        cmdStr.append(' (')
        CommandStrContext ctx = new CommandStrContext(cmdStr: cmdStr)
        initStrContext(ctx)
        int cnt = makeInsertCommandStr(ctx, 0, meta, null)
        if (ctx.isJson) {
            if (ctx.typeInfo != null)
                ctx.typeInfo.add(DslType.Json)
            cmdStr.append(',' + objectNameLiteral('data'))
            cnt++
        }

        cmdStr.append(') VALUES (')
        for (int i = 0; i < cnt; i++) {
            if (i > 0)
                cmdStr.append(',')
            cmdStr.append(typeCast('?', i, ctx))
        }
        cmdStr.append(')')
        return cmdStr.toString()
    }

    String typeCast(String str, DslType type) {
        return str
    }

    void getWhereListStr(List<DslProperty> props1, List<DslProperty> props2, StringBuilder cmdStr) {
        boolean first = true
        if (props1 != null)
            for (prop in props1) {
                if (prop.primaryKey) {
                    if (!first)
                        cmdStr.append(' AND ')
                    first = false
                    cmdStr.append(objectNameLiteral(prop.propertyId))
                    cmdStr.append(typeCast('=?', prop.type))
                }
            }

        if (props2 != null)
            for (prop in props2) {
                if (!first)
                    cmdStr.append(' AND ')
                first = false
                cmdStr.append(objectNameLiteral(prop.propertyId))
                cmdStr.append(typeCast('=?', prop.type))
            }
    }

    void appendPKCommandStr(StringBuilder cmdStr, DslObject dslObject) {
        cmdStr.append(' WHERE ')
        if (dslObject.entityIdProperty != null) {
            cmdStr.append(objectNameLiteral(dslObject.entityIdProperty.propertyId))
            cmdStr.append(typeCast('=?', dslObject.entityIdProperty.type))
            if (dslObject.partitionProperty != null) {
                cmdStr.append(' AND ')
                cmdStr.append(objectNameLiteral(dslObject.partitionProperty.propertyId))
                cmdStr.append(typeCast('=?', dslObject.partitionProperty.type))
            }

        } else {
            getWhereListStr(dslObject.parentIdProperties, dslObject.itemIdProperties, cmdStr)
        }
    }

    String getUpdateCommandStr(String colName, DslObject dslObject, Set<String> updateColumns) {
        StringBuilder cmdStr = new StringBuilder()
        cmdStr.append('UPDATE ')
        cmdStr.append(colName)
        cmdStr.append(' SET ')

        CommandStrContext ctx = new CommandStrContext(cmdStr: cmdStr, updateColumns: updateColumns)
        int count = makeUpdateCommandStr(ctx, 0, dslObject, null)
        if (ctx.isJson && updateColumns.contains('data')) {
            if (count > 0)
                cmdStr.append(',')
            cmdStr.append(' ' + objectNameLiteral('data') + '= ' + typeCast('?', DslType.Json))
        }

        appendPKCommandStr(cmdStr, dslObject)

        return cmdStr.toString()

    }

    String getDeleteCommandStr(String colName, DslObject dslObject) {
        StringBuilder cmdStr = new StringBuilder()
        cmdStr.append('DELETE FROM ')
        cmdStr.append(colName)
        appendPKCommandStr(cmdStr, dslObject)

        return cmdStr.toString()

    }

    int applyStatementParams(StatementParamsContext ctx, MapExt entity, DslObject meta, int initialCount, boolean bulkTempTable) {
        if (meta.additionalPropertiesAny || meta.additionalProperties != null) {
            ctx.isJson = true
            for (entry in entity) {
                if (meta.objectProperties == null || !meta.objectProperties.containsKey(entry.key)) {
                    if (ctx.jsonData == null)
                        ctx.jsonData = MapExt.create(ctx.jsonMeta)

                    String path = ctx.path == null || ctx.path.isEmpty() ? entry.key : ctx.path.join('.') + '.' + entry.key

                    MapUtils.put(ctx.jsonData, path, entry.value)
                }
            }
        }
        Map<String, DslModelItem> props = meta.objectProperties
        if (props == null)
            return initialCount

        int i = initialCount
        for (entry in props) {
            DslModelItem prop = entry.value
            if (isColumnSkipped(prop, meta.subCollection != null ? ctx.isUpdate : false))
                continue

            if (isColumnJson(prop)) {
                ctx.isJson = true
                Object val = entity?.get(prop.propertyId)
                if (val == null)
                    continue

                if (ctx.jsonData == null)
                    ctx.jsonData = MapExt.create(ctx.jsonMeta)

                String path = ctx.path == null || ctx.path.isEmpty() ? prop.propertyId : ctx.path.join('.') + '.' + prop.propertyId

                MapUtils.put(ctx.jsonData, path, val)
                continue
            }

            if (prop instanceof DslProperty) {
                if (ctx.updateColumns != null) {
                    String column = specificName(entry.key, prop)
                    if (ctx.prefixes != null && ctx.prefixes.size() > 0)
                        column = String.join('_', ctx.prefixes) + '_' + column
                    if (!ctx.updateColumns.contains(column))
                        continue
                }
                Object val = entity?.get(entry.key)
                i = bindStatementParam(ctx.statement, i, prop, val)
            } else if (prop instanceof DslObject && prop.subCollection == null) {
                Map map2 = MapPathResolver.path(entity, entry.key)
                MapExt subMap = (map2 == null || map2 instanceof MapExt) ? (MapExt) map2 : MapExt.create(prop, map2)

                if (ctx.path == null)
                    ctx.path = []
                ctx.path.add(prop.propertyId)

                if (ctx.updateColumns != null) {
                    if (ctx.prefixes == null)
                        ctx.prefixes = []
                    ctx.prefixes.add(specificName(entry.key, prop) ?: entry.key)
                }

                i = applyStatementParams(ctx, subMap, prop, i, bulkTempTable)
                ctx.path.removeLast()
                if (ctx.updateColumns != null)
                    ctx.prefixes.removeLast()
            }
        }
        return i
    }


    int applyStatementList(PreparedStatement statement, MapExt entity, List<DslProperty> list1, List<DslProperty> list2, int initialCount) {

        for (prop in list1)
            if (prop.primaryKey)
                bindStatementParam(statement, ++initialCount, prop.type, entity.get(prop.propertyId))

        for (prop in list2)
            bindStatementParam(statement, ++initialCount, prop.type, entity.get(prop.propertyId))

        return initialCount
    }

    int applyPkStatementParam(PreparedStatement statement, MapExt entity, int initialCount) {
        DslObject meta = entity.getModel()
        DslProperty prop = meta.entityIdProperty
        if (prop != null) {
            bindStatementParam(statement, ++initialCount, prop.type, entity.get(prop.propertyId))
            if (meta.partitionProperty != null) {
                bindStatementParam(statement, ++initialCount, meta.partitionProperty.type, entity.get(meta.partitionProperty.propertyId))
            }
        } else {
            initialCount = applyStatementList(statement, entity, meta.parentIdProperties, meta.itemIdProperties, initialCount)
        }
        //       Assert.notNull(prop)?.message("Entity does not contain PK")
        return initialCount
    }

    PreparedStatement batchUpdate(String colName, Connection connection, MapExt entity, TransactionContext ctx) {
        Set<String> updateColumns = ctx.entityManager.repositoryManager(this).getUpdateColumns(colName)
        if (!updateColumns) return null
        PreparedStatement statement = getUpdateStatement(colName, entity.getModel(), connection, ctx, updateColumns)
        StatementParamsContext statementParamsContext = new StatementParamsContext(
                statement: statement,
                isUpdate: true,
                jsonMeta: entity.getModel(),
                updateColumns: updateColumns
        )
        int count = applyStatementParams(statementParamsContext, entity, entity.getModel(), 0, false)
        if (statementParamsContext.isJson && updateColumns.contains('data'))
            bindStatementParam(statementParamsContext.statement, ++count, DslType.Json, statementParamsContext.jsonData)
        applyPkStatementParam(statement, entity, count)

        statement.addBatch()
        return statement
    }

    PreparedStatement batchInsert(String colName, Connection connection, MapExt entity, TransactionContext ctx, boolean bulkTempTable) {
        PreparedStatement statement = getInsertStatement(colName, entity.getModel(), connection, ctx)
        StatementParamsContext statementParamsContext = new StatementParamsContext(
                statement: statement,
                isUpdate: false,
                jsonMeta: entity.getModel()
        )
        int count = applyStatementParams(statementParamsContext, entity, entity.getModel(), 0, bulkTempTable)
        if (statementParamsContext.isJson)
            bindStatementParam(statementParamsContext.statement, ++count, DslType.Json, statementParamsContext.jsonData)

        statement.addBatch()
        return statement
    }

    PreparedStatement batchDelete(String colName, Connection connection, MapExt entity, TransactionContext ctx) {
        PreparedStatement statement = getDeleteStatement(colName, entity.getModel(), connection, ctx)
        applyPkStatementParam(statement, entity, 0)
        statement.addBatch()
        return statement
    }

    @Override
    List<MapExt> getByEntityIds(Bson projection, Iterable entityIds) {
        findByEntityIds(entityIds).projection(projection).toArray()
    }

    String typeCast(String str, int i, CommandStrContext ctx) {
        if (ctx.typeInfo == null)
            return str
        return typeCast(str, ctx.typeInfo[i])
    }

    @Override
    String updateManyQueryStr(Bson filter, Bson update, UpdateResult result) {
        return result.getSql()
    }

    @Override
    String deleteManyQueryStr(Bson filter, DeleteResult result) {
        return result.getSql()
    }

}
