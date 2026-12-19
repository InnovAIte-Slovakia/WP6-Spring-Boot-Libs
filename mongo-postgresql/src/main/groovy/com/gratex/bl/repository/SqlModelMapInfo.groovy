// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.repository

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.buildinfo.RollingExecutor
import com.gratex.bl.database.*
import com.gratex.bl.dsl.*
import com.gratex.bl.util.*
import com.gratex.bl.utils.Pair
import com.mongodb.client.result.DeleteResult
import com.mongodb.client.result.UpdateResult
import groovy.sql.Sql
import groovy.transform.CompileStatic
import org.bson.Document
import org.bson.conversions.Bson

import java.sql.Connection

@CompileStatic
class SqlModelMapInfo implements MapInfo {

    static final int MAX_CHAR_TYPE_SIZE=8
    static final int MIN_CLOB_TYPE_SIZE = 4000
    static final int MIN_BLOB_TYPE_SIZE = 16

    ModelPathInfo modelPathInfo

    String schema

    @Override
    PathInfo pathInfo() {
        return modelPathInfo
    }

    @Override
    List<String> getColumnName(List<String> paths){
        DslModelItem current = getModel()
        List<String> result = paths
        int i = 0
        for ( path in paths) {
            if ( current instanceof DslOneOf && current.types != null ) {
                DslOneOf oneOfModel = current
                for (oneOf in oneOfModel.types) {
                    String pathEnd = paths.subList(i, paths.size()).join('.')
                    if (oneOf.path(pathEnd) != null) {
                        current = oneOf
                        break
                    }
                }
            }
            if ( current instanceof DslOneOf )
                return paths

            current = current.path(path)
            if (current == null || current instanceof DslArray)
                return paths

            String specName = SqlQueryUtils.specificName ( path, current )
            if ( specName != null && paths.is(result )) {
                result = []
                result.addAll(paths)
            }

            if ( specName != null )
                result[i] = specName
            else if ( !paths.is(result ))
                result[i] = path

            i++
        }
        return result

    }

    DslObject getModel() {
        return modelPathInfo.getModel()
    }

    static class SqlModelOptions {
        boolean ignoreRequired // set all columns as allow null except primary keys
        boolean unicode = true
        boolean orderAsc = true
        boolean bulkTempTable

        boolean execute = true
    }

    static class SqlComun{
        String name
        String definition
        Object defaultValue

        SqlComun(String name, String definition, Object defaultValue) {
            this.name = name
            this.definition = definition
            this.defaultValue = defaultValue
        }
    }

    static class SqlContext {
        SqlModelOptions options
        DslObject model
        String collection
        String table
        String schema
        boolean jsonData
        boolean first = true
        DslProperty property
        StringBuilder result
        List<String> path = []
        Map<String, Pair<String,DslProperty>> columnNames = [:]
        Map<String, SqlColumnDefinition> currentCols
        List<SqlComun> comuns = []
    }


    List<String> primaryKey() {
        if (model.json)
            return null
        
        if ( model.entityIdProperty != null ) {
            List<String> cols = [model.entityIdProperty.propertyId]
            DslProperty partitionProp = partitionByMonth()
            if ( partitionProp != null )
                cols.add ( partitionProp.propertyId)
            return cols
        } else {
            //case multi column PK on sub collections
            Assert.notNull(model.itemIdProperties)?.message("No PK defined")
            List<String> cols = model.itemIdProperties.collect( item -> item.propertyId )
            if ( model.parentIdProperties != null )
                cols.addAll( model.parentIdProperties.findResults ( item ->
                        item.primaryKey?item.propertyId:null )
                )
            return cols
        }
    }

    DslProperty partitionByMonth () {

        if ( model.objectProperties == null )
            return null

        for ( prop in model.objectProperties.values()) {
            if ( prop instanceof DslProperty && prop.partitionByMonthStart != null )
                return prop
        }

        return null

    }

    List<String> partitionByMonthValues (DslProperty partitionProp,  int monthsToGo = 24){
        List<String> result = []
        for ( int i = 0 ; i < monthsToGo ; i+= partitionProp.partitionByMonthSpan)
            result.add ( "'" + partitionProp.partitionByMonthStart.plusMonths(i).toString() +  "'" )
        return result
    }

    /** @return  true ak sa tabulka vytvorila  */
    @Override
    boolean createModel(String name, Connection connection) {
        if (model.json)
            return false
        createModel ( name, connection , new SqlModelOptions())
        return true
    }


    SqlContext createModel(String name, Connection connection, SqlModelOptions options) {
        SqlContext context = new SqlContext(options: options)
        context.model = model

        StringBuilder result = new StringBuilder()
        context.result = result
        context.collection = name

        context.schema = this.schema?:'public'  //default
        context.table = SqlQueryUtils.tableName( name )

        Sql sql = new Sql(connection)

        SqlCommandListBase commandList = new SqlCommandList(sql)
        String tblName = options.bulkTempTable? SqlQueryUtils.tempTableName(context.table) : "${context.schema}.\"${context.table}\""
        Assert.isTrue(context.table.length() <= 60 )?.message("Table name is longer than 60 chars, name: ${context.table} ")
        DslProperty partitionProp = partitionByMonth ()
        String partitionName
        String partitionSchema
        if ( partitionProp != null && !options.bulkTempTable) {
            SqlCommandBatch partitionCommandList = new SqlCommandList(sql)
            partitionCommandList.stopOnFirstError(false)

            List rangeValues = partitionByMonthValues(partitionProp)
            partitionName = partitionProp.partitionFunctionName
            partitionSchema = partitionProp.partitionSchemaName
            partitionCommandList.add("""CREATE PARTITION FUNCTION $partitionName (date)
            AS RANGE RIGHT FOR VALUES
            (
                    ${rangeValues.join(',')}
            )""")

            partitionCommandList.add("""CREATE PARTITION SCHEME $partitionSchema
            AS PARTITION $partitionName
            ALL TO ('PRIMARY')
            """)
            partitionCommandList.execute()
        }

        result.append("CREATE TABLE $tblName (\n")
        createTable(context)
        addJsonColumn(context)

        if ( options.bulkTempTable) {
            commandList.add("DROP TABLE IF EXISTS $tblName")
            result.append(")")
        } else {
            String pkName = "PK_${context.table}".toString().replace('.', '_')
            //Assert.isTrue(pkName.length() < 64 )?.message("PK name is longer than 63 chars, name: $pkName ")

            result.append(", CONSTRAINT $pkName PRIMARY KEY (${primaryKey().collect(str -> '"' + str + '"').join(',')})")

            result.append(")  ")
            if (partitionProp != null)
                result.append("$partitionSchema (${partitionProp.propertyId})")
        }
        commandList.add(result.toString())

        if(options?.execute) {
            commandList.execute()
        }

        return context
    }

    Map<String, Pair<String, DslProperty>> collectColumns () {
        SqlContext context = new SqlContext(options:new SqlModelOptions())
        createTable ( context)
        addJsonColumn( context)
        return context.columnNames
    }

    @Override
    boolean updateModel(String name, List<SqlColumnDefinition> cols, Connection connection) {
        if (model.json)
            return false

        boolean changed = false

        Sql sql = null
        SqlCommandBatch commandList = null

        Sql dropSql = null
        SqlCommandBatch dropCommandList = null

        Map<String, DslModelItem> props = model.objectProperties
        if(props){

            def opt = new SqlModelOptions()
            opt.execute = false
            def context = createModel ( name, connection , opt)

            for ( col in cols ) {
                if(col.name().equalsIgnoreCase('data')) {
                    continue
                }
                if ( ! context.comuns.find{ x -> x.name.equalsIgnoreCase(col.name())} ) {
                    if(dropSql == null){
                        dropSql = new Sql(connection)
                        dropCommandList = new SqlCommandList(dropSql)
                    }
                    dropCommandList.add("ALTER TABLE \"$name\" DROP COLUMN \"${col.name()}\"")
                    // changed = true
                }
            }

            if(context.jsonData){
                def data = cols.find { it.name().equalsIgnoreCase('data') }
                if(data == null){
                    if(sql == null){
                        sql = new Sql(connection)
                        commandList = new SqlCommandList(sql)
                    }

                    commandList.add("ALTER TABLE \"$name\" ADD COLUMN data jsonb NULL")
                    changed = true

                }
            }

            for(def col in context.comuns) {
                if ( ! cols.find{ x -> x.name().equalsIgnoreCase(col.name) } ) {
                    if(sql == null){
                        sql = new Sql(connection)
                        commandList = new SqlCommandList(sql)
                    }

                    def definition = col.definition
                    if(col.definition.toUpperCase().contains("NOT NULL") && col.defaultValue){
                        def dv = col.defaultValue
                        if(dv instanceof String){
                            dv = "'" + dv + "'"
                        }
                        definition += ' DEFAULT ' + dv
                    }else{
                        definition = definition.replace("NOT NULL", "")
                    }

                    commandList.add("ALTER TABLE \"$name\" ADD COLUMN ${definition} ")
                    changed = true
                }
            }

        }

        if(changed) {
            commandList.execute()
        }

        if(dropCommandList != null){
            if(RollingExecutor.enabled()){
                changed = RollingExecutor.run( () -> {
                    dropCommandList.execute()
                })
            } else {
                dropCommandList.execute()
                changed = true
            }
        }

        changed
    }

    boolean isRequired( DslProperty prop) {
        if ( prop.dbRequired != null )
            return prop.dbRequired
        else
            return prop.required
    }

    void simpleColumn(SqlContext context,  String colName , DslProperty item) {
        Assert.isTrue(colName.length() <= 63 )?.message("Comumn name is longer than 63 chars, name: $colName in ${context.table} ")

        String colDef = "\"$colName\" ${dataType(context)} ${dataSize(context)} ${dataOptions(context)}\n"
        context.comuns.add(new SqlComun(colName, colDef, item.defaultValue))

        context.columnNames.put(colName, context.options.bulkTempTable ? null : new Pair<>(colDef, item))
        if ( !context.first )
            context.result.append(',\t')
        context.result.append(colDef)
        context.first = false
    }


    void createTable(SqlContext context) {
        if ( context.model.additionalProperties != null || context.model.additionalPropertiesAny)
            context.jsonData = true
        Map<String, DslModelItem> props = context.model.objectProperties
        if ( props == null )
            return

        String prefix = context.path.isEmpty()?'':context.path.join('_')+'_'
        for (entry in props) {
            DslModelItem item = entry.value
            String columnName = SqlQueryUtils.specificName( entry.key, item )?:entry.key
            if ( !item.persistent )
                continue
            if ( item instanceof DslProperty ) {
                if ( item.type == DslType.Any )
                    continue
                context.property = item
                String colName =  prefix + columnName
                if (!context.options.bulkTempTable || !item.identity) {
                    if ( item.localized && ApplicationEnvironment.allowedLanguageIds.size() > 1 ) {
                        for ( lang in ApplicationEnvironment.allowedLanguageIds ) {
                            String localizedCol = colName + '_' + lang
                            simpleColumn( context, localizedCol, item)
                        }
                    } else
                        simpleColumn( context, colName, item)
                }
            } else if ( item instanceof DslObject && item.subCollection == null ) {
                context.path.add( columnName)
                DslObject oldModel = context.model
                boolean oldRequired = context.options.ignoreRequired
                if ( !item.required || oldRequired)
                    context.options.ignoreRequired = true
                context.model = item
                createTable(context)
                context.options.ignoreRequired = oldRequired
                context.model = oldModel
                context.path.removeLast()

            } else if ( item instanceof DslArray ) {
                DslModelItem items = item.items
                if ( items instanceof DslProperty)
                    context.jsonData = true
                else if ( items instanceof DslObject && items.subCollection == null)
                    context.jsonData = true
                else if ( items instanceof DslOneOf )
                    for ( one in items.types ) {
                        if ( one.subCollection == null)
                            context.jsonData = true
                    }

            } else if ( item instanceof DslOneOf )
                for ( one in item.types ) {
                    if ( one.subCollection == null)
                        context.jsonData = true
                }
        }
    }

    void addJsonColumn(SqlContext context) {
        if ( context.jsonData ) {
            String colDef = "data jsonb NULL\n"
            context.columnNames.put('data', context.options.bulkTempTable?null:new Pair<>(colDef,(DslProperty)null))
            context.result.append(', ')
            context.result.append(colDef)
        }
    }

/*
    String defaultValue(SqlContext context) {
        DslProperty prop = context.property
        if (prop.defaultValue != null ) {
            return prop.defaultValue
        }
        return ""
    }
*/

    String dataOptions(SqlContext context) {
        DslProperty prop = context.property

        boolean required = context.options.ignoreRequired?false :
                isRequired(prop) || prop.entityId || prop.itemId
        String result = required  ? "NOT NULL" : "NULL"

        if ( prop.identity)
            result += ' IDENTITY'

        return result
    }



    String dataSize(SqlContext context) {
        DslProperty prop = context.property
        boolean bulkTempTable = context.options.bulkTempTable
        int size
        switch (prop.type) {
            case DslType.Binary:
                size = prop.maxLength ?: 200
                if ( size >= MIN_BLOB_TYPE_SIZE)
                    return ''
                break
            case DslType.String:
                size = prop.maxLength ?: 200
                if ( size >= MIN_CLOB_TYPE_SIZE )
                    return ''
                if ( context.options.unicode )
                    size *= size > MAX_CHAR_TYPE_SIZE ? 4 : 2

                break
            case DslType.Currency:
            case DslType.Decimal:
                int precision = prop.precision ?: (prop.type==DslType.Currency?2:4)
                size = prop.maxLength ?: 28  // 38 is max
                return '(' + size + ',' + precision + ')'
            case DslType.Datetime:
                size = bulkTempTable?23:3  //precision in JVM
                break
            case DslType.Date:
                if ( bulkTempTable)
                    size = 10
                else
                    return ''
                break
            case DslType.Time:
                if ( bulkTempTable)
                    size = 12
                else
                    return ''
                break
            case DslType.ObjectId:
                if ( bulkTempTable)
                    size = 36
                else
                    return ''
                break
            case DslType.Json:
                return ''
            default:
                return ''
        }

        return '(' + size + ')'

    }

    String dataType(SqlContext context) {
        DslProperty prop = context.property
        boolean bulkTempTable = context.options.bulkTempTable
        switch (prop.type) {
            case DslType.String:
                int maxLength = prop.maxLength?:200
                if ( maxLength >= MIN_CLOB_TYPE_SIZE )
                    return 'text'
                return maxLength <= MAX_CHAR_TYPE_SIZE ? 'char' : 'varchar'
            case DslType.Int: return 'int'
            case DslType.Duration:
            case DslType.Long: return 'bigint'
            case DslType.Boolean: return 'boolean'
            case DslType.Currency: return 'decimal'
            case DslType.Decimal: return 'decimal'
            case DslType.Double: return 'float'
            case DslType.Json: return 'jsonb'
            case DslType.Date: return bulkTempTable?'char':'date'
            case DslType.Datetime: return bulkTempTable?'char':'timestamp'
            case DslType.Time: return bulkTempTable?'char':'time'
            case DslType.Binary:
                int maxLength = prop.maxLength?:200
                if ( maxLength >= MIN_BLOB_TYPE_SIZE )
                    return 'bytea'
                return maxLength <= 16 ? 'binary' : 'bit varying'
            case DslType.ObjectId: return bulkTempTable?'char':'UUID'
        }
        Assert.isTrue(false)?.message("Unknown data type ${prop.type}")
    }

    @Override
    boolean insert(String name, Connection connection, List<Document> data){

        return false
    }

    @Override
    UpdateResult replace(String name, Connection connection, List<Replace> toReplace){
        return null
    }

    @Override
    UpdateResult update(String name, Connection connection, boolean one, List<Update> toUpdate){
        return null
    }

    /** ak tam pride one true tak DELETE TOP (1) FROM ....
     * inak DELETE FROM ... */
    @Override
    DeleteResult delete(String name, Connection connection, boolean one, List<Bson> filter){
        return null
    }

}
