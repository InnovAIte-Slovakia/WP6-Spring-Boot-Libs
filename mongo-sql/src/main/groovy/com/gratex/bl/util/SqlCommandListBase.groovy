package com.gratex.bl.util

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.observability.ObservabilityUtils
import com.gratex.bl.sql.SpecificSqlQueryUtils
import com.mongodb.client.MongoDatabase
import groovy.sql.Sql
import groovy.transform.CompileStatic
import org.apache.logging.log4j.util.Strings
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.util.concurrent.TimeUnit

@CompileStatic
abstract class SqlCommandListBase implements SqlCommandBatch {
    static Logger log = LoggerFactory.getLogger(SqlCommandBatch)

    Sql sql
    String name = Strings.EMPTY
    String collection = Strings.EMPTY
    boolean stopOnFirstError
    boolean retryOnDeadlock = true
    Exception lastException

    List<String> commands = []

    SqlCommandListBase(Sql sql){
        this.sql = sql
    }

    SqlCommandBatch name(String name) {
        this.name = name
        return this
    }

    SqlCommandBatch collection(String collection) {
        this.collection = collection
        return this
    }

    SqlCommandBatch stopOnFirstError(boolean enable) {
        this.stopOnFirstError = enable
        return this
    }

    SqlCommandBatch retryOnDeadlock(boolean enable) {
        this.retryOnDeadlock = enable
        return this
    }

    private int _execute(String cmd){
        long sysTime = System.currentTimeMillis()

        try{
            sql.execute(cmd)
            return sql.updateCount
        }catch(Exception e){
            throw e
        } finally{
                ObservabilityUtils.timer(ApplicationEnvironmentStatic.applicationGroup + 'sql_command_duration', [
                    'operation': 'command',
                    'collection' : collection?:'not-specified',
                    'query-name': name?:'unnamed-command'
            ], System.currentTimeMillis()-sysTime, TimeUnit.MILLISECONDS)
        }
    }

    @Override
    int execute(){
        lastException = null
        long startTime=0
        int lastUpdateCount = 0
        MongoDatabase db = ApplicationEnvironment.clientFactory.database
        String commandName = name?:'unnamed-command'
        for ( cmd in commands) {
            for (int i = 1; i <= QueryUtils.MAX_RETRY_COUNT; i++) {
                try {
                    startTime = System.currentTimeMillis()
                  
                    lastUpdateCount = _execute(cmd)
                    break
                } catch (Exception ex) {

                    if (retryOnDeadlock && isDbRetryException(ex)) {
                        if (db.session() == null) {
                            log.warn("Retry sql command name: $commandName, inner ex: ${ex.getMessage()}", ex)
                            sleep(i * 500)
                        } else
                            throw ex
                    } else {
                        lastException = ex

                        if (stopOnFirstError) {
                            if (isDbRetryException(ex))
                                log.warn("Deadlock while executing sql command name: $commandName , command: $cmd", ex)
                            else
                                log.error("Error while executing sql command name: $commandName , command: $cmd", ex)
                            commands.clear()
                            throw ex
                        }

                        log.warn("Error while executing sql command name: $commandName , command: $cmd", ex)
                        break
                    }

                } finally {
                    Long elapsed = System.currentTimeMillis() - startTime
                    if (elapsed > 500) {
                        log.warn("SLOW Command name: $commandName time: $elapsed , optimize indexes for query: ${getCmdForLog(cmd)}")
                    } else {
                        if (log.isInfoEnabled())
                            log.info("Command name: $commandName time: $elapsed , for query: ${getCmdForLog(cmd)}")
                    }
                }
            }
        }

        commands.clear()
        return lastUpdateCount
    }

    abstract boolean  isDbRetryException (Exception ex);

    String getCmdForLog(String cmd){
        QueryUtils.log(cmd)
    }

    SqlCommandBatch add(String cmd) {
        commands.add(cmd)
        return this
    }

    String getScript() {
        return commands.join("\n${SpecificSqlQueryUtils.commandSeparator()}\n".toString())
    }

    SqlCommandBatch parse(String cmds) {
        // Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
        // lexical-aware split: separator inside comments, strings or identifiers is ignored,
        // word separator (GO) must be alone on its line, see SqlScriptSplitter
        commands.addAll(SqlScriptSplitter.split(cmds, SpecificSqlQueryUtils.commandSeparator()))
        return this
    }
}
