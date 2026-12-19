package com.gratex.bl.mail.inbox;

import de.saly.javamail.mock2.MailboxFolder;
import de.saly.javamail.mock2.MockMailbox;
import io.vavr.collection.HashMap;
import io.vavr.collection.List;
import io.vavr.collection.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.UUID;
import java.util.function.Function;

public class IMAPMailHandlerTest {
    private static final String user = "test@example.com";
    private static MockMailbox mb;
    private static MailHandler mh;
    private static final Map<String, ?> prs = HashMap.of("mail.imap.user", user,
            "mail.imap.auth", "true",
            "mail.imap.port", "-1",
            "mail.store.protocol", "mock_imaps");
    @BeforeEach
    public void setup() throws MessagingException {
        mb = MockMailbox.get(user);
        mh = new IMAPMailHandler(prs.toJavaMap());
    }
    @AfterEach
    public void teardown() throws MessagingException {
    }
    private MailboxFolder randomFolder() throws MessagingException {
        return mb.getRoot().getOrAddSubFolder(randomStr()).create();
    }
    private String randomStr() { return UUID.randomUUID().toString(); }
    private MimeMessage randomMessage() throws MessagingException {
        final MimeMessage msg = new MimeMessage((Session) null);
        msg.setSubject(randomStr());
        msg.setFrom(randomStr()+"@sender.com");
        msg.setRecipient(Message.RecipientType.TO, new InternetAddress(randomStr()+"@unknown.com"));
        msg.setText(randomStr());
        return msg;
    }
    @Test
    public void existsWorks() throws MessagingException {
        final MailboxFolder f = randomFolder();
        Assertions.assertTrue(mh.exists(f.getName()));
        Assertions.assertFalse(mh.exists(randomStr()));
    }
    private static final Function<List<Msg>,Map<String,List<Msg>>> hr = msgs -> HashMap.of("ok",msgs);

    @Test
    public void processWorks() throws MessagingException {
        final MailboxFolder f = randomFolder();
        final MimeMessage msg = randomMessage();
        for(int i = 1; i<=10; i++) f.add(msg);
        Assertions.assertEquals(HashMap.of("ok",10), mh.process(f.getName(), 100, hr).mapValues(List::size));
        Assertions.assertEquals(HashMap.of("ok",5), mh.process(f.getName(), 5, hr).mapValues(List::size));
        Assertions.assertNull(mh.process(randomStr(), 5, hr));
    }
    @Test
    public void moveWorks() throws MessagingException {
        final MailboxFolder from = randomFolder();
        final MailboxFolder to = randomFolder();
        for(int i = 1; i<=10; i++) from.add(randomMessage());
        final List<Msg> msgs = mh.process(from.getName(), 7, hr).get("ok").get();
//        mh.move(msgs,from.getName(),to.getName());
//        Assertions.assertEquals(HashMap.of("ok",3),mh.process(from.getName(),10, hr).mapValues(List::size));
//        Assertions.assertEquals(HashMap.of("ok",7),mh.process(to.getName(),10, hr).mapValues(List::size));
    }
}
