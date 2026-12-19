package com.gratex.bl.generator

import groovy.text.SimpleTemplateEngine
import groovy.text.Template
import groovy.text.markup.TemplateConfiguration
import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@CompileStatic
class GeneratorUtils {

    private static final Logger logger = LoggerFactory.getLogger(GeneratorUtils.class)

    static Template getTemplate (String path, ClassLoader classLoader) {
        Template template

        InputStream templateStream = null
        try{
            //ClassLoader classLoader = getClass().getClassLoader()
            URL url = classLoader.getResource(path)

            templateStream  = url.openConnection().getInputStream()

            Reader reader = new InputStreamReader(templateStream)

            TemplateConfiguration config = new TemplateConfiguration()
            config.setAutoNewLine(false)
            def engine = new SimpleTemplateEngine()
            template = engine.createTemplate(reader)
            reader.close()

        }catch (Exception e){
            logger.error(e.getMessage(), e)
        } finally{
            if (templateStream  != null) {
                try {
                    templateStream.close()
                } catch (Exception e) {
                    e.printStackTrace()
                }
            }
        }

        return template
    }

    static makeDirs(String path) {
        def folder = new File(path)
        if( !folder.exists() ) {
            folder.mkdirs()
        }
    }

    static Writable createOutput(Template t, Map binding) {
        Writable writable

        writable = t.make(binding)

        return writable
    }

    static writeToFile(String name, String content) {

        def file = new File(name)
        file.withWriter('UTF-8') {
            it.write(content)
        }

    }

    static zipFile(String fileName, String path) {
        try {
            FileOutputStream fos = new FileOutputStream(fileName)
            ZipOutputStream zos = new ZipOutputStream(fos)
            File srcFile = new File(path)
            addDirToArchive(zos, srcFile, path)
            zos.close()
        }
        catch (IOException ioe) {
            logger.error(ioe.getMessage(), ioe)
        }
    }

    static addDirToArchive(ZipOutputStream zos, File srcFile, String path) {
        File[] files = srcFile.listFiles()
        for (int i = 0; i < files.length; i++) {

            if (files[i].isDirectory()) {
                addDirToArchive(zos, files[i], path)
            }

            try {
                byte[] buffer = new byte[1024]
                if(files[i].isFile() && !files[i].getName().contains(".zip")) {
                    zos.putNextEntry(new ZipEntry(files[i].getPath().replace(path, path.split("/").last())))
                    FileInputStream fis = new FileInputStream(files[i])
                    int length
                    while ((length = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, length)
                    }

                    fis.close()
                }
                zos.closeEntry()
            } catch (IOException ioe) {
                logger.error(ioe.getMessage(), ioe)
            }
        }
    }

    static cleanDirectory(File dir) {
        for (File file : dir.listFiles()) {

            if (file.isDirectory()) {
                cleanDirectory(file)
            } else {
                if (!file.getName().contains("zip")) {
                    file.delete()
                }
            }
        }
    }

}
