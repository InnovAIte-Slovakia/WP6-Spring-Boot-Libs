package com.gratex.logbook.cxf.client;

import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.message.Message;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;
import org.zalando.logbook.Logbook;

import java.io.IOException;

public class LogbookCxfClientRequestInterceptor extends AbstractPhaseInterceptor<Message> {

    public LogbookCxfClientRequestInterceptor() {
        super(Phase.PRE_STREAM_ENDING);
    }

    public void handleMessage(Message message) throws Fault {
        final Logbook.ResponseProcessingStage stage;
        final Logbook.RequestWritingStage writingStage = (Logbook.RequestWritingStage) message.getExchange().get(Attributes.REQUEST_WRITING_STAGE);
        try {
            stage = writingStage.write();
        } catch (IOException e) {
            throw new Fault(e);
        }
        message.getExchange().put(Attributes.RESPONSE_PROCESSING_STAGE, stage);
    }
}
