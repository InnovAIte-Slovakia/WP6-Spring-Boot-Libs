package com.gratex.bl.mail.inbox;

//import com.github.benmanes.caffeine.cache.Caffeine;
//import com.github.benmanes.caffeine.cache.LoadingCache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.sun.mail.imap.IMAPFolder;
import com.sun.mail.imap.IMAPStore;
import io.vavr.collection.List;
import io.vavr.collection.Map;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.mail.*;
import java.time.Duration;
import java.util.Arrays;
import java.util.Objects;
import java.util.Properties;
import java.util.function.Function;

//import com.gratex.bl.cache.CacheManager;


@Component
@Scope("prototype")
public class IMAPMailHandler implements MailHandler {
    static Logger log = LoggerFactory.getLogger(IMAPMailHandler.class);

    @Value("${mail.imap.connectiontimeout:5000}")
    private String imapConnectionTimeout = "5000";
    @Value("${mail.imap.timeout:5000}")
    private String imapTimeout = "5000";
    @Value("${mail.imap.writetimeout:10000}")
    private String imapWriteTimeout = "10000";
    @Value("${mail.imap.appendbuffersize:1048576}")
    private String imapAppendBufferSize = "1048576";
    @Value("${mail.imaps.connectiontimeout:5000}")
    private String imapsConnectionTimeout = "5000";
    @Value("${mail.imaps.timeout:5000}")
    private String imapsTimeout = "5000";
    @Value("${mail.imaps.writetimeout:10000}")
    private String imapsWriteTimeout = "10000";
    @Value("${mail.imaps.appendbuffersize:1048576}")
    private String imapsAppendBufferSize = "1048576";
    @Value("${gtx.mail.debug:false}")
    private boolean debug = false;
    @Value("${gtx.mail.imap.foldercache.expiremin:60}")
    private int folderCacheExpireMinutes = 60;
    @Value("${gtx.mail.imap.foldercache.maxsize:300}")
    private int folderCacheMaxSize = 300;

    private final java.util.Map<String, ?> sourceProperties;
    private final boolean auth; // whether we need to authenticate or not
    private Session ses;private IMAPStore st;
    private boolean canMove; // if store supports IMAP MOVE
    private final Properties prs=new Properties();
    private LoadingCache<String,Boolean> frex;

    /* mail.imap.connectiontimeout     - Socket connection timeout value in milliseconds. This timeout is implemented by java.net.Socket. Default is infinite timeout.
       mail.imap.timeout               - Socket read timeout value in milliseconds. This timeout is implemented by java.net.Socket. Default is infinite timeout.
       mail.imap.writetimeout          - Socket write timeout value in milliseconds. This timeout is implemented by using a java.util.concurrent.ScheduledExecutorService per connection that schedules a thread to close the socket if the timeout expires. Thus, the overhead of using this timeout is one thread per connection. Default is infinite timeout.
       mail.imap.appendbuffersize      - Maximum size of a message to buffer in memory when appending to an IMAP folder. If not set, or set to -1, there is no maximum and all messages are buffered. If set to 0, no messages are buffered. If set to (e.g.) 8192, messages of 8K bytes or less are buffered, larger messages are not buffered. Buffering saves cpu time at the expense of short term memory usage. If you commonly append very large messages to IMAP mailboxes you might want to set this to a moderate value (1M or less). */
    private Map<String,String> defaults() {
        return io.vavr.collection.HashMap.of(
            "mail.imap.connectiontimeout", imapConnectionTimeout,
            "mail.imap.timeout",           imapTimeout,
            "mail.imap.writetimeout",      imapWriteTimeout,
            "mail.imap.appendbuffersize",  imapAppendBufferSize)
            .put("mail.imaps.connectiontimeout", imapsConnectionTimeout)
            .put("mail.imaps.timeout",          imapsTimeout)
            .put("mail.imaps.writetimeout",     imapsWriteTimeout)
            .put("mail.imaps.appendbuffersize", imapsAppendBufferSize);
    }
    private boolean dbg(){return debug;}
    private String prop(String k){return prs.getProperty(k);}
    private String prop(String k,String or){return prs.getProperty(k,or);}
    private synchronized void initSession(){ses= Session.getInstance(prs);}
    private Session session(){if(ses==null)initSession();return ses;}

    private void connect() throws MessagingException {
        if(auth)st.connect(prop("mail.imap.host"),Integer.parseInt(prop("mail.imap.port")),
                prop("mail.imap.user"),prop("mail.imap.password"));
        else st.connect();}

    private synchronized void initStore() throws MessagingException {
        st=(IMAPStore)session().getStore(prop("mail.store.protocol","imaps"));
        connect();canMove=st.hasCapability("MOVE");}
    private IMAPStore store() throws MessagingException {
        if(st==null)initStore();else if(!st.isConnected()){st.close();initStore();}
        return st;
    }
    private IMAPFolder fldr(String s) throws MessagingException{
        return (IMAPFolder) store().getFolder(s);
    }
    private static final FetchProfile full;
    static{ full = new FetchProfile(); full.add(IMAPFolder.FetchProfileItem.MESSAGE); }
    private void fillProperties(java.util.Map<String, ?> _prs) { prs.putAll(defaults().toJavaMap()); prs.putAll(_prs); }
    private boolean readAuth() { return Boolean.parseBoolean(prop("mail.imap.auth")); }
    private void logInit() {
        StringBuilder sb = new StringBuilder("Initializing IMAPMailHandler from: {");
        prs.forEach((k,v)->{sb.append(k);sb.append(":");sb.append(((String)k).contains("pass")?"****":v);sb.append(", ");});
        log.info(sb.append("}").toString());
    }
    private LoadingCache<String, Boolean> buildExistsCache() {
        return CacheBuilder.newBuilder()
                .expireAfterWrite(Duration.ofMinutes(folderCacheExpireMinutes))
                .maximumSize(folderCacheMaxSize)
                .build(new CacheLoader<String, Boolean>(){
                    @Override
                    public Boolean load(String f) throws Exception {
                        if(dbg()) log.info("checking {}",f);
                        return fldr(f).exists();
                    }
                });
    }
    ////////////////
    // PUBLIC API //
    ////////////////
    public IMAPMailHandler(java.util.Map<String,?>_prs){
        sourceProperties = _prs;
        fillProperties(_prs);
        logInit();
        auth = readAuth();
        frex = buildExistsCache();
    }

    @PostConstruct
    void init(){
        fillProperties(sourceProperties);
        logInit();
        frex = buildExistsCache();
    }
    @Override public boolean exists(String folder){
        try {
            return Objects.requireNonNull(frex.get(folder));
        }catch (Exception exc){
            throw new RuntimeException(exc.getMessage(), exc);
        }
    }
    // The underlying Folder of Msgs will be closed and therefore no network requests can be made up on them.
    @Override public Map<String, List<Msg>> process(String folder, int max, Function<List<Msg>, Map<String, List<Msg>>> callback) {
        if (!exists(folder)) return null;
        try (IMAPFolder f = fldr(folder)) {
            f.open(Folder.READ_WRITE);
            int cnt = f.getMessageCount();
            if (cnt == 0) return null;
            javax.mail.Message[] msgs = f.getMessages(1, Math.min(max, cnt));
            f.fetch(msgs, full);
            return callback.apply(Arrays.stream(msgs).map(IMAPMsg::new).collect(List.collector()));
        } catch (NoSuchProviderException ex) {
            throw new RuntimeException( ex );
        }catch (MessagingException ex) {
            throw new RuntimeException( ex );
        }
    }
    // Usage of `move` is only guaranteed to work inside the `process` callback
    @Override public void move(List<Msg> msgs, String from, String to) {
        try (IMAPFolder fi = fldr(from); IMAPFolder fo = fldr(to)) {
            fi.open(Folder.READ_WRITE);
            javax.mail.Message[] msgs2 = msgs.map(Msg::get).toJavaArray(javax.mail.Message[]::new);
            if (canMove) fi.moveMessages(msgs2, fo);
            else {
                fi.copyMessages(msgs2, fo);
                fi.setFlags(msgs2, new Flags(Flags.Flag.DELETED), true);
                fi.expunge(msgs2);
            }
        } catch (NoSuchProviderException ex) {
            throw new RuntimeException( ex );
        }catch (MessagingException ex) {
            throw new RuntimeException( ex );
        }
    }
}
