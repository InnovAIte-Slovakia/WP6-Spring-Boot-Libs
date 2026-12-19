package com.gratex.meta.compiler;

import javassist.ClassPool;
import javassist.CtClass;

import javax.tools.*;
import java.io.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class ProcessClasses {

    File metaSources;

    boolean compile;

    ClassPool pool = ClassPool.getDefault();

    List<File> jars;

    List<File> roots = new ArrayList<>();

    List<CtClass> classes = new ArrayList<>();

    public ProcessClasses(File metaSources, boolean compile, List<File> jars) {
        this.metaSources = metaSources;
        this.compile = compile;
        this.jars = jars;
    }

    public void process(File file){
        this.root = file;

        try {
            process(file, -2);
            compile();
        }catch (Exception exc){
            throw new RuntimeException(exc.getMessage(), exc);
        }
    }

    File root;

    public void process(File file, int d) throws Exception{
        if(file.isDirectory()){
            if(d == 0) roots.add(file);

            File[] lf = file.listFiles();
            if(lf != null) for(File x : lf) process(x, d + 1);
        }else if(file.isFile()) {
            if(file.getName().endsWith(".class")){
                try(FileInputStream f = new FileInputStream(file)) {
                    CtClass c = pool.makeClass(f);
                    if(c.hasAnnotation("com.gratex.bl.meta.compiler.MetaPrecompile")){
                        classes.add(c);
                    }
                }
            }
        }
    }

    File file(String cls){
        //System.out.println("ProcessClasses: "+cls);

        String[] x = cls.split("\\.");
        File r = metaSources;
        for(int i = 0; i < x.length -1; i++){
            r = new File(r, x[i]);
            r.mkdirs();
        }
        return new File(r, x[x.length -1]+".java");
    }

    void compile() throws Exception{
        List<URL> urls = new ArrayList<>();
        for(File f : jars) urls.add(f.toURI().toURL());
        for(File f : roots) urls.add(f.toURI().toURL());
        URLClassLoader cl = new URLClassLoader(urls.toArray(new URL[0]));

        //List<ClassTemplate> classTemplates = new ArrayList<>();
        List<JavaSourceFromString> compilationUnits = new ArrayList<>();

        for(CtClass cc : classes){
            Class c = cl.loadClass(cc.getName());
            ClassTemplate ct = new ClassTemplate(c);
            if(metaSources != null){
                File jf = file(ct.clsNm);
                try(PrintStream ps = new PrintStream( jf )){
                    ps.println(ct.tmpl);
                }
            }

            //classTemplates.add(ct);
            compilationUnits.add(ct.source());
        }

        if(compile && !compilationUnits.isEmpty()) {

            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            MetaJavaFileManager manager = new MetaJavaFileManager(compiler.getStandardFileManager(null, null, null));

            final StringWriter writer = new StringWriter();

            List<String> options = Arrays.asList("-g", "-nowarn");
            options = new ArrayList<>(options);
            options.add("-classpath");

            StringBuilder sb = new StringBuilder();

            for (File f : roots) {
                if (sb.length() > 0) sb.append(":");
                sb.append(f.getAbsolutePath());
            }

            for (File f : jars) {
                if (sb.length() > 0) sb.append(":");
                sb.append(f.getAbsolutePath());
            }

            options.add(sb.toString());

            boolean ok = compiler.getTask(null, manager, new DiagnosticListener<JavaFileObject>() {
                @Override
                public void report(Diagnostic<? extends JavaFileObject> diagnostic) {
                    String x = diagnostic.getCode() + " " + diagnostic.getKind() + " " + diagnostic.getMessage(null) + " " + diagnostic.getStartPosition() + " " + diagnostic.getEndPosition() + " " + diagnostic.getLineNumber() + " " + diagnostic.getColumnNumber();
                    if (diagnostic.getKind() == Diagnostic.Kind.ERROR) {
                        writer.append("\n");
                        writer.append(x);
                        writer.append("\n");
                    }
                }
            }, options, null, compilationUnits).call();

            manager.close();

            if (!ok) {
                throw new RuntimeException(writer.toString());
            }

            Map<String, byte[]> result = manager.getAllBuffers();

            File cls = new File(root, "meta");
            cls.mkdir();

            File metaCls = new File(cls, "main");
            delete(metaCls);

            metaCls.mkdir();

            for (Map.Entry<String, byte[]> e : result.entrySet()) {
                write(metaCls, Arrays.asList(e.getKey().split("\\.")), e.getValue());
            }
        }

    }

    void write(File dir, List<String> path, byte[] data) throws Exception{
        if(path.size() == 1){
            File f = new File(dir, path.get(0)+".class");
            try(FileOutputStream o = new FileOutputStream(f)){
                o.write(data);
            }
        }else{
            File f = new File(dir, path.get(0));
            f.mkdir();
            write(f, path.subList(1, path.size()), data);
        }
    }

    void delete(File f){
        if(f.isDirectory()) for(File x : f.listFiles()) x.delete();
        f.delete();
    }

}
