package com.gratex.bl.mail.inbox;

import io.vavr.collection.List;
import io.vavr.collection.Map;

import java.util.function.Function;

public interface MailHandler {
    boolean exists(String folder);
    Map<String, List<Msg>> process(String folder, int max, Function<List<Msg>, Map<String, List<Msg>>> callback);
    void move(List<Msg> msgs, String from, String to);
}
