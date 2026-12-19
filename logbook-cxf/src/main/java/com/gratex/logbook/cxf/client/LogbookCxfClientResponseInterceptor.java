package com.gratex.logbook.cxf.client;

import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.message.Message;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;
import org.zalando.logbook.Logbook;

import java.io.IOException;

public class LogbookCxfClientResponseInterceptor extends AbstractPhaseInterceptor<Message> {

    private final Logbook logbook;

    public LogbookCxfClientResponseInterceptor(final Logbook logbook) {
        super(Phase.RECEIVE);
        this.logbook = logbook;
    }

    public void handleMessage(Message message) throws Fault {
        final Logbook.ResponseProcessingStage stage = (Logbook.ResponseProcessingStage) message.getExchange().get(Attributes.RESPONSE_PROCESSING_STAGE);
        try {
            stage.process(new RemoteResponse(message)).write();
        } catch (IOException e) {
            throw new Fault(e);
        }
    }
}
