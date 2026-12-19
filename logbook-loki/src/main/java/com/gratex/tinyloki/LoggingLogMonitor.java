package com.gratex.tinyloki;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pl.mjaron.tinyloki.ILogMonitor;
import pl.mjaron.tinyloki.JsonLogCollector;
import pl.mjaron.tinyloki.Utils;

import java.nio.charset.StandardCharsets;

@Slf4j
@RequiredArgsConstructor
public class LoggingLogMonitor implements ILogMonitor {
    private final boolean printMessages;
    private String contentType = null;
    private String contentEncoding = null;


    @Override
    public boolean isVerbose() {
        return false;
    }

    @Override
    public void logVerbose(String what) {
        log.trace(what);
    }

    @Override
    public void logInfo(String what) {
        log.info(what);
    }

    @Override
    public void logError(String what) {
        log.error(what);
    }

    @Override
    public void onConfigured(final String contentType, final String contentEncoding) {
        log.trace("TinyLoki configured.");
        this.contentType = contentType;
        this.contentEncoding = contentEncoding;
    }

    @Override
    public void onEncoded(final byte[] in, final byte[] out) {
        log.trace("<|> {} bytes encoded to {} bytes", in.length, out.length);
    }

    @Override
    public void send(final byte[] message) {
        if (contentEncoding == null && contentType != null && contentType.equals(JsonLogCollector.CONTENT_TYPE)) {
            if (printMessages) {
                log.trace("<<< {}", new String(message, StandardCharsets.UTF_8));
            } else {
                log.trace("<<< {} bytes sent.", message.length);
            }
        } else {
            log.trace("<<< {} bytes sent (encoding undefined).", message.length);
        }
    }

    @Override
    public void sendOk(final int status) {
        log.trace(">>> {}", status);
    }

    @Override
    public void sendErr(int status, String message) {
        log.error("Unexpected server response status: {}: {}", status, message);
    }

    @Override
    public void onException(Exception exception) {
        log.error("Exception occurred: {}\n{}", exception.toString(), Utils.stackTraceString(exception));
    }

    @Override
    public void onSync(final boolean isSuccess) {
        if (isSuccess) {
            log.trace("Sync operation success.");
        } else {
            log.error("Sync operation failed.");
        }
    }

    @Override
    public void onStart() {
        log.trace("Started.");
    }

    @Override
    public void onStop(final boolean isSuccess) {
        if (isSuccess) {
            log.trace("Stop operation success.");
        } else {
            log.error("Stop operation failed.");
        }
    }
}
