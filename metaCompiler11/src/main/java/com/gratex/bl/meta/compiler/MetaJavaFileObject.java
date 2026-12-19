package com.gratex.bl.meta.compiler;

import org.springframework.core.io.Resource;
import org.springframework.core.type.ClassMetadata;

import javax.tools.SimpleJavaFileObject;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;

public class MetaJavaFileObject extends SimpleJavaFileObject {

    final Resource res;
    final ClassMetadata cmd;

    public MetaJavaFileObject(Resource res, ClassMetadata cmd) throws IOException {
        super(URI.create("meta://"+cmd.getClassName().replace(".", "/")), Kind.CLASS);
        this.res = res;
        this.cmd = cmd;
    }

    public String inferBinaryName(){
        return cmd.getClassName();
    }

    public InputStream openInputStream() throws IOException {
        return res.getInputStream();
    }

}
