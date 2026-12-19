package com.gratex.bl.httpreport.definition

import com.gratex.bl.repository.SqlReadRepository
import com.gratex.bl.xlsx.StreamXlsx
import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy

import java.sql.Connection
import java.sql.PreparedStatement
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

@CompileStatic
abstract class SqlXlsxHttpReport extends XlsxHttpReport{
    final static Logger logger = LoggerFactory.getLogger(SqlXlsxHttpReport.class)

    static final ConcurrentHashMap<String, Context> oppened = new ConcurrentHashMap<String, Context>()

    abstract SqlReadRepository reportRepository();

    public Connection reportRepositoryConnection(){
        return reportRepository().collection().newConnection()
    }

    static class Context extends AbstractReportContext implements AutoCloseable{
        final String code
        final SqlXlsxHttpReport httpReport

        Context(SqlXlsxHttpReport httpReport, String code, Map parameterValues) {
            super(parameterValues)
            this.httpReport = httpReport
            this.code = code
        }

        Connection con = null

        String spid = null

        void kill(){
            if(spid != null && spid) {
                httpReport.reportRepositoryConnection().withCloseable { c ->
                    c.prepareStatement("KILL "+spid).withCloseable { ps ->
                        ps.executeUpdate()
                    }
                }
            }
        }

        Connection connection(){
            if(con == null) {
                con = httpReport.reportRepositoryConnection()
                con.setAutoCommit(false)

                con.prepareStatement("SELECT @@SPID").withCloseable { ps ->
                    ps.executeQuery().withCloseable { rs ->
                        if(rs.next()){
                            spid = String.valueOf( rs.getObject(1) )
                        }
                    }
                }

                if(spid != null && spid){
                    oppened.put(spid, this)
                }

            }
            con
        }

        final AtomicLong count = new AtomicLong()

        @Override
        void inc(){
            count.incrementAndGet()
        }

        Map dto() {
            def cn = httpReport.getClass().getSimpleName()
            return [
                    'id' : cn.substring(0, 1).toLowerCase() + cn.substring(1),
                    'name' : httpReport.name(),
                    'code' : code,
                    'progress' : count.get()
            ]
        }

        @Override
        void close() throws Exception {

            if(spid != null && spid){
                oppened.remove(spid)
            }

            if(con != null){
                try {
                    con.close()
                }catch(Exception exc){
                    logger.warn(exc.getMessage(), exc)
                }
            }
        }
    }


    List<String> categories() {
        return null
    }

    abstract void process(Map parameterValues, OutputStream outputStream, Context context);

    private final static Map<String, Context> running = new HashMap<String, Context>()

    static List<Context> running(){
        synchronized (running) {
            return new ArrayList<Context>(running.values())
        }
    }

    static long progress(String code){
        synchronized (running) {
            Context c = running.get(code)
            return c == null ? -1 : c.count.get()
        }
    }

    @Override
    Context createReportContext(String reportCode, Map parameterValues, OutputStream outputStream) {
        Context c = new Context(this, reportCode, parameterValues)
        return c
    }

    @Override
    final void process(ReportContext context, OutputStream outputStream) {
        Context c = (Context)context
        synchronized (running) {
            if(c.getCode() != null) {
                running.put(c.getCode(), c)
            }
        }
        try {
            process(c.parameterValues(), outputStream, c)
        }finally{
            c.close()
            synchronized (running) {
                if(c.getCode() != null) {
                    running.remove(c.getCode())
                }
            }
        }
    }

    @Override
    InputStream getTemplate(Map parameterValues) {
        throw new UnsupportedOperationException()
    }

    @Override
    def generateXlsx(Map parameterValues, StreamXlsx xlsx) {
        throw new UnsupportedOperationException()
    }

    boolean exists(String nm, Connection conn){
        SqlReportUtils.exists(nm, conn)
    }

    void setParameters(PreparedStatement ps, List params){
        SqlReportUtils.setParameters(ps, params)
    }

    @Lazy @Autowired(required = false)
    ReportQueryLogger reportQueryLogger

    String precomputedReportQuery(String query){
        if(reportQueryLogger != null){
            reportQueryLogger.precomputedReportQuery(this.getClass(), query)
        }
        SqlReportUtils.precomputedReportQuery(query)
    }

}
