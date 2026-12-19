package com.gratex.bl.mail.inbox;

import com.gratex.bl.interfaces.service.CoreDynamicContext;

public class InboxMessageContext extends CoreDynamicContext {
    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }
    public InboxMessage getMessage() { return message; }
    public void setMessage(InboxMessage message) { this.message = message; }
    public String getConnectionName() { return connectionName; }
    public void setConnectionName(String connectionName) { this.connectionName = connectionName; }
    public String getInputFolder() { return inputFolder; }
    public void setInputFolder(String inputFolder) { this.inputFolder = inputFolder; }
    public String getDoneFolder() { return doneFolder; }
    public void setDoneFolder(String doneFolder) { this.doneFolder = doneFolder; }
    public String getErrorFolder() { return errorFolder; }
    public void setErrorFolder(String errorFolder) { this.errorFolder = errorFolder; }
    public String getProcessedOn() { return processedOn; }
    public void setProcessedOn(String processedOn) { this.processedOn = processedOn; }

    private String messageId;
    private InboxMessage message;
    private String connectionName;
    private String inputFolder;
    private String doneFolder;
    private String errorFolder;
    private String processedOn;

    public InboxMessageContext(String messageId, InboxMessage message, String connectionName, String inputFolder, String doneFolder, String errorFolder, String processedOn) {
        this.messageId = messageId;
        this.message = message;
        this.connectionName = connectionName;
        this.inputFolder = inputFolder;
        this.doneFolder = doneFolder;
        this.errorFolder = errorFolder;
        this.processedOn = processedOn;
    }
}
