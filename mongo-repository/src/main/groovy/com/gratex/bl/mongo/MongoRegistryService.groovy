// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.mongo

import com.gratex.bl.interfaces.persistence.RegistryService
import com.gratex.bl.util.Assert
import com.mongodb.client.MongoCollection
import com.mongodb.client.model.*
import groovy.transform.CompileStatic
import org.bson.Document
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import java.time.LocalDate
import java.time.LocalDateTime

import static com.gratex.bl.dsl.DslFactory.object
import static com.gratex.bl.dsl.DslFactory.string
import static com.mongodb.client.model.Filters.eq


/**
 * This bean provides feature for simple persistent registers (key/value pairs)
 * implemented in most effective way (direct use of mongo/jongo driver). The
 * registers can be used to store state of whole application, e.g. amount of
 * work or time period processed in some batch processes. Example can be CDC,
 * change data capture scenario where application copies/transforms data to some
 * other collections for reporting or data synchronization
 *
 */
@Component
@CompileStatic
class MongoRegistryService implements InitializingBean , RegistryService {
    private final static Logger logger = LoggerFactory.getLogger(MongoRegistryService.class)

    @Autowired
    MongoClientFactory mongoClientFactory

    MongoCollection<Document> collection


    @Override
    void afterPropertiesSet() throws Exception {
        this.collection = mongoClientFactory.getCollection('fw.registry',object ( [
                        name: string(),
                        value: object()
                ]
        ))
        try {
            this.collection.createIndex(new Document('name', 1), new IndexOptions().unique(true))
        }catch (Exception exc){
            logger.error(exc.getMessage(), exc)
        }
    }

    @Override
    Boolean getWithUpdate(String name, Boolean val){
        def register = collection.findOneAndUpdate(
                eq("name", name),
                Updates.set('value', val),
                new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.BEFORE)
            )

        if(register == null) return null

        return (Boolean)register.get("value")
    }

    protected Object getValue(String name) {

        Assert.notNull(name)?.message( 'name')

        Document register = collection.find(eq("name", name)).first()
        if (register == null) {
            return null
        }

        return register.get("value")
    }

    protected void putValue(String name, Object value) {
        Assert.notNull(name)?.message( 'name')

        collection.replaceOne(eq("name", name),
                new Document ([name: name, value: value]) , new ReplaceOptions().upsert(true) )

    }

    String getString(String name) {
        String val = (String) getValue(name)
        return val
    }

    Long getLong(String name) {
        Long val = (Long) getValue(name)
        return val
    }

    BigDecimal getDecimal(String name) {
        BigDecimal val = (BigDecimal) getValue(name)
        return val
    }

    Integer getInt(String name) {
        Integer val = (Integer) getValue(name)
        return val
    }

    Boolean getBoolean(String name) {
        Boolean val = (Boolean) getValue(name)
        return val
    }

    void putString(String name, String value) {
        putValue(name, value)
    }

    void putLong(String name, Long value) {
        putValue(name, value)
    }

    void putDecimal(String name, BigDecimal value) {
        putValue(name, value)
    }

    void putInt(String name, Integer value) {
        putValue(name, value)
    }

    void putBoolean(String name, Boolean value) {
        putValue(name, value)
    }

    void delete(String name) {
        collection.deleteOne(eq("name", name))
    }

    LocalDateTime getDateTime(String name) {
        String res = getString(name)
        if (res == null) {
            return null
        }
        return LocalDateTime.parse(res)
    }

    LocalDate getDate(String name) {
        String res = getString(name)
        if (res == null) {
            return null
        }
        return LocalDate.parse(res)
    }

    void putDate(String name, LocalDate value) {
        putValue(name, value?.toString())

    }

    void putDateTime(String name, LocalDateTime value) {
        putValue(name, value?.toString())

    }

    /**
     * Returns value of registry with specific default min date time. This
     * default value is useful for all CDC scenarios
     *
     * @param name
     * @return
     */
    LocalDateTime getTimeStamp(String name) {
        LocalDateTime res = getDateTime(name)
        return res == null ? LocalDateTime.of(1970,1,1,0,0) : res
    }

    /**
     * Puts timestamp value into register. Usually this is timestamp of data
     * successfully processed based on _modified date.
     *
     * @param name
     * @param value
     */
    void putTimeStamp(String name, LocalDateTime value) {
        Assert.notNull(value)?.message('value')

        putDateTime(name, value)

    }

    List<Document> getAll() {
        return collection.find().toList()
    }

}
