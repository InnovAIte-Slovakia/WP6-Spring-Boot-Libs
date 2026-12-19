package com.gratex.bl.batch

import com.google.common.io.Files
import com.gratex.bl.interfaces.cache.EnumCacheService
import com.gratex.bl.interfaces.persistence.CoreClientFactory
import com.gratex.bl.interfaces.persistence.RegistryService
import com.gratex.bl.util.GroovyResourceEvaluator
import com.gratex.bl.util.JsonDataEvaluator
import com.gratex.bl.util.ResourceEvaluator
import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.io.Resource
import org.springframework.stereotype.Component
import org.springframework.util.Assert

import java.util.zip.CRC32

@Component
@CompileStatic
class DeployBatch extends BatchProcessor implements InitializingBean{

	public static final String PATCH_CURRENT = 'patch.current.version'
    public static final String PATCH_EXPECTED = 'patch.expected.version'
    public static final String EVAL_CURRENT = 'eval.current.version'
    public static final String EVAL_EXPECTED = 'eval.expected.version'
    public static final String DATA_DIR = '/data/'
    public static final String PATCH_DIR = '/patch/'
    public static final String EVAL_DIR = '/eval/'

    @Autowired
	RegistryService registryService

	@Autowired
	GroovyResourceEvaluator groovyResourceEvaluator

    @Autowired
    List<ResourceEvaluator> resourceEvaluators

    @Autowired
    JsonDataEvaluator jsonDataEvaluator

    @Autowired
    CoreClientFactory coreClientFactory

    @Autowired
    EnumCacheService enumCacheService

    @Autowired(required = false)
    DeployBatchFilter batchFilter

	@Override
	void afterPropertiesSet() throws Exception {
		cronService.add( beanName, "0 0/1 * * * ?"  , this )
	}

	@Override
	void execute(Map context) {
        try {
            executePatches(PATCH_DIR, PATCH_CURRENT, PATCH_EXPECTED)
            executeData()
            executePatches(EVAL_DIR, EVAL_CURRENT, EVAL_EXPECTED)
            //this will execute patch job only once.
            cronService.remove(beanName)
            Thread.sleep(10*1000)
            enumCacheService.releaseAll(System.currentTimeMillis())
        } catch (Exception ex ) {
            // in case of exception plan another deployment
            logger.warn("Failed to initialize enum data or applying patches, deploy batch scheduled in 5 min", ex)
            cronService.remove(beanName)
            cronService.add( beanName, "0 0/5 * * * ?"  , this )
        }
    }

     CRC32 calculateCrc(InputStream input) throws IOException {
        CRC32 crc = new CRC32()
        int bytesRead
        byte[] buffer = new byte[8192]
        while((bytesRead = input.read(buffer)) != -1) {
            crc.update(buffer, 0, bytesRead)
        }
        return crc
    }

    boolean iterateData( List<Pair<String,Resource>> resources, Closure closure ) {
        iterateData(resources, true, closure)
    }

    boolean iterateData( List<Pair<String,Resource>> resources, boolean sort, Closure closure ) {
        //calculate checkSum
        boolean change = false

        if(sort) {
            resources.sort((a, b) -> a.right().filename <=> b.right().filename)
        }

        for ( Pair<String,Resource> res in resources) {
            if(batchFilter != null && !batchFilter.test(res)){
                continue
            }
            long crc32 = 0
            res.right().getInputStream().withCloseable ( is->
                crc32 = calculateCrc(is).getValue()
            )

            Long lastCrc32 = registryService.getLong(DATA_DIR + res.right().filename)
            if ( crc32 != lastCrc32 ) {
                closure(res)
                registryService.putLong(DATA_DIR + res.right().filename, crc32)
                change = true
            }

        }
        return change
    }

    /* class JsonResource{
        String name
        Resource resource

        String reference
        Set<String> dependsOn = new HashSet<>()

        JsonResource(String name, Resource resource) {
            this.name = name
            this.resource = resource

            resource.getInputStream().withCloseable { is ->
                def j = new JsonSlurper().parse(is)
                String service = j.getAt('service').toString()

                JsonEntityService bean = (JsonEntityService)applicationContext.getBean(service)
                reference = bean.getRepository().getName()
                def model = bean.getModel()
                traverseModel(model)
            }
        }

        def traverseModel(DslModelItem i){
            if( i instanceof DslObject ){
                DslObject o = (DslObject)i
                for(Map.Entry<String, DslModelItem> p in o.objectProperties){
                    traverseModel(p.value)
                }
            }
            if( i instanceof DslArray ){
                DslArray a = (DslArray)i
                traverseModel(a.getItems())
            }
            if( i instanceof DslOneOf ){
                DslOneOf o = (DslOneOf)i
                if( o.getTypes() ){
                    for(def t in o.getTypes()){
                        traverseModel(t)
                    }
                }
            }
            if( i instanceof DslProperty ){
                DslProperty p = (DslProperty)i
                if( p.getRef() ){
                    def repo = p.getRef().getRepository()
                    if(repo) dependsOn.add(repo.getName())
                }
            }
        }

        def filterOut(Set<String> included){
            dependsOn = dependsOn.findAll { included.contains(it) }
            dependsOn.remove(reference)
        }

        def resolved(List<JsonResource> dep){
            for(JsonResource i in dep){
                dependsOn.remove(i.reference)
            }
        }

        boolean isResolved(){
            dependsOn.isEmpty()
        }

        void countRef(Map<String, Integer> refCount){
            for(String i in dependsOn){
                Integer c = refCount.get(i)
                if(c == null) c = 0
                refCount.put(i, c + 1)
            }
        }

        Pair<String,Resource> toPair(){
            new Pair<String,Resource>(name, resource)
        }
    } */

    void executeData() {
/*
        List<JsonResource> jsonResources = []
        groovyResourceEvaluator.getResourcesInFolder(DATA_DIR , '*.json').each { Pair<String, Resource> res ->
            jsonResources.add(new JsonResource(res.left(), res.right()))
        }

        Set<String> included = new HashSet<>()
        jsonResources.each { included.add( it.reference ) }
        jsonResources.each { it.filterOut(included) }

        List<JsonResource> sortedResources = []
        while (!jsonResources.isEmpty()){
            def toAdd =  jsonResources.findAll { it.isResolved() }
            if(toAdd.isEmpty()){
                // something if-i circular-reference ???
                Map<String, Integer> refCount = new HashMap<>()
                jsonResources.each { it.countRef(refCount) }
                def max = refCount.max { it.value }

                toAdd =  jsonResources.findAll { it.reference == max.key }
            }

            toAdd.sort((a, b) -> a.resource.filename <=> b.resource.filename)

            sortedResources.addAll(toAdd)
            jsonResources.removeAll(toAdd)

            for(def k in jsonResources){
                k.resolved(toAdd)
            }
        }

        List<Pair<String,Resource>> jsonPairs = []
        sortedResources.each { jsonPairs.add(it.toPair())}
*/
        // boolean change1 = iterateData( jsonPairs, false ){ Pair<String,Resource> res ->
        boolean change1 = iterateData( groovyResourceEvaluator.getResourcesInFolder(DATA_DIR , '*.json') ){ Pair<String,Resource> res ->
            jsonDataEvaluator.evalJsonDataResource(res.left())
        }

        boolean change2 = iterateData( groovyResourceEvaluator.getResourcesInFolder(DATA_DIR , '*.groovy') ){ Pair<String,Resource> res ->
            groovyResourceEvaluator.evalResource(res.left(), [
                    applicationContext: applicationContext
            ])
        }

        if ( change1 || change2 ) {
            coreClientFactory.clearCache()
            enumCacheService.releaseAll(System.currentTimeMillis())
        }
    }

    void executePatches(String folder, String current, String expected) {

        long currentVersion = (Long)(registryService.getLong(current) ?: 0)
        List<Pair<String,Resource>> resources = groovyResourceEvaluator.getResourcesInFolder(folder , '*.*')
        if (!resources)
            return

        long nextVersion = currentVersion + 1
        String prevFileName = '<First File>'

        resources.sort { a, b -> a.right().filename <=> b.right().filename }

        //check patch number ordering, find last executed version
        resources.each { Pair<String,Resource> res ->
            boolean cont = true
            if(batchFilter != null && !batchFilter.test(res)){
                cont = false
            }

            if(cont) {
                Resource resFile = res.right()
                Assert.isTrue(resFile.filename ==~ /^\d{4}\..*$/,
                        "FileName ${resFile.filename} does not follow naming convention dddd.*")

                long resVersion = Long.parseLong(resFile.filename.substring(0, 4))

                if (resVersion <= currentVersion)
                    return

                Assert.isTrue(resVersion == nextVersion,
                        "FileName ${resFile.filename} does not succeed previous file $prevFileName. Last applied patch version is $currentVersion")

                nextVersion++
                prevFileName = resFile.filename
            }
        }

        if (currentVersion == nextVersion - 1)
            return //nothing to be executed

        registryService.putLong(expected, nextVersion - 1)

        // process all patches from current version
        resources.each { Pair<String,Resource> res ->
            Resource resFile = res.right()
            long resVersion = Long.parseLong(resFile.filename.substring(0, 4))

            if (resVersion <= currentVersion)
                return

            String extension = Files.getFileExtension(resFile.filename)
            boolean exec = false
            for ( evaluator in resourceEvaluators) {
                if ( evaluator.extension == extension) {
                    exec = true
                    evaluator.evalResource(res.left(), [
                            applicationContext: applicationContext
                    ])
                }
            }

            Assert.isTrue(exec,
                    "FileName: ${resFile.filename} extension is not supported")

            currentVersion++
            registryService.putLong(current, currentVersion)

        }

        coreClientFactory.clearCache()
        enumCacheService.releaseAll(System.currentTimeMillis())
    }
}
