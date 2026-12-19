package com.gratex.meta.compiler;

public class MetaCompilerExtension {

    private String metaSource = "";

    private boolean compile = true;

    public String getMetaSource() {
        return metaSource;
    }

    public void setMetaSource(String metaSource) {
        this.metaSource = metaSource;
    }

    public boolean isCompile() {
        return compile;
    }

    public void setCompile(boolean compile) {
        this.compile = compile;
    }
}
