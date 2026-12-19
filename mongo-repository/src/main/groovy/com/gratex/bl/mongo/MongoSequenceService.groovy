package com.gratex.bl.mongo

import com.gratex.bl.config.SequencerLeaseRangeConfig
import com.gratex.bl.dsl.DslFactory
import com.gratex.bl.interfaces.cache.EnumCacheListener
import com.gratex.bl.interfaces.persistence.SequenceService
import com.mongodb.client.MongoCollection
import com.mongodb.client.model.FindOneAndUpdateOptions
import com.mongodb.client.model.ReturnDocument
import groovy.transform.CompileStatic
import org.bson.Document
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

import java.sql.Connection
import java.util.concurrent.ConcurrentHashMap

import static com.gratex.bl.dsl.DslFactory.object
import static com.mongodb.client.model.Filters.eq
import static com.mongodb.client.model.Updates.inc

@Component
@CompileStatic
class MongoSequenceService implements InitializingBean, SequenceService, EnumCacheListener {

    @Autowired
    MongoClientFactory mongoClientFactory

    @Autowired(required=false)
    SequencerLeaseRangeConfig sequencerLeaseRangeConfig

    MongoCollection<Document> collection

    final Map<String,Integer> leaseRangeSizes = new ConcurrentHashMap<>()

    final Map<String, AllocatedRange> leaseCurrent = new ConcurrentHashMap<>()

    @Value('${application.sequence.size:100}')
    public int sequenceDefaultSize

    @Override
    void onReleaseAll(long time){
        leaseCurrent.clear()
    }

    @Override
    void afterPropertiesSet() throws Exception {
        this.collection = mongoClientFactory.getCollection('fw.sequence',object([
                        _id: DslFactory.string(),
                        seq: DslFactory.int64()
                ]
        ))

        if ( sequencerLeaseRangeConfig != null ) {
            this.leaseRangeSizes.putAll ( sequencerLeaseRangeConfig.leaseRangeSizes)
        }
    }


    @Override
    Long allocateNextRange (String name, int size) {
        mongoClientFactory.withTransaction(null , Connection.TRANSACTION_READ_COMMITTED, session ->{
            Document ret =
                    collection.findOneAndUpdate(
                            eq('_id', name),
                            inc('seq', size),
                            new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER)
                    )
            Long result =  (Long)ret.seq
            return result
        })
    }

    class AllocatedRange{

        final int range
        final String name

        int offset = 0
        long index = 0

        AllocatedRange(String name, int range) {
            this.range = range
            this.name = name
        }

        Long next(){
            synchronized(this) {
                for (; ;) {
                    offset --
                    if (offset >= 0) {
                        return index - offset
                    }

                    index = allocateNextRange(name, range)
                    offset = range
                }
            }
        }
    }

    @Override
    Long getNextSequence(String name) {
        AllocatedRange current = leaseCurrent.get(name)
        if(current == null){
            String leaseName = name
            int splitIndex = leaseName.indexOf('#')
            if ( splitIndex > 0 ) {
                leaseName = leaseName.substring(0,splitIndex)
            }

            Integer range = leaseRangeSizes.getOrDefault(leaseName, sequenceDefaultSize)
            synchronized (leaseCurrent){
                current = leaseCurrent.get(name)
                if(current == null){
                    current = new AllocatedRange(name, range)
                    leaseCurrent.put(name, current)
                }
            }

        }

        return current.next()
    }

    @Override
    String getNextSequence(String name, String formatString) {
        long seq = getNextSequence(name)
        String.format(formatString, seq)
    }
}
