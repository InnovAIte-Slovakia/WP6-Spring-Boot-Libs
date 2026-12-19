package com.gratex.bl.meta.compiler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.tools.*;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class MetaJavaCompiler {
    private static final Logger log = LoggerFactory.getLogger(MetaJavaCompiler.class);

    public Map<String, byte[]> compile(List<JavaSourceFromString> compilationUnits) throws Exception{
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        MetaJavaFileManager manager = new MetaJavaFileManager(compiler.getStandardFileManager(null, null, null));

        final StringWriter writer = new StringWriter();

        List<String> options = Arrays.asList("-g", "-nowarn");
        boolean ok = compiler.getTask(null, manager, new DiagnosticListener<JavaFileObject>() {
            @Override
            public void report(Diagnostic<? extends JavaFileObject> diagnostic) {
                String x = diagnostic.getCode()+" "+diagnostic.getKind()+" "+diagnostic.getMessage(null)+" "+diagnostic.getStartPosition()+" "+diagnostic.getEndPosition()+" "+diagnostic.getLineNumber()+" "+diagnostic.getColumnNumber();
                if (diagnostic.getKind() == Diagnostic.Kind.ERROR) {
                    writer.append("\n");
                    writer.append(x);
                    writer.append("\n");
                }
            }
        }, options, null, compilationUnits).call();

        manager.close();

        if(!ok){
            log.error(writer.toString());
            throw new RuntimeException(writer.toString());
        }

        return manager.getAllBuffers();
    }

}
