package com.gratex.bl.meta.compiler;

import java.io.ByteArrayOutputStream;
import java.util.concurrent.CompletableFuture;

public class CloseableByteArrayOutputStream extends ByteArrayOutputStream {
    private final CompletableFuture<?> closeFuture = new CompletableFuture<>();

    @Override
    public void close() {
        closeFuture.complete(null);
    }

    public CompletableFuture<?> closeFuture() {
        return closeFuture;
    }
}
