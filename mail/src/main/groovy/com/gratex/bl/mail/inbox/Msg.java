package com.gratex.bl.mail.inbox;

import javax.mail.Message;

public interface Msg {
    Message get();
    String getID();
}
