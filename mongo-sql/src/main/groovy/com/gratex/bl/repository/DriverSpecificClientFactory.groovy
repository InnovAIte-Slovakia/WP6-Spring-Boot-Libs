// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.repository

import com.gratex.bl.boot.utils.db.ConnectionAutoClose
import com.gratex.bl.database.TransactionSupport
import com.gratex.bl.interfaces.persistence.CoreClientFactory
import com.mongodb.client.ClientSession
import com.mongodb.client.MongoClient
import com.mongodb.client.MongoDatabase
import groovy.transform.CompileStatic
import org.bson.codecs.configuration.CodecRegistry
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.util.Assert

import javax.sql.DataSource
import java.sql.Connection
import java.util.function.Function

@CompileStatic
abstract class DriverSpecificClientFactory implements CoreClientFactory, InitializingBean {
    static final Logger logger = LoggerFactory.getLogger(DriverSpecificClientFactory.class)

    @Value('${sql.client.uri.logInfoAfterCreated:true}')
    private boolean logInfoAfterCreated

    @Value('${sql.client.uri.ddlAuto:}')
    private String ddlAuto

    @Value('${sql.client.uri.dropExclude:}')
    private String dropExclude

    @Autowired
    Map<String, DataSource> dataSources

    @Autowired(required = false)
    List<DdlInit> ddlInitList

    boolean isSessionScope() {
        return this.getDatabase().session() != null
    }

    ClientSession session() {
        return new ClientSession(getDatabase().session())
    }

    @Override
    CodecRegistry getCodecRegistry() {
        return new CodecRegistry()
    }

    @Override
    <T> T withTransaction(String connectionName, int isolationLevel, Function<ClientSession, T> block) {
        MongoDatabase db = getDatabase(connectionName)

        TransactionSupport.Transaction transaction
        try {
            transaction = db.beginTransaction(isolationLevel)
            T result = block.apply(new ClientSession(transaction.session()))
            transaction.commit()
            return result
        } catch (Exception ex) {
            if (transaction != null) {
                try {
                    transaction.rollback()
                } catch (Exception exc) {
                    ex.addSuppressed(exc)
                }
            }
            throw ex
        } finally {
            if (transaction != null)
                transaction.close()
        }

    }

    @Override
    <T> T withScope(String connectionName, int isolationLevel, Function<ClientSession, T> block) {
        MongoDatabase db = getDatabase(connectionName)

        try (TransactionSupport.Transaction transaction = db.withScope(isolationLevel)) {
            return block.apply(new ClientSession(transaction.session()))
        }
    }

    @Autowired(required = false)
    ConnectionAutoClose connectionAutoClose

    @Autowired
    MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter

    /**
     *
     * @param name logical connection name
     * @return mongo database for given logical name
     */
    @Override
    MongoClient getConnection(String name, boolean throwException = true) {
        if (name == null)
            return new MongoClient(ddlAuto == 'drop', dropExclude, dataSources.values().first()).connectionAutoClose(connectionAutoClose).convert(new Function<Object, Object>() {
                @Override
                Object apply(Object o) {
                    return mappingJackson2HttpMessageConverter.getObjectMapper().convertValue(o, Map.class)
                }
            })
        else {
            DataSource ds = dataSources.get(name + 'DataSource')
            if (throwException)
                Assert.notNull(ds, "Datasource not defined ${name}")
            else
                return null
            return new MongoClient(ddlAuto == 'drop', dropExclude, ds).connectionAutoClose(connectionAutoClose).convert(new Function<Object, Object>() {
                @Override
                Object apply(Object o) {
                    return mappingJackson2HttpMessageConverter.getObjectMapper().convertValue(o, Map.class)
                }
            })
        }

    }

    @Override
    MongoDatabase getDatabase(String name, boolean throwException = true) {
        MongoClient client = getConnection(name, throwException)
        if (client == null)
            return null

        return client.getDatabase(null)

    }

    @Override
    void afterPropertiesSet() throws Exception {
        if (ddlInitList) {
            for (def i in ddlInitList) {
                withTransaction(null, Connection.TRANSACTION_READ_COMMITTED, ses -> {
                    i.init(ses.connection)
                })
            }
        }
    }

}
