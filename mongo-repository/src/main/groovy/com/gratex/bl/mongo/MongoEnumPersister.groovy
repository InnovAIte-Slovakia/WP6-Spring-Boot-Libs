package com.gratex.bl.mongo

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.EnumPersister
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component



@Component
@CompileStatic
class MongoEnumPersister implements EnumPersister, InitializingBean{
    final static Logger logger = LoggerFactory.getLogger(MongoEnumPersister)

    @Autowired
    MongoClientFactory mongoClientFactory

    @Autowired(required = false)
    EnumPersisterCustomizer customizer

    @Override
    void afterPropertiesSet() throws Exception {
    }

    private static final Set<String> processed = Collections.synchronizedSet(new HashSet<String>())

    @Override
    void save(String name, List<MapExt> dataIn) {

         List data = dataIn

        //in dev mode skip data extractor
        if ( ApplicationEnvironment.modeDev )
            return

        if (data == null || data.isEmpty()) {
            return
        }

        if(!processed.add(name)){
            return
        }

        try {
            def nm = '\"enum.' + name + '"'

            Map<String, String> colls = [:]
            for(def i : data){
                computeTypes(colls, i, '')
            }

            if(colls.isEmpty()){
                return
            }

            mongoClientFactory.database.session {   con ->
                con.prepareStatement("drop table if exists $nm ").withCloseable { ps ->
                    ps.executeUpdate()
                }

                def cls = colls.collect { it.key + ' ' + it.value + ' NULL' }

                con.prepareStatement("create table $nm ( ${ cls.join(', ') } )").withCloseable { ps ->
                    ps.executeUpdate()
                }

                def sqlIns = "insert into $nm ( ${ colls.keySet().join(', ') } ) values  ( ${ colls.keySet().collect { x -> '?' }.join(', ') } )"

                con.prepareStatement(sqlIns.toString()).withCloseable {ps ->
                    for (def i : data) {
                        int ind = 1
                        for (def k : colls.keySet()) {
                            def ks = k.split('\\_')
                            def vv = bind(Arrays.asList(ks), i)
                            vv = convert(vv)
                            ps.setObject(ind, vv)
                            ind++
                        }
                        ps.addBatch()
                    }
                    ps.executeBatch()
                }
            }


        }catch(Exception exc){
            logger.info(exc.getMessage(), exc)
        }

    }

    Object bind(List<String> keys, Object i){
        if(i == null){
            return null
        }
        if(keys.isEmpty()){
            return i;
        }

        def k = keys.get(0)
        if(i instanceof Map){
            return bind( keys.subList(1, keys.size()), i.get(k) )
        }

        return null
    }

    Object convert(Object o){
        if(o instanceof LocalizedString){
            return o.toString()
        }
        return o
    }

    def computeTypes(Map<String, String> colls, Map i, String prefix){
        for(String k in i.keySet()){
            String tpe = null

            def v = i.get(k)
            if(v instanceof String){
                tpe = 'varchar'
            }else if(v instanceof Number){
                if(v instanceof Long || v instanceof Integer){
                    tpe = 'bigint'
                }else{
                    tpe = 'decimal'
                }
            }else if(v instanceof Map){
                computeTypes(colls, (Map) v, prefix + k + '_')
            }

            if(tpe) {
                colls.put(prefix + k, tpe)
            }
        }
    }

}
