package com.gratex.bl.mail.inbox;

import com.sun.mail.imap.IMAPMessage;

import javax.mail.Message;
import javax.mail.MessagingException;

public class IMAPMsg implements Msg {
    // can't use IMAPMessage directly because tests use MockMessage with IMAPMailHandler
    // crazy java
    private final Message msg;
    public IMAPMsg(Message msg) { this.msg = msg; }
    @Override public Message get() { return msg; }
    @Override public String getID() {
        try {
            return ((IMAPMessage) msg).getMessageID();
        } catch (MessagingException ex) {
            throw new RuntimeException( ex );
        }
    }
}
