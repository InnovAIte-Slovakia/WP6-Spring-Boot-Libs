package com.gratex.bl.mail.send

import groovy.transform.CompileStatic

import javax.activation.DataSource
import java.util.function.Supplier

@CompileStatic
class SendAttachment implements DataSource {

    String name

    SendAttachment name(String nm){
        this.name = nm
        this
    }

    String contentType

    SendAttachment contentType(String ct){
        this.contentType = ct
        this
    }

    Supplier<InputStream> inputStream

    SendAttachment inputStream(Supplier<InputStream> is){
        this.inputStream = is
        this
    }

    @Override
    InputStream getInputStream() throws IOException {
        return inputStream.get()
    }

    @Override
    OutputStream getOutputStream() throws IOException {
        throw new UnsupportedOperationException()
    }

}
