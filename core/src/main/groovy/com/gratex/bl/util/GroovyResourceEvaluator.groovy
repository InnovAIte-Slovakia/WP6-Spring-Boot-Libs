package com.gratex.bl.util

import com.google.common.io.CharStreams
import com.gratex.bl.buildinfo.BuildInfo
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.InfrastructureExceptions
import groovy.transform.CompileStatic
import org.codehaus.groovy.control.CompilationFailedException
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap

@CompileStatic
@Component
class GroovyResourceEvaluator implements ResourceEvaluator, InitializingBean{
    @Autowired
    BuildInfo buildInfo

    //protected static Logger log = LoggerFactory.getLogger(GroovyEval)
    final String extension = 'groovy'
    protected GroovyShell groovyShell
    def lock = new Object()

    protected Map<String, Script> scripts =  new ConcurrentHashMap<String, Script>()

    protected Script loadGroovyResource ( final String path ) {
        Script script = scripts.get(path)
        if ( script == null ) {
            synchronized (lock) {
                this.class.getResourceAsStream(path).withCloseable { InputStream inputStream ->
                    String str
                    new InputStreamReader(inputStream, StandardCharsets.UTF_8.name()).withCloseable {
                        str = CharStreams.toString(it)
                    }
                    try {
                        script = groovyShell.parse(str)
                    } catch ( CompilationFailedException ex) {
                        throw new FrameworkException( InfrastructureExceptions.GROOVY_PARSER_ERROR, [
                                source:str,
                                path : path
                        ],ex, ex.getMessage())
                    }
                    scripts.put(path, script)
                }
            }
        }

        return script
    }

    @Override
    Object evalResource(String path , Map mapBinding) {
        try {
            Script script = (Script)loadGroovyResource(path).class.getDeclaredConstructor().newInstance()
            Binding binding = new Binding()
            mapBinding.each { def k, v ->
                binding.setVariable(k.toString(),v)
            }
            script.setBinding(binding)
            def ret = script.run()
            return ret
        } catch ( Exception ex) {
            throw new RuntimeException( "Error while evaluating script $path ", ex)
        }
    }

    @Override
    void afterPropertiesSet() throws Exception {
        groovyShell = new GroovyShell(getClass().getClassLoader())
    }

}

