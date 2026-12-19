package com.gratex.bl.controller


import com.gratex.bl.discovery.DiscoveryService
import com.gratex.bl.events.ranges.WorkRequestWorkerState
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.cron.*
import com.gratex.bl.interfaces.events.BatchExecutionEvent
import com.gratex.bl.interfaces.monitoring.TraceInfo
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.model.SecurityModel
import com.mongodb.client.Database
import groovy.transform.CompileStatic
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.responses.ApiResponse
import jakarta.servlet.http.HttpServletResponse
import jdk.management.jfr.FlightRecorderMXBean
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.context.annotation.Lazy
import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.*

import java.lang.management.ManagementFactory
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.atomic.AtomicReference
import java.util.function.Consumer
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@Controller
@CompileStatic
@RequestMapping(value = "/scheduler")
class SchedulerController implements OnNode, ApplicationContextAware{
    static Logger logger = LoggerFactory.getLogger(SchedulerController.class)

    ApplicationContext applicationContext

    @Autowired(required = false)
    BatchIntervalProcessor intervalProcessor

    @Autowired(required = false)
    CronService cronService

    @Autowired(required = false)
    LockManager lockManager

    @Lazy
    @Autowired(required = false)
    ExecuteAsyncService executeAsyncService

    @Autowired
    private DiscoveryService ds

    @Autowired
    TraceInfo traceInfo

    @Autowired
    PermissionService permissionService

    @Override
    String id() { 'schedulerController'}

    @Override
    Serializable run(Serializable params) {
        def host = ds.hostName()

        def m = new HashMap()
        if('running' == params){
            m.put("host", host)
            m.put("running", runningData())
        }else if('list' == params){
            m.put("host", host)
            m.put("list", listData())
        }

        m
    }

    Map addTraceInfo(String id, Map m){
        if(id != null){
            def r = traceInfo.get(id)
            if(r != null){
                def l = []
                for(i in r){
                    l.add([
                        time : LocalDateTime.ofInstant( i.getTime(), ZoneId.of("UTC").normalized() ),
                        detail : i.getData()
                    ])
                }
                m.put('traceInfo', l)
            }
        }
        m
    }

    Serializable listData(){
        def res = new ArrayList()

        if(cronService != null) {
            for(def i in cronService.list()){
                def lr = i.lastRun()
                def dr = i.lastDuration()
                res.add([
                    'id'          : i.id(),
                    'lastRun'     : lr == null ? null : LocalDateTime.ofInstant( Instant.ofEpochMilli(lr), ZoneId.of("UTC").normalized() ),
                    'lastDuration': dr == null ? null : Duration.ofMillis( dr ).toString()
                ])
            }
        }

        res
    }

    Serializable runningData(){
        def r = cronService.running()
        def l = lockManager.locked()
        def i = intervalProcessor.list()

        def s = new HashMap<String, Object>()
        def t = System.currentTimeMillis()

        // handler ,activeThreads
        def workers = WorkRequestWorkerState.state()
        //s.put('workers', workers)

        for(e in r){
            def a = l.find{ it.id == e.id }

            def d = [
                    'actor' : true,
                    'lock' : a != null,
                    'time' : LocalDateTime.ofInstant( Instant.ofEpochMilli(e.started), ZoneId.of("UTC").normalized() ),
                    'lockTime' : ( a == null ? null : Duration.ofMillis(t - a.started).toString() )
            ]

            s.put(e.id, d)
        }

        for(e in l) if(!s.containsKey(e)) s.put(e.id, addTraceInfo(e.id, [
                'actor' : false,
                'lock' : true,
                'lockTime' : Duration.ofMillis(t - e.started).toString()
        ]))

        if(i != null){
            for(CompletableFutureWithProgress j in i){
                Map m = (Map)s.get(j.handler())
                if(m == null){
                    m = [
                        'actor': false,
                        'lock': false
                    ]
                    s.put(j.handler(), m)
                }

                m.put('size', j.size())
                m.put('pageSize', j.pageSize())
                m.put('maxWeight', j.maxWeight())
                m.put('numberOfThreads', j.noOfTreads())
                m.put('done', j.done())
                m.put('queued', j.queued())
                def p = j.percent()
                m.put('progress', p)
                m.put('estimatedTime', LocalDateTime.ofInstant( Instant.ofEpochMilli( t + j.estimatedTime(p) ), ZoneId.of("UTC").normalized() ) )
            }

            for(w in workers){
                Map m = (Map)s.get(w.handler)

                if(m == null){
                    m = [
                            'actor': false,
                            'lock': false,
                            numberOfThreads : w.activeThreads
                    ]
                    s.put(w.handler.toString(), m)
                }

                m.put('activeThreads', w.activeThreads)

            }

        }

        def m = new HashMap<String, Object>(s.size())
        for(e in s.entrySet()){
            if(e.getValue() instanceof Map) {
                m.put(e.getKey(), addTraceInfo(e.getKey(), (Map) e.getValue()))
            }else{
                m.put( e.getKey(), e.getValue() )
            }
        }
        m
    }

    @ResponseBody
    @GetMapping(value = '/running')
    Object running() throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.MONITOR.toString(),
                SecurityModel.BuiltInTokens.BATCH_EXECUTE.toString(),
                SecurityModel.BuiltInTokens.BATCH_MONITOR.toString())

        executeAsyncService.ask(id(), 'running')
    }

    @ResponseBody
    @GetMapping(value = '/running/ui')
    Object runningUi() throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.MONITOR.toString(),
                SecurityModel.BuiltInTokens.BATCH_EXECUTE.toString(),
                SecurityModel.BuiltInTokens.BATCH_MONITOR.toString())

        def ret = []
        def r = executeAsyncService.ask(id(), 'running')
        if(r){
            for(i in (List)r){
                Map ii = (Map)i
                Map ir = (Map)ii.running

                for(def e in ir){
                    def n = [
                        id: e.key,
                        host:  ii.host,
                    ]
                    n.putAll((Map)e.value)
                    ret.add(n)
                }
            }
        }
        ret
    }

    @Operation(
            responses = [
                    @ApiResponse(
                            content = @Content( examples = [
                                    @ExampleObject( name = "BatchIntervalProcessor" , value = ''' 
{
    "host" : "127.0.0.1",
    "list" : {
        "id" : "SomeService",
        "lastRun" : "2024-05-06T12:45:30",
        "lastDuration" : "PT72.345S"        
    }
} 
                    ''')
                            ] )
                    )
            ]
    )

    @ResponseBody
    @GetMapping(value = '/list')
    Object list() throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.MONITOR.toString(),
                SecurityModel.BuiltInTokens.BATCH_EXECUTE.toString(),
                SecurityModel.BuiltInTokens.BATCH_MONITOR.toString())

        executeAsyncService.ask(id(), 'list')
    }


    @ResponseBody
    @GetMapping(value = '/state', produces = 'text/html')
    Object state() throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.MONITOR.toString(),
                SecurityModel.BuiltInTokens.BATCH_EXECUTE.toString(),
                SecurityModel.BuiltInTokens.BATCH_MONITOR.toString())

        try {
            return executeAsyncService.state()
        }catch (Exception e){
            logger.error(e.message, e)
            return "Cluster is not initialized"
        }
    }

    @ResponseBody
    @PostMapping(value = '/run/{id}', consumes = MediaType.APPLICATION_JSON_VALUE)
    void run(@PathVariable(name = "id") String id) throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.BATCH_EXECUTE.toString())
        if(cronService == null)
            return
        cronService.run(id)
    }

    @ResponseBody
    @PostMapping(value = '/run-event/{batchId}/entity/{entityType}/entity-id/{entityId}', consumes = MediaType.APPLICATION_JSON_VALUE)
    void run(@PathVariable(name = "batchId") String batchId, @PathVariable(name = "entityType") String entityType, @PathVariable(name = "entityId") String entityId,
             @RequestBody(required = false) Map params) throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.BATCH_EXECUTE.toString())
        if(cronService == null)
            return

        EntityService service = applicationContext.getBean(entityType+'Service', EntityService )
        BatchExecutionEvent batch = applicationContext.getBean(batchId, BatchExecutionEvent )
        service.update(entityId, (Map)null, new Consumer<EntityContext>(){
            @Override
            void accept(EntityContext ctx) {
                batch.runAsync( ctx, params == null ? [:] : params )
            }
        } )

    }

    @ResponseBody
    @PostMapping(value = '/stop/{id}', consumes = MediaType.APPLICATION_JSON_VALUE)
    void stop(@PathVariable(name = "id") String id) throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.BATCH_EXECUTE.toString())
        if(cronService == null)
            return
        cronService.stop(id)
    }

    @ResponseBody
    @PostMapping(value = '/cancel', consumes = MediaType.APPLICATION_JSON_VALUE)
    void cancelAll() throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.BATCH_EXECUTE.toString())
        if(cronService == null)
            return
        cronService.list().each { cronService.remove(it.id()) }
    }

    @ResponseBody
    @PostMapping(value = '/cancel/{id}', consumes = MediaType.APPLICATION_JSON_VALUE)
    void cancel(@PathVariable(name = "id") String id) throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.BATCH_EXECUTE.toString())
        if(cronService == null)
            return
        cronService.remove(id)
    }

    @ResponseBody
    @GetMapping(value = '/threads')
    String threads(HttpServletResponse res) throws Exception {
        res.setContentType('text/plain')
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.BATCH_EXECUTE.toString(),
                SecurityModel.BuiltInTokens.MONITOR.toString(),
                SecurityModel.BuiltInTokens.BATCH_MONITOR.toString()
        )

        StringWriter sw = new StringWriter()
        Map<Thread, StackTraceElement[]> el = Thread.getAllStackTraces()
        for(Map.Entry<Thread, StackTraceElement[]> e : el.entrySet()){
            sw.append(e.getKey().getName()+" "+e.getKey().getId()+"\n")
            for(StackTraceElement se : e.getValue()) sw.append("  "+se.getClassName()+"."+se.getMethodName()+" "+se.getFileName()+":"+se.getLineNumber()+"\n")
            sw.append("\n")
        }

        return sw.toString()
    }

    @Value('${dms.root}')
    String rootPath

    AtomicReference recording = new AtomicReference()

    void delete(File f){
        if(f.isDirectory()){
            for(File x : f.listFiles()){
                delete(x)
            }
        }
        f.delete()
    }

    @ResponseBody
    @GetMapping(value = '/track/start')
    String trackStart() throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.BATCH_MONITOR.toString())

        Database.trackQuery(true)
        return "tracking on"
    }

    @ResponseBody
    @GetMapping(value = '/track/stop')
    String trackStop() throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.BATCH_MONITOR.toString())

        Database.trackQuery(false)
        return "tracking off"
    }

    @ResponseBody
    @GetMapping(value = '/diagnostics/start')
    String diagnosticsStart() throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.BATCH_MONITOR.toString())

        def r = recording.get()
        if(r != null){
            return "running "+r
        }

        File dst = new File(rootPath, 'diagnostics')
        dst = new File(dst, UUID.randomUUID().toString())
        delete(dst)
        dst.mkdirs()

        FlightRecorderMXBean instance = ManagementFactory.getPlatformMXBean(FlightRecorderMXBean.class)
        long recordingId = instance.newRecording()
        recording.set(recordingId)

        dst = new File(dst, ''+recordingId)
        dst.mkdirs()

        instance.setRecordingOptions(recordingId, new HashMap<String, String>(){{
            put('name', 'remote diagnostics')
            put('maxAge', '6 h')
            put('maxSize', '536870912')
            put('dumpOnExit', 'true')
            put('destination', new File(dst, 'recording.jfr').getAbsolutePath() )
            put('disk', 'true')
            put('duration', '6 h')
        }})

        def options = new HashMap<String, String>()
        for(def t in instance.getEventTypes()){
            for(def s in t.getSettingDescriptors()) {
                if(s.getTypeName() == 'jdk.settings.Enabled' && s.getContentType() == 'jdk.jfr.BooleanFlag'){
                    options.put('' + t.getName() + '#' + s.getName(), 'true')
                }else {
                    options.put('' + t.getName() + '#' + s.getName(), s.getDefaultValue())
                }
            }
        }

        instance.setRecordingSettings(recordingId, options)

        instance.startRecording(recordingId)

        logger.info("started "+recordingId+" "+dst)

        return "started "+recordingId
    }

    @ResponseBody
    @GetMapping(value = '/diagnostics/stop')
    String diagnosticsStop() throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.BATCH_MONITOR.toString())

        def r = recording.get()
        if(r == null){
            return 'not running'
        }
        recording.set(null)

        FlightRecorderMXBean instance = ManagementFactory.getPlatformMXBean(FlightRecorderMXBean.class)

        instance.stopRecording((Long)r)

        logger.info("stop "+r)
        return "stop "+r
    }

    @ResponseBody
    @GetMapping(value = '/diagnostics/get')
    void diagnosticsGet(HttpServletResponse res) throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString(),
                SecurityModel.BuiltInTokens.BATCH_MONITOR.toString())

        File dst = new File(rootPath, 'diagnostics')

        if(!dst.exists()){
            res.getWriter().println("diagnostics not exists")
            return
        }

        res.setContentType('application/zip')
        res.setHeader('Content-Disposition', 'attachment; filename="diagnostics.zip"')

        new ZipOutputStream(res.getOutputStream()).withCloseable { zip ->
            zipFile(dst, 'diagnostics', zip)
        }

        delete(dst)

    }

    void zipFile(File fileToZip, String fileName, ZipOutputStream zipOut) throws IOException {
        if (fileToZip.isHidden()) {
            return
        }
        if (fileToZip.isDirectory()) {
            if (fileName.endsWith("/")) {
                zipOut.putNextEntry(new ZipEntry(fileName))
                zipOut.closeEntry()
            } else {
                zipOut.putNextEntry(new ZipEntry(fileName + "/"))
                zipOut.closeEntry()
            }
            File[] children = fileToZip.listFiles()
            for (File childFile : children) {
                zipFile(childFile, fileName + "/" + childFile.getName(), zipOut)
            }
            return
        }
        FileInputStream fis = new FileInputStream(fileToZip)
        ZipEntry zipEntry = new ZipEntry(fileName)
        zipOut.putNextEntry(zipEntry)
        byte[] bytes = new byte[1024]
        int length
        while ((length = fis.read(bytes)) >= 0) {
            zipOut.write(bytes, 0, length)
        }
        fis.close()
    }

}
