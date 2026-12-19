// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.repository

import com.fasterxml.jackson.databind.ObjectMapper
import com.gratex.bl.database.SqlQuery
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.dsl.DslType
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.mapper.serializers.JacksonWriteModule
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.mongodb.client.MongoCollection
import com.mongodb.client.model.UpdateOptions
import com.mongodb.client.result.DeleteResult
import com.mongodb.client.result.UpdateResult
import groovy.transform.CompileStatic
import org.bson.Document
import org.bson.conversions.Bson
import org.bson.types.Binary
import org.springframework.beans.factory.annotation.Autowired

import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.Types
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@CompileStatic
class SqlWriteRepository extends SqlReadRepository {

    @Autowired
    JacksonWriteModule jacksonWriteModule

    SqlWriteRepository(EntityModel modelBean) {
        super(modelBean)
    }

    boolean isColumnSkipped(DslModelItem item) {
        !item.persistent || (item instanceof DslProperty && item.identity )

    }

    ObjectMapper getObjectMapper() {
        return jacksonWriteModule.getObjMapper()
    }

    String getUpsertCommandStr() {
"BEGIN TRY " + getInsertCommandStr() + """
 END TRY 
 BEGIN CATCH
 IF ERROR_NUMBER() IN (2601, 2627) 
"""  + getUpdateCommandStr() +" END CATCH"
    }

    String getInsertCommandStr() {

        StringBuilder cmdStr = new StringBuilder()
        cmdStr.append('INSERT INTO ')
        cmdStr.append(getTableName())
        cmdStr.append(' (')
        int cnt = makeInsertCommandStr( cmdStr, 0, model(),null)

        cmdStr.append(') VALUES (')
        for ( int i = 0 ; i < cnt ; i++ ) {
            if ( i > 0 )
                cmdStr.append( ',' )
            cmdStr.append( '?' )
        }
        cmdStr.append(')')
        return cmdStr.toString()

    }

    int makeInsertCommandStr(StringBuilder cmdStr, int cnt , DslObject model, String prefix ) {
        Map<String, DslModelItem> props = model.objectProperties
        if (props == null)
            return cnt

        for ( entry in props ) {
            DslModelItem item = entry.value
            if ( isColumnSkipped( item))
                continue

            if ( item instanceof DslProperty ) {
                if (cnt > 0)
                    cmdStr.append(',')
                cnt++
                cmdStr.append('[')
                cmdStr.append( prefix == null?entry.key:prefix+'_'+entry.key)
                cmdStr.append(']')
            } else if ( item instanceof DslObject ) {
                cnt = makeInsertCommandStr(cmdStr,cnt,item,
                    prefix == null ? item.propertyId : prefix + '_' + item.propertyId
                )
            }
        }
        return cnt
    }

    String getUpdateCommandStr() {
        DslObject dslObject = model()
        StringBuilder cmdStr = new StringBuilder()
        cmdStr.append('UPDATE ')
        cmdStr.append(getTableName())
        cmdStr.append(' SET ')
        makeUpdateCommandStr(cmdStr,0,dslObject,null)

        cmdStr.append(' WHERE ')
        dslObject.entityIdProperty
        cmdStr.append('[')
        cmdStr.append(dslObject.entityIdProperty.propertyId)
        cmdStr.append(']=?')
        return cmdStr.toString()

    }

    int makeUpdateCommandStr(StringBuilder cmdStr, int cnt , DslObject model, String prefix) {
        Map<String, DslModelItem> props = model.objectProperties
        if (props == null)
            return cnt

        for ( entry in props ) {
            DslModelItem item = entry.value
            if ( isColumnSkipped(item))  //here identity is expected
                continue

            if ( item instanceof DslProperty ) {
                if (cnt > 0)
                    cmdStr.append(',')
                cnt++
                cmdStr.append('[')
                cmdStr.append(prefix == null?entry.key:prefix+'_'+entry.key)
                cmdStr.append(']=?')
            }
            else if ( item instanceof DslObject ) {
                cnt = makeUpdateCommandStr(cmdStr,cnt,item,
                        prefix == null ? item.propertyId : prefix + '_' + item.propertyId
                )
            }
        }
        return cnt

    }

    void setStatementParam(PreparedStatement statement, int index, DslProperty prop, Object value) {

        switch (prop.type) {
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
                    java.sql.Date date = java.sql.Date.valueOf(localDate)
                    statement.setDate(index,date)
                }
                break
            case DslType.Datetime:
                if ( value == null )
                    statement.setNull(index, Types.TIMESTAMP)
                else{
                    LocalDateTime localDate = (LocalDateTime)value
                    java.sql.Timestamp ts = java.sql.Timestamp.valueOf(localDate)
                    statement.setTimestamp(index,ts)
                }
                break
            case DslType.Time:
                if ( value == null )
                    statement.setNull(index, Types.TIME)
                else{
                    LocalTime localDate = (LocalTime)value
                    java.sql.Time time = java.sql.Time.valueOf(localDate)
                    statement.setTime(index,time)
                }
                break
            case DslType.Json:
                if ( value == null )
                    statement.setNull(index, Types.NVARCHAR)
                else {
                    String jsonString = getObjectMapper().writeValueAsString(value)
                    statement.setString(index,jsonString)
                }
                break
            default :
                throw new IllegalArgumentException("Jdbc binding type: ${prop.type} not defined for index: ${index}")

        }
    }

    PreparedStatement getUpsertStatement(Connection connection, TransactionContext ctx){
        PreparedStatement statement = (PreparedStatement)ctx.getCloseable(beanName+'-upsert')
        if ( statement == null ) {
            statement = connection.prepareStatement(getUpsertCommandStr())
            ctx.putCloseable(beanName+'-upsert',statement)
        }
        return statement
    }

    PreparedStatement getInsertStatement(Connection connection, TransactionContext ctx){
        PreparedStatement statement = (PreparedStatement)ctx.getCloseable(beanName+'-insert')
        if ( statement == null ) {
            statement = connection.prepareStatement(getInsertCommandStr())
            ctx.putCloseable(beanName+'-insert',statement)
        }
        return statement
    }

    PreparedStatement getUpdateStatement(Connection connection, TransactionContext ctx){
        PreparedStatement statement = (PreparedStatement)ctx.getCloseable(beanName+'-update')
        if ( statement == null ) {
            statement = connection.prepareStatement(getUpdateCommandStr())
            ctx.putCloseable(beanName+'-update',statement)
        }
        return statement
    }

    int applyStatementParams(PreparedStatement statement, MapExt entity, int initialCount) {
        DslObject model = model()
        Map<String, DslModelItem> props = model.objectProperties
        if ( props == null )
            return initialCount

        int i = initialCount
        for ( entry in props ) {
            DslModelItem prop = entry.value
            if ( isColumnSkipped(prop) )
                continue

            if ( prop instanceof DslProperty )
                setStatementParam(statement, ++i, prop, entity.get(entry.key))
            else  if ( prop instanceof DslObject )
                i = applyStatementParams(statement,entity.map(entry.key),i)
        }
        return i
    }

    int applyPkStatementParam( PreparedStatement statement, MapExt entity, int initialCount ) {
        DslObject model = model()
        DslProperty prop = model.entityIdProperty
 //       Assert.notNull(prop)?.message("Entity does not contain PK")

        setStatementParam(statement, ++initialCount, prop, entity.get(prop.propertyId))
        return initialCount

     }

    void insert(Connection connection, MapExt entity, TransactionContext ctx = null ){
        if  (ctx == null)
            ctx = tctx()

        PreparedStatement statement = getInsertStatement(connection,ctx)
        applyStatementParams(statement, entity, 0)
        statement.execute()

    }

    void update(Connection connection, MapExt entity, TransactionContext ctx = null ){
        if  (ctx == null)
            ctx = tctx()

        PreparedStatement statement = getUpdateStatement(connection,ctx)
        int pcount = applyStatementParams(statement, entity,0)
        applyPkStatementParam(statement, entity, pcount)
        statement.execute()

    }

    void truncateTable() {
        collection().groovySql(false,null, connection ->
            connection.execute ( 'TRUNCATE TABLE '+getTableName())
        )
    }

    void deleteAll() {
        collection().groovySql(false,null,connection ->
            connection.execute ( 'DELETE FROM '+getTableName())
        )
    }

    PreparedStatement batchUpsert(Connection connection, MapExt entity,TransactionContext ctx = null) {
        if (ctx == null)
            ctx = tctx()

        PreparedStatement statement = getUpsertStatement(connection,ctx)
        int pcount = applyStatementParams(statement, entity,0)
        pcount = applyStatementParams(statement, entity, pcount)
        applyPkStatementParam(statement, entity, pcount)
        statement.addBatch()
        return statement
    }

    PreparedStatement batchUpdate(Connection connection, MapExt entity,TransactionContext ctx = null) {
        if (ctx == null)
            ctx = tctx()

        PreparedStatement statement = getUpdateStatement(connection,ctx)
        int pcount = applyStatementParams(statement, entity,0)
        applyPkStatementParam(statement, entity, pcount)

        statement.addBatch()
        return statement
    }

    PreparedStatement batchInsert(Connection connection, MapExt entity,TransactionContext ctx = null) {
        if (ctx == null)
            ctx = tctx()

        PreparedStatement statement = getInsertStatement(connection,ctx)
        applyStatementParams(statement, entity, 0)
        statement.addBatch()
        return statement
    }

    void delete(SqlQuery query){
        collection().groovySql(false,null, connection ->
            connection.execute ( 'DELETE FROM '+getTableName() + ' WHERE ' + query.getSql())
        )
    }

    MongoCollection<Document> collection(DslObject meta) {
        coreClientFactory.getCollection(this.connectionName,this.collection,meta?:model())
    }

    @Override
    DeleteResult deleteManyExecute (Bson filter, int top ) {
        DeleteResult result = collection(null).deleteMany(filter, top)
        return result
    }

    @Override
    UpdateResult updateManyExecute (Bson filter, Bson update, UpdateOptions updateOptions) {
        UpdateResult result = updateOptions ==null ? collection(null).updateMany(filter,update)
                :collection(null).updateMany(filter,update, updateOptions)
        return result
    }


}