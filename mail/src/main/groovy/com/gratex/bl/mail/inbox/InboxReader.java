package com.gratex.bl.mail.inbox;

import com.gratex.bl.interfaces.persistence.dms.FileStorageService;
//import com.gratex.opentracing.TracerX;
import com.sun.mail.imap.IMAPMessage;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.vavr.collection.HashMap;
import io.vavr.collection.List;
import io.vavr.collection.Map;
import io.vavr.collection.Stream;
import io.vavr.control.Option;
import io.vavr.control.Try;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;


import javax.mail.MessagingException;
import java.time.Duration;
import java.util.Collections;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
@Scope("prototype")
public class InboxReader implements Runnable {
    static Logger log = LoggerFactory.getLogger(InboxReader.class);

    @Value("${gtx.mail.debug:false}")
    private boolean debug = false;
    @Value("${mail.imap.batch.maxItems:1000}")
    private int batchMaxItems = 1000;
    @Value("${gtx.mail.imap.processtimeout:20000}")
    private int processTimeoutMs = 20000;
    @Value("${gtx.inboxreader.rt.disabled:false}")
    private boolean realTimeDisabled = false;

    private boolean dbg(){return debug;}
    private static final String OK="ok";private static final String DO="do";private static final String ER="er";
    private final String cn; // connection name
    private final InboxMessageHandler hr;
    private final FileStorageService fss;
    private final String fi; // input folder (will be resolved by hr to N folders or kept as list of 1)
    private final String fo; // output (done) folder
    private final String fe; // error folder for messages that couldn't be processed
    private final java.util.List<String>staticFolders; // when handler doesn't resolve folders dynamically
    private final java.util.Map<String,?> cfg;
    private final MailHandler mh;
    private final Retry retry;
    private int max(){return batchMaxItems;}
    private String frnm(String k){String f=(String)cfg.get("mail.imap.folder."+k);
        if(f==null)throw new IllegalStateException("property mail.imap."+cn+".folder."+k+" required.");return f;}
    public InboxReader(String cn,InboxMessageHandler hr,java.util.Map<String,?>prs,FileStorageService fss,MailHandler mh) {
        this.cn=cn;this.hr=hr;cfg=prs;this.fss=fss;this.mh=mh;
        fi=frnm("input");fo=frnm("done");fe=frnm("error");
        this.staticFolders= Collections.singletonList(fi);
        retry = Retry.of("InboxReader/"+cn, RetryConfig.custom()
                .maxAttempts(cfg.get("retry.attempts")==null?2:Integer.parseInt((String)cfg.get("retry.attempts")))
                .intervalFunction(i -> cfg.get("retry.intervalmillis")==null?500:Long.parseLong((String)cfg.get("retry.intervalmillis"))).build());
        if(!mh.exists(fo))throw new IllegalStateException("output folder " + fo + " must exist.");
        if(!mh.exists(fe))throw new IllegalStateException("output folder " + fe + " must exist.");}
    private List<String> folders(){return List.ofAll(Option.of(hr.resolveFolders(fi)).getOrElse(staticFolders));}
    private String process(Msg msg, String on) {

        InboxMessageContext ctx = new InboxMessageContext(msg.getID(), msg.get() == null ? null : new InboxMessage((IMAPMessage) msg.get(), fss), cn, fi, fo, fe, on);
        log.info("processing message {} on {}", msg.getID(), on);
        String status = hr.status(ctx);

        String finalStatus = ER;
        switch (status) {
            case "new":
                Try<Void> tr = Try.run(() -> hr.add(ctx));
                if (dbg()) log.debug("add resulted in {}", tr);
                if (tr.isFailure()) {
                    log.error("failed to run mail handler", tr.getCause());
                    break;
                }
                if (hr.isSync())
                    switch (hr.status(ctx)) {
                        case "new":
                            log.error("handler is sync but status after add is 'new'");
                            break;
                        case "processing":
                            log.error("handler is sync but status after add is 'processing'");
                            break;
                        case "processed":
                            finalStatus = OK;
                            break;
                        case "failed":
                            log.error("handler returned 'failed' status");
                            break;
                        default:
                            log.error("handler status cannot be '" + status + "'");
                    }
                else finalStatus = DO;
                break;
            case "processing":
                finalStatus = DO;
                break;
            case "processed":
                finalStatus = OK;
                break;
            case "failed":
                log.error("handler returned 'failed' status");
                break;
            default:
                log.error("handler status cannot be '" + status + "'");
        }

        if (!ER.equals(finalStatus)) log.info("handler finished in {} status", finalStatus);
        return finalStatus;
    }
    private static final Map<String,List<Msg>>base=HashMap.of(OK,List.empty(),DO,List.empty(),ER,List.empty());
    private Map<String, List<Msg>> one(String i)throws MessagingException{
        if(mh.exists(i)){if(dbg())log.info("processing {}", i); return doOne(i);}
        else{if(dbg())log.info("missing folder {}", i); return null;}}
    private Map<String, List<Msg>> doOne(String i) throws MessagingException {
        return Stream.continually(() ->
                mh.process(i, max(), msgs -> {
                    Map<String,List<Msg>>res=msgs.foldLeft(base,(ac,nx)->ac.put(process(nx,i),List.of(nx),List::pushAll));
                    if (dbg()) log.info("mails for {}: {}", i, res.mapValues(List::size));
                    // move ok's out, err to error, leave nok's be
                    mh.move(res.get(OK).get(), i, fo); mh.move(res.get(ER).get(), i, fe);
                    return res;
                })).takeWhile(Objects::nonNull).foldRight(HashMap.empty(),(nx,ac)->ac.merge(nx,List::pushAll));}
    /*
    we have a list of [in,out,err] folders
    each one is processed like so:
    - take all or at most `max` messages out
    - chunk them up on size `blk`
    - call `process` on each of them
    - collect the results, move good ones to `out` and bad ones to `err`
    `process` is tricky, we have .add() and .status()
    first we call `status`:
    - "new"        -> we run `add` on it. If sync we check result. If `add` blows up mark as "er"
    - "processing" -> async only, waiting to get processed, mark as "do"
    - "processed"  -> good to go, mark as "ok"
    - "failed"     -> bye, mark as "er"
    since this is going through the network we have to think about network issues.
    network requests are:
    - checking folder existence
    - fetching mails
    - moving mails
    - but the handler can also make network requests, both `add` and `status`
    What can go wrong?
    - unreachable/unresolvable
    - answer takes "forever"
    - answer is malformed
    Precautions we will take:
    - for unreachable we want to auto-retry the request a few times. Might just be temporary network issue
    - for slowness we want to time-limit the requests
    - for exceptions we want to blow up (hopefully someone above us is catching and logging?)
     */
    private static final ExecutorService es=Executors.newFixedThreadPool(1);
    private int timeoutMs() { return processTimeoutMs; }
    public Map<String, Map<String, List<Msg>>> go() {
        if(realTimeDisabled)return null;
        // TODO create a Pool class with IO and CPU thread pools
        long st = System.nanoTime();
        Map<String, Map<String,List<Msg>>> res = folders().foldRight(HashMap.empty(), (fr, ac) -> {
            if(dbg())log.info("folder: {}", fr);
            Callable<Map<String, List<Msg>>> call = Retry.decorateCallable(retry, () -> one(fr));
            if(dbg())retry.getEventPublisher().onRetry(event -> log.error("retry {} {}",fr, event.getLastThrowable()));
            Try<Map<String,List<Msg>>>tried=Try.of(()->es.submit(call).get(timeoutMs(),TimeUnit.MILLISECONDS));
            tried.onFailure(e -> log.error("failed to process folder for " + fr, e));
            if(dbg())tried.onSuccess(e -> {if(e!=null&&!e.isEmpty())log.info("processed for {} {}",fr, e.mapValues(List::size));});
            return tried.getOrNull()==null ? ac : ac.put(fr, tried.get());});
        if(dbg())log.info("took {}",Duration.ofNanos(System.nanoTime()-st));
        return res;}
    @Override public void run(){ go(); }
}
