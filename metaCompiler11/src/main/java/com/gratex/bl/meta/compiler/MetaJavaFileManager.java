package com.gratex.bl.meta.compiler;
//
//import sun.misc.Unsafe;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.type.ClassMetadata;
import org.springframework.core.type.classreading.CachingMetadataReaderFactory;

import javax.tools.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class MetaJavaFileManager implements JavaFileManager {
    private static final Logger logger = LoggerFactory.getLogger(MetaJavaFileManager.class);

  //  private final static Unsafe unsafe;
//    private static final long OVERRIDE_OFFSET;

    static {
//        try {
//            Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
//            theUnsafe.setAccessible(true);
//            unsafe = (Unsafe) theUnsafe.get(null);
//            Field f = AccessibleObject.class.getDeclaredField("override");
//            OVERRIDE_OFFSET = unsafe.objectFieldOffset(f);
//        } catch (Exception ex) {
//            throw new AssertionError(ex);
//        }
    }

    private final StandardJavaFileManager fileManager;

    // synchronizing due to ConcurrentModificationException
    private final Map<String, CloseableByteArrayOutputStream> buffers = Collections.synchronizedMap(new LinkedHashMap<>());

    MetaJavaFileManager(StandardJavaFileManager fileManager) {
        this.fileManager = fileManager;
    }

    public Iterable<Set<Location>> listLocationsForModules(final Location location) throws IOException {
        return fileManager.listLocationsForModules(location);
    }

    public String inferModuleName(final Location location) throws IOException {
        return fileManager.inferModuleName(location);
    }

    public ClassLoader getClassLoader(Location location) {
        return fileManager.getClassLoader(location);
    }

    public Iterable<JavaFileObject> list(Location location, String packageName, Set<JavaFileObject.Kind> kinds, boolean recurse) throws IOException {
        Iterable<JavaFileObject> i = fileManager.list(location, packageName, kinds, recurse);

        boolean exclude = packageName.startsWith("java.") || packageName.startsWith("javax.");
        if(!exclude) {
            ArrayList<JavaFileObject> l = new ArrayList<>();
            for(JavaFileObject o : i) l.add(o);

            CachingMetadataReaderFactory cachingMetadataReaderFactory = new CachingMetadataReaderFactory();
            PathMatchingResourcePatternResolver p = new PathMatchingResourcePatternResolver();
            String r = "classpath*:/" + packageName.replace(".", "/") +  "/**/*.class";
            Resource[] rs = p.getResources(r);

            for(Resource res : rs){
                try {
                    ClassMetadata cmd = cachingMetadataReaderFactory.getMetadataReader(res).getClassMetadata();
                    l.add(new MetaJavaFileObject(res, cmd));
                }catch (Exception exc){
                    logger.debug(exc.getMessage(), exc);
                }
            }
            return l;
        }
        return i;
    }

    public String inferBinaryName(Location location, JavaFileObject file) {
        if(file instanceof MetaJavaFileObject){
            return ((MetaJavaFileObject) file).inferBinaryName();
        }
        return fileManager.inferBinaryName(location, file);
    }

    public boolean isSameFile(FileObject a, FileObject b) {
        return fileManager.isSameFile(a, b);
    }

    public boolean handleOption(String current, Iterator<String> remaining) {
        return fileManager.handleOption(current, remaining);
    }

    public boolean hasLocation(Location location) {
        return fileManager.hasLocation(location);
    }

    public JavaFileObject getJavaFileForInput(Location location, String className, JavaFileObject.Kind kind) throws IOException {

        if (location == StandardLocation.CLASS_OUTPUT) {
            boolean success = false;
            final byte[] bytes;
            synchronized (buffers) {
                success = buffers.containsKey(className) && kind == JavaFileObject.Kind.CLASS;
                bytes = buffers.get(className).toByteArray();
            }
            if (success) {

                return new SimpleJavaFileObject(URI.create(className), kind) {
                    public InputStream openInputStream() {
                        return new ByteArrayInputStream(bytes);
                    }
                };
            }
        }
        return fileManager.getJavaFileForInput(location, className, kind);
    }

    public JavaFileObject getJavaFileForOutput(Location location, final String className, JavaFileObject.Kind kind, FileObject sibling) {
        return new SimpleJavaFileObject(URI.create(className), kind) {
            public OutputStream openOutputStream() {
                // CloseableByteArrayOutputStream.closed is used to filter partial results from getAllBuffers()
                CloseableByteArrayOutputStream baos = new CloseableByteArrayOutputStream();

                // Reads from getAllBuffers() should be repeatable:
                // let's ignore compile result in case compilation of this class was triggered before
                buffers.putIfAbsent(className, baos);

                return baos;
            }
        };
    }

    public FileObject getFileForInput(Location location, String packageName, String relativeName) throws IOException {
        return fileManager.getFileForInput(location, packageName, relativeName);
    }

    public FileObject getFileForOutput(Location location, String packageName, String relativeName, FileObject sibling) throws IOException {
        return fileManager.getFileForOutput(location, packageName, relativeName, sibling);
    }

    public void flush() {
        // Do nothing
    }

    public void close() throws IOException {
        fileManager.close();
    }

    public int isSupportedOption(String option) {
        return fileManager.isSupportedOption(option);
    }

    public void clearBuffers() {
        buffers.clear();
    }

    public Map<String, byte[]> getAllBuffers() {
        Map<String, byte[]> ret = new LinkedHashMap<>(buffers.size() * 2);
        Map<String, CloseableByteArrayOutputStream> compiledClasses = new LinkedHashMap<>(ret.size());

        synchronized (buffers) {
            compiledClasses.putAll(buffers);
        }

        for (Map.Entry<String, CloseableByteArrayOutputStream> e : compiledClasses.entrySet()) {
            try {
                // Await for compilation in case class is still being compiled in previous compiler run.
                e.getValue().closeFuture().get(30, TimeUnit.SECONDS);
            } catch (InterruptedException t) {
                Thread.currentThread().interrupt();
                break;
            } catch (ExecutionException | TimeoutException t) {
                continue;
            }

            final byte[] value = e.getValue().toByteArray();

            ret.put(e.getKey(), value);
        }

        return ret;
    }

//    @SuppressWarnings("unchecked")
//    private <T> T invokeNamedMethodIfAvailable(final Location location, final String name) {
//        final Method[] methods = fileManager.getClass().getDeclaredMethods();
//        for (Method method : methods) {
//            if (method.getName().equals(name) && method.getParameterTypes().length == 1 &&
//                    method.getParameterTypes()[0] == Location.class) {
//                try {
//                    unsafe.putBoolean(method, OVERRIDE_OFFSET, true);
//                    return (T) method.invoke(fileManager, location);
//                } catch (IllegalAccessException | InvocationTargetException e) {
//                    throw new UnsupportedOperationException("Unable to invoke method " + name);
//                }
//            }
//        }
//        throw new UnsupportedOperationException("Unable to find method " + name);
//    }
}
