package com.gratex.bl.mail.inbox;

import java.util.Collections;
import java.util.List;

public interface InboxMessageHandler {

    void add(InboxMessageContext ctx);

    // list of input folders can be dynamic, for example based on users of the system
    default List<String> resolveFolders(String in) { return Collections.singletonList(in); }
    /** either status or isDone needs to be implemented. Prefer status, isDone is here for backward compatibility
     "new"        -> haven't seen it yet
     "processing" -> (async only) not done with processing yet
     "processed"  -> successful
     "failed"     -> couldn't do, error
     */
    default String status(InboxMessageContext ctx) { return isDone(ctx) ? "processed" : "new"; }
    default boolean isDone( InboxMessageContext ctx) { return "processed".equals(status(ctx));}
    default boolean isSync() { return false;}
}
