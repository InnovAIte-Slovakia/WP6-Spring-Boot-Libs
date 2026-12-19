package com.gratex.bl.util

import com.google.common.io.CharStreams
import com.gratex.bl.buildinfo.BuildInfo
import com.gratex.bl.interfaces.persistence.CoreClientFactory
import groovy.sql.Sql
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.io.Resource
import org.springframework.core.io.support.PathMatchingResourcePatternResolver
import org.springframework.core.io.support.ResourcePatternResolver
import org.springframework.stereotype.Component

import java.nio.charset.StandardCharsets

@CompileStatic
@Component
class SqlResourceEvaluator implements ResourceEvaluator {
    //protected static Logger log = LoggerFactory.getLogger(GroovyEval)
    final String extension = 'sql'

    @Autowired
    CoreClientFactory coreClientFactory

    @Autowired
    BuildInfo buildInfo

    @Override
    Object evalResource(String path , Map mapBinding) {
        try {
            coreClientFactory.getDatabase().groovySql (false, null ) { Sql sql ->
                this.class.getResourceAsStream(path).withCloseable { InputStream inputStream ->
                    String str
                    new InputStreamReader(inputStream, StandardCharsets.UTF_8.name()).withCloseable {
                        str = CharStreams.toString(it)
                    }

                    SqlCommandBatch cmds = new SqlCommandList(sql).parse(str).stopOnFirstError(false)
                    cmds.execute()
                }
            }
        } catch ( Exception ex) {
            throw new RuntimeException( "Error while evaluating script $path ", ex)
        }
    }


    Resource[] getResourcesInFolder(String path ) {
        ClassLoader cl = this.getClass().getClassLoader()
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver(cl)
        return resolver.getResources("classpath*:" + path)
    }

}

