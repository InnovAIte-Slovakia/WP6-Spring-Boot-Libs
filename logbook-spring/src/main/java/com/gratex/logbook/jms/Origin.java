package com.gratex.logbook.jms;

import lombok.Getter;

@Getter
public enum Origin {
    OUTBOUND("producer"),
    INBOUND("consumer");

    final String jmsTypeName;

    Origin(String jmsTypeName){
        this.jmsTypeName = jmsTypeName;
    }
}
