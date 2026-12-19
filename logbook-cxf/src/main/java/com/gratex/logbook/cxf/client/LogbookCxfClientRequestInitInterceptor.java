package com.gratex.logbook.cxf.client;

import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.message.Message;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;
import org.zalando.logbook.Logbook;

import java.io.IOException;

public class LogbookCxfClientRequestInitInterceptor extends AbstractPhaseInterceptor<Message> {

    private final Logbook logbook;

    public LogbookCxfClientRequestInitInterceptor(final Logbook logbook) {
        super(Phase.PREPARE_SEND);
        //addBefore(StaxOutInterceptor.class.getName());
        this.logbook = logbook;
    }

    public void handleMessage(Message message) throws Fault {
        final LocalRequest request = new LocalRequest(message);
        try {
            Logbook.RequestWritingStage writingStage = logbook.process(request);
            message.getExchange().put(Attributes.REQUEST_WRITING_STAGE, writingStage);
        } catch (IOException e) {
            throw new Fault(e);
        }
    }
}
