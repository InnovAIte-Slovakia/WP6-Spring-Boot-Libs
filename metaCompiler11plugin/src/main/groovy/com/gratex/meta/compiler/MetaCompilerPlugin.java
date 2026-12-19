package com.gratex.meta.compiler;

import org.gradle.api.Action;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.Task;
import org.gradle.api.plugins.JavaPluginConvention;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.bundling.Jar;
import org.gradle.language.jvm.tasks.ProcessResources;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MetaCompilerPlugin implements Plugin<Project> {

    @Override
    public void apply(Project project) {
        final MetaCompilerExtension extension = project.getExtensions()
                .create("metaCompiler", MetaCompilerExtension.class);

        project.getTasks().register("metaPrecompile", new Action<Task>() {
            @Override
            public void execute(Task task) {
                task.doLast(new Action<Task>() {
                    @Override
                    public void execute(Task task) {
                        List<File> jars = new ArrayList<>();
                        for(File f : project.getConfigurations().getByName("compileClasspath")){
                            jars.add(f);
                        }

                        File metaSource = null;
                        String ms = extension.getMetaSource();

                        boolean compile = extension.isCompile();

                        //System.out.println("metaSource: "+ms+" "+project.getRootDir());

                        if(ms != null && !ms.trim().isEmpty()){
                            metaSource = new File(project.getRootDir(), ms);
                            metaSource.mkdirs();
                        }

                        new ProcessClasses(metaSource, compile, jars).process(new File(project.getBuildDir(), "classes"));
                    }
                });
            }
        });


        for(String s : new String[]{ "compileGroovy", "compileJava" } ){
            if(project.getTasks().findByName(s) != null){
                project.getTasks().getByName("metaPrecompile").dependsOn( s );
            }
        }

        Jar jar = (Jar)project.getTasks().getByName("jar");
        jar.dependsOn("metaPrecompile");

        File f = new File(project.getBuildDir(), "classes");
        f = new File(f, "meta");
        f = new File(f, "main");

        jar.from(f);
    }


}
