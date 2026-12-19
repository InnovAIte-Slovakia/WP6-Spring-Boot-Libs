// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.repository

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.database.TransactionSupport
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.dsl.DslType
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityAggregateRepository
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.*
import com.mongodb.bulk.BulkWriteResult
import com.mongodb.client.MongoCollection
import com.mongodb.client.ToJson
import com.mongodb.client.model.BulkWriteOptions
import com.mongodb.client.model.WriteModel
import groovy.json.JsonOutput
import groovy.sql.Sql
import groovy.transform.CompileStatic
import org.bson.Document

//import org.apache.commons.dbcp2.DelegatingConnection

import org.bson.types.Binary
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter

import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.Types
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@CompileStatic
abstract class DriverSpecificRepository extends DriverSpecificRepositoryBase
        implements EntityAggregateRepository {

    DriverSpecificRepository(EntityModel modelBean) {
        super(modelBean)
    }

    String specificName (String name, DslModelItem current) { return SqlQueryUtils.specificName(name,current) }

    @Override
    String objectNameLiteral( String objectName ) { return '"' + objectName + '"' }

    BulkWriteResult bulkWriteSpecific (MongoCollection<Document> col, List<EntityRepository.BulkContext> bulk, TransactionContext tctx) {

        List<WriteModel<Document>> bulkCommands = bulk.findAll (ctx-> ctx.command != null)
                .collect (ctx-> ctx.command)

        int bulkInsertCount = 0
        List<BulkContext> nativeCommands = bulk.findAll (ctx-> {
            if ( ctx.command == null && ctx.action == PersistAction.create )
                bulkInsertCount++
            ctx.command == null
        })

        if ( !bulkCommands.isEmpty() )
            return col.bulkWrite(
                    bulkCommands,
                    new BulkWriteOptions().ordered(false))

        if ( !nativeCommands.isEmpty() ) {
            Connection connection = col.session()
            List<BulkContext> bulkInsertCommands = []
            //here was 100, but it is set to always now
            if ( bulkInsertSize > 0 && bulkInsertCount >= bulkInsertSize ) {

                if ( bulkInsertCount == nativeCommands.size()) {
                    bulkInsertCommands = nativeCommands
                    nativeCommands = []
                } else {
                    bulkInsertCommands = nativeCommands.findAll( cmd->cmd.action == PersistAction.create )
                    nativeCommands = nativeCommands.findAll( cmd->cmd.action != PersistAction.create )
                }

            } else
                bulkInsertCount = 0

            PreparedStatement insertStatement
            PreparedStatement updateStatement
            PreparedStatement deleteStatement

            int insertedCount = 0
            int matchedCount = 0

            String tblName = objectNameLiteral( col.namespace.collectionName )
            for (ctx in nativeCommands) {
                switch (ctx.action) {
                    case PersistAction.create:
                        insertStatement = batchInsert(tblName, connection, ctx.entity, tctx,false)
                        break
                    case PersistAction.update:
                        updateStatement = batchUpdate(tblName, connection, ctx.entity, tctx)
                        if ( updateStatement == null)
                            matchedCount++
                        break
                    case PersistAction.delete:
                        deleteStatement = batchDelete(tblName, connection, ctx.entity, tctx)
                        break
                }
            }

            if (updateStatement != null) {
                int[] results = updateStatement.executeBatch()
                for (res in results)
                    matchedCount += res
            }
            if (deleteStatement != null) {
                int[] results = deleteStatement.executeBatch()
                for (res in results)
                    matchedCount += res
            }

            //if false retry standard insert to see error reason
            if (!bulkInsertCommands.isEmpty()) {
                processBulkInserts( col, bulkInsertCommands , connection, tctx )
            }
            if (insertStatement != null) {
                int[] results = insertStatement.executeBatch()
                for (res in results)
                    insertedCount += res
            }
            return new BulkWriteResult(insertedCount + bulkInsertCount, matchedCount)
        }
    }

    void processBulkInserts(MongoCollection<Document> col,  List<BulkContext> bulkInsertCommands , Connection connection, TransactionContext tctx) {
        PreparedStatement insertStatement
        //set bulk mode
        //DelegatingConnection delegatingConnection = (DelegatingConnection) connection
        //SQLServerConnection sqlServerConnection = (SQLServerConnection) delegatingConnection.getInnermostDelegate()

        SqlCommandBatch commandList = new SqlCommandList(new Sql(connection)).stopOnFirstError(true)
        String tempTable = SqlQueryUtils.tempTableName(col.namespace.collectionName)
        try {
            //sqlServerConnection.setUseBulkCopyForBatchInsert(true)
            SqlModelMapInfo mapInfo = (SqlModelMapInfo) col.mapInfo
            SqlModelMapInfo.SqlContext sqlContext = mapInfo.createModel(col.namespace.collectionName, connection,
                    new SqlModelMapInfo.SqlModelOptions(bulkTempTable: true))

            for (ctx in bulkInsertCommands) {
                insertStatement = batchInsert(tempTable, connection, ctx.entity, tctx, true)
            }
            insertStatement.executeBatch()
            //sqlServerConnection.setUseBulkCopyForBatchInsert(false)
            //   Pk violation shouldn't occur if we always run inside transaction
            commandList.add("""
    INSERT INTO \"${col.namespace.collectionName}\" ( ${sqlContext.columnNames.keySet().join(',')} )
    SELECT ${sqlContext.columnNames.keySet().join(',')} 
    FROM \"$tempTable\"
""")
            commandList.name('BulkInsert-' + beanName)

            commandList.execute()

        } finally {
            commandList.stopOnFirstError(false)
            //sqlServerConnection.setUseBulkCopyForBatchInsert(false)
            commandList.add("DROP TABLE IF EXISTS \"$tempTable\"")
            commandList.execute()
        }

        //reset bulk mode
    }

    @Autowired
    @Lazy
    MappingJackson2HttpMessageConverter converter

    void bindStatementParam(PreparedStatement statement, int index, DslType type, Object value) {

        switch (type) {
            case DslType.String:
                if ( value == null )
                    statement.setNull(index, Types.VARCHAR)
                else
                    statement.setString(index,value.toString())
                break
            case DslType.Int:
                if ( value == null )
                    statement.setNull(index, Types.INTEGER)
                else
                    statement.setInt(index,(Integer)value)
                break
            case DslType.Long:
                if ( value == null )
                    statement.setNull(index, Types.BIGINT)
                else
                    statement.setLong(index,(Long)value)
                break
            case DslType.Currency:
            case DslType.Decimal:
                if ( value == null )
                    statement.setNull(index, Types.DECIMAL)
                else
                    statement.setBigDecimal(index,(BigDecimal)value)
                break
            case DslType.Double:
                if ( value == null )
                    statement.setNull(index, Types.DOUBLE)
                else
                    statement.setDouble(index,(Double)value)
                break
            case DslType.Boolean:
                if ( value == null )
                    statement.setNull(index, Types.BIT)
                else
                    statement.setBoolean(index,(Boolean)value)
                break
            case DslType.Binary:
                if ( value == null )
                    statement.setNull(index, Types.VARBINARY)
                else
                    statement.setBytes(index,((Binary)value).getData() )
                break
            case DslType.Date:
                if ( value == null )
                    statement.setNull(index, Types.DATE)
                else{
                    LocalDate localDate = (LocalDate)value
                    java.sql.Date date = new java.sql.Date(localDate.year-1900,localDate.getMonthValue()-1,localDate.dayOfMonth)
                    statement.setDate(index,date)
                }
                break
            case DslType.Duration:
                if ( value == null )
                    statement.setNull(index, Types.BIGINT)
                else {
                    if(value instanceof Duration){
                        statement.setLong(index,((Duration)value).toMillis() )
                    }else if(value instanceof Number){
                        statement.setLong(index, ((Number)value).toLong() )
                    }else{
                        statement.setLong(index, Long.parseLong(value.toString()) )
                    }
                }
                break
            case DslType.Datetime:
                if ( value == null )
                    statement.setNull(index, Types.TIMESTAMP)
                else{
                    LocalDateTime localDate = (LocalDateTime)value
                    java.sql.Timestamp ts = new java.sql.Timestamp(
                            localDate.year-1900,
                            localDate.getMonthValue()-1,
                            localDate.dayOfMonth,
                            localDate.getHour(),
                            localDate.getMinute(),
                            localDate.getSecond(),
                            localDate.getNano()
                    )
                    statement.setTimestamp(index,ts)
                }
                break
            case DslType.Time:
                if ( value == null )
                    statement.setNull(index, Types.TIME)
                else{
                    LocalTime localDate = (LocalTime)value
                    java.sql.Time time = new java.sql.Time(

                            localDate.getHour(),
                            localDate.getMinute(),
                            localDate.getSecond()
                    )
                    statement.setTime(index,time)
                }
                break
            case DslType.Json:
                if ( value == null )
                    statement.setNull(index, Types.VARCHAR)
                else if(value instanceof MapExt){
                    MapExt mapExt= (MapExt)value
                    String jsonString = new ToJson(new ModelPathInfo(mapExt.getModel()), null ).toSql(mapExt)
                    statement.setString(index,jsonString)
                }else {
                    String jsonString = converter.getObjectMapper().writeValueAsString(value)
                    statement.setString(index,jsonString)
                }
                break
            case DslType.ObjectId:
                if ( value == null ) {
                    statement.setNull(index, Types.OTHER)
                } else if (value instanceof UUID) {
                    statement.setObject(index, (UUID) value)
                } else {
                    statement.setObject(index, UUID.fromString(value.toString()))
                }
                break

            default :
                throw new IllegalArgumentException("Jdbc binding type: ${type} not defined for index: ${index}")

        }
    }

    String dataOptions(DslProperty prop) {
        String result =  prop.required
                || prop.entityId || prop.itemId || prop.parentId? "NOT NULL" : "NULL"

        /* if ( prop.type in [
                DslType.String,DslType.Datetime, DslType.Date,DslType.Time,DslType.ObjectId
        ] ) {
            result = " COLLATE DATABASE_DEFAULT " + result
        } */

        return result
    }

    static final int MAX_CHAR_TYPE_SIZE = 8
    static final int MIN_CLOB_TYPE_SIZE = 4000
    static final int MIN_BLOB_TYPE_SIZE = 4000

    String dataType(DslProperty prop ) {

        switch (prop.type) {
            case DslType.String:
                int maxLength = prop.maxLength?:200
                if ( maxLength >= MIN_CLOB_TYPE_SIZE)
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
            case DslType.Date: return 'date'
            case DslType.Datetime: return 'timestamp'
            case DslType.Time: return 'time'
            case DslType.Binary:
                int maxLength = prop.maxLength?:200
                if ( maxLength >= MIN_BLOB_TYPE_SIZE)
                    return 'bytea'
                return maxLength <= 16 ? 'binary' : 'bit varying'
            case DslType.ObjectId: return 'UUID'
        }
        Assert.isTrue(false)?.message("Unknown data type ${prop.type}")
    }

    String dataSize(DslProperty prop ) {
        int size
        switch (prop.type) {
            case DslType.Binary:
                if ( size >= MIN_CLOB_TYPE_SIZE)
                    return ''
                size = prop.maxLength ?: 200
                break

            case DslType.String:
                size = prop.maxLength ?: 200
                if ( size >= MIN_BLOB_TYPE_SIZE)
                    return ''
                size *= 4
                break

            case DslType.ObjectId:
                // PostgreSQL UUID type must not have a length modifier
                return ''

            case DslType.Date:
                // PostgreSQL DATE type must not have a length modifier
                return ''

            case DslType.Time:
                // PostgreSQL TIME type must not have a length modifier
                return ''

            case DslType.Datetime:
                // PostgreSQL TIMESTAMP precision is 0..6; we don't set it here
                return ''

            case DslType.Json:
                return ''

            default:
                return ''
        }

        return '(' + size + ')'

    }

    @Override
    String createOneColumnTempTable (String tempTable, String columnName, DslProperty property, Iterable values) {
        String tempTableName = tempTableName(tempTable)

        TransactionSupport transactionSupport = ApplicationEnvironment.clientFactory.database
        transactionSupport.registerDropTempTable(tempTableName)
        Connection connection = transactionSupport.session()
            Sql sql = new Sql(connection)
        SqlCommandBatch commandList = new SqlCommandList(sql).stopOnFirstError(true)
        commandList.add("DROP TABLE IF EXISTS ${tempTableName}")
            commandList.add("""
CREATE TEMPORARY TABLE ${tempTableName}
(
  \"${columnName}\" ${dataType(property)} ${dataSize(property)} ${dataOptions( property)}
) 
""")
            commandList.name("CreateTmp-$tempTableName")
            commandList.execute()
//            Connection sqlServerConnection
            try ( PreparedStatement pstmt = connection.prepareStatement("insert into ${tempTableName} values (?)") ) {
                //DelegatingConnection delegatingConnection = (DelegatingConnection)connection
                //sqlServerConnection = (SQLServerConnection)delegatingConnection.getInnermostDelegate()
                //sqlServerConnection.setUseBulkCopyForBatchInsert(true)
                for (value in values) {
                    bindStatementParam( pstmt, 1, property.type, value)
                    pstmt.addBatch()
                }
                pstmt.executeBatch()
            } finally {
//                if ( sqlServerConnection != null)
//                    sqlServerConnection.setUseBulkCopyForBatchInsert(false)
            }


        tempTableName
    }



    @Override
    String createTempTable ( String tempTable, Map<String,DslProperty> columns, Iterable<? extends Map> values) {
        String tempTableName = tempTableName(tempTable)

        TransactionSupport transactionSupport = ApplicationEnvironment.clientFactory.database
        transactionSupport.registerDropTempTable(tempTableName)
        Connection connection = transactionSupport.session()
        Sql sql = new Sql(connection)
        SqlCommandBatch commandList = new SqlCommandList(sql).stopOnFirstError(true)
        commandList.add("DROP TABLE IF EXISTS ${tempTableName}")
        StringBuilder sb = new StringBuilder()
        sb.append("CREATE TEMPORARY TABLE ${tempTableName} (")
        StringBuilder qm = new StringBuilder()
        for ( entry in columns ) {
            if ( qm.size() == 0)
                qm.append('?')
            else {
                qm.append(',?')
                sb.append(',')
            }
            sb.append("\"${ entry.key }\" ${ dataType(entry.value) }  ${ dataSize(entry.value) } ${ dataOptions(entry.value) }")
        }
        sb.append(")")
        commandList.add( sb.toString())
        commandList.name("CreateTmp-$tempTableName")
        commandList.execute()

        try ( PreparedStatement pstmt = connection.prepareStatement("insert into ${tempTableName} values (${qm.toString()})") ) {
            //DelegatingConnection delegatingConnection = (DelegatingConnection)connection
            //sqlServerConnection = (SQLServerConnection)delegatingConnection.getInnermostDelegate()
            //sqlServerConnection.setUseBulkCopyForBatchInsert(true)
            for (map in values) {
                int i = 0
                for ( entry in columns) {
                    i = bindStatementParam(pstmt, i, entry.value, map.get( entry.key))
                }
                pstmt.addBatch()
            }
            pstmt.executeBatch()
        } finally {
            //if ( sqlServerConnection != null)
                //sqlServerConnection.setUseBulkCopyForBatchInsert(false)
        }

        return tempTableName
    }

    @Override
    String tempTableName( String baseName) {
        SqlQueryUtils.tempTableName(baseName)
    }

    void initStrContext(CommandStrContext ctx) {
        ctx.typeInfo = []
    }

    String typeCast(String str, DslType type ){
        // ' :: uuid'
        switch (type) {
            case DslType.Json:
                return str + ' ::jsonb '
            case DslType.ObjectId:
                return str + ' ::uuid '
            default:
                return str
        }
    }

}
