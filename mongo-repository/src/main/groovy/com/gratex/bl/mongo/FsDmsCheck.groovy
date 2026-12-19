package com.gratex.bl.mongo
/*
@Component
@CompileStatic
class FsDmsCheck extends AbstractCronJob {
    static Logger logger = LoggerFactory.getLogger(FsDmsCheck.class)

    @Override
    String cronId() {
        return 'fsDmsCheck'
    }

    @Override
    String cron() { '0 0 22 * * ?' }

    @Autowired(required = false)
    DmsDbFilter dbFilter

    @Autowired
    MongoClientFactory mongoClientFactory

    @Autowired
    FileStorageService dms

    @Override
    void run() {
        MongoDatabase db = mongoClientFactory.getDatabase()
        def col = db.getCollection('dms.orphans.status')

        def s = new LocalDateTime().toString()

        col.deleteMany(Filters.exists('status', true))
        Document d = new Document('status', 'inprogress')
        d.put('startedAt', s)
        col.insertOne(d)

        logger.info('start')
        try{
            doRun()
        }catch(Exception exc){
            logger.error(exc.getMessage(), exc)
        }
        logger.info('done')

        def col2 = db.getCollection('dms.orphans')
        def z = col2.countDocuments(Filters.eq('reason', 'zombie dms document'))
        def m = col2.countDocuments(Filters.eq('reason', 'missing dms document in dms storage'))

        col.deleteMany(Filters.exists('status', true))
        d = new Document('status', 'done')
        d.put('startedAt', s)
        d.put('finishedAt', new LocalDateTime().toString())

        ArrayList l = new ArrayList(2)
        l.add(['reason' : 'zombie dms document', 'count' : z])
        l.add(['reason' : 'missing dms document in dms storage', 'count' : m])
        d.put('reasons', l)

        col.insertOne(d)
    }

    void doRun() {
        MongoDatabase db = mongoClientFactory.getDatabase()

        def col = db.getCollection('dms.orphans')

        def opt = new UpdateOptions().upsert(true)
        def time = new LocalDateTime().toString()

        long cnt = 0

        List<UpdateOneModel<Document>> updates = new ArrayList<>(100)

        dms.forEach{ FileInfo f ->
            cnt ++

            UpdateOneModel m =new UpdateOneModel(Filters.eq('key', f.fileId()),
                    Updates.combine(
                            Updates.inc('times', 1),
                            Updates.set('discoveredAt', time),
                            Updates.set('used', 0),

                            Updates.setOnInsert('reason', 'zombie dms document'),
                            Updates.setOnInsert('firstDiscoveredAt', time),
                            Updates.setOnInsert('dmsId', f.fileId()),
                            Updates.setOnInsert('key', f.fileId())
                    ), opt
                )

            updates.add(m)

            if(updates.size() >= 100){
                col.bulkWrite(updates)
                updates = new ArrayList<>(100)
            }
        }

        if(updates.size() > 0) {
            col.bulkWrite(updates)
            updates = new ArrayList<>(100)
        }

        logger.info('count '+cnt)

        def names = new HashSet<String>()
        db.listCollectionNames().iterator().withCloseable {c ->
            while (c.hasNext())names.add(c.next())
        }

        names.remove('dms.orphans')
        for(nm in names){
            def c = db.getCollection(nm)

            Bson proj = null
            if(dbFilter != null){
                def fields = dbFilter.test(nm)
                if(fields != null){
                    if(fields.isEmpty()){
                        continue
                    }
                    def tmp = fields.collect {it.join('.')}.toList()
                    proj = Projections.include(tmp)
                }
            }

            def cur = c.find()
            if(proj != null) cur = cur.projection(proj)

            cur.iterator().withCloseable {it ->
                while (it.hasNext()){
                    def doc = it.next()
                    traverse(doc, doc, nm, new ArrayList<String>(0), col, updates, opt)

                    if(updates.size() >= 100){
                        col.bulkWrite(updates)
                        updates = new ArrayList<>(100)
                    }
                }
            }

        }

        if(updates.size() > 0){
            col.bulkWrite(updates)
        }

        col.deleteMany(Filters.and(
                Filters.exists('collection', false),
                Filters.ne('used', 0)
        ))

    }

    def traverse(Object o, Document doc, String nm, List<String> path, MongoCollection<Document> col, List<UpdateOneModel<Document>> updates, UpdateOptions opt){
        if(o instanceof String){
            String id = o.toString()
            if(id.matches('^([0-9]{4})-([0-9]{1,2})-([0-9]{1,2})-([0123456789abcdef]{32})$')){

                def res = col.updateOne(Filters.eq('key', id), Updates.inc('used', 1))
                if(res.getModifiedCount() == 0){
                    def time = new LocalDateTime().toString()

                    UpdateOneModel m = new UpdateOneModel(Filters.eq('key', nm+':'+id),
                            Updates.combine(
                                    Updates.inc('times', 1),
                                    Updates.set('discoveredAt', time),

                                    Updates.setOnInsert('id', doc.get('_id')),
                                    Updates.setOnInsert('fk', path.join('.')),
                                    Updates.setOnInsert('collection', nm),
                                    Updates.setOnInsert('reason', 'missing dms document in dms storage'),
                                    Updates.setOnInsert('firstDiscoveredAt', time),
                                    Updates.setOnInsert('dmsId', id),
                                    Updates.setOnInsert('key', nm+':'+id)
                            ), opt
                        )

                    updates.add(m)
                }
            }
        }else if(o instanceof Collection){
            Collection c = (Collection)o
            for(Object q in c){
                traverse(q, doc, nm, path, col, updates, opt)
            }
        }else if(o instanceof Map){
            Map<String, Object> m = (Map)o
            for(e in m.entrySet()){
                def np = new ArrayList(path.size() + 1)
                np.addAll(path)
                np.add(e.key)

                traverse(e.value, doc, nm, np, col, updates, opt)
            }
        }
    }

}
*/