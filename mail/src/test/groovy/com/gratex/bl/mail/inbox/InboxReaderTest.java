package com.gratex.bl.mail.inbox;

import io.vavr.collection.HashMap;
import io.vavr.collection.List;
import io.vavr.collection.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import javax.mail.Message;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

public class InboxReaderTest {
    private static final Map<String, String> cfg = HashMap.of("mail.imap.folder.input", "PerUserInbox",
            "mail.imap.folder.done", "upm2-processed",
            "mail.imap.folder.error", "upm2-failed",
            "retry.attempts", "1",
            "retry.interval", "0");
    private Map<String,Integer> pres(int _do, int _ok, int _er) { return HashMap.of("do",_do,"ok",_ok,"er",_er); }
    private MailHandler mockMailHandler() {
        Set<String> seen = new HashSet<>();
        return new MailHandler() {
            @Override public boolean exists(String folder) { return !"notexists".equals(folder); }
            @Override public Map<String, List<Msg>> process(String folder, int max, Function<List<Msg>, Map<String, List<Msg>>> callback) {
                return seen.add(folder)?
                        callback.apply(List.of(new Msg(){
                            @Override public Message get() { return null; }
                            @Override public String getID() { return "ID"; }}))
                        :null;
            }
            @Override public void move(List<Msg> msgs, String from, String to) { }
        };
    }
    private InboxMessageHandler mockInboxMessageHandler() {
        Set<String> added = new HashSet<>();
        return new InboxMessageHandler() {
            @Override public void add(InboxMessageContext ctx) {
                added.add(ctx.getProcessedOn());
                if("errors".equals(ctx.getProcessedOn()))throw new RuntimeException("errors folder");}
            @Override public java.util.List<String> resolveFolders(String in) { return Arrays.asList("exists","notexists", "errors"); }
            @Override public String status(InboxMessageContext ctx) { return added.contains(ctx.getProcessedOn()) ? "processed" : "new"; }
            @Override public boolean isSync() { return true; }
        };
    }

    @Test
    public void processWorks(){
        InboxReader rdr = new InboxReader("rdr", mockInboxMessageHandler(), cfg.toJavaMap(),null, mockMailHandler());
        Assertions.assertEquals(HashMap.of("exists", pres(0,1,0), "errors", pres(0,0,1)),
                rdr.go().mapValues(m -> m.mapValues(List::size)));
    }
}
