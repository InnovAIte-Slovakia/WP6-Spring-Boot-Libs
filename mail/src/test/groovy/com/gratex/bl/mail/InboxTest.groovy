package com.gratex.bl.mail


import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import javax.mail.Authenticator
import javax.mail.PasswordAuthentication
import javax.mail.Session

@CompileStatic
class InboxTest {

    @Test
    void test01() {


        //session.setDebug(true);

//        Store store = session.getStore("imaps")
//        store.connect('mail.example.com','EXAMPLE\\testuser', 'changeit')
//
//
//        def l = store.getFolder('Drafts')
//        l.open(Folder.READ_ONLY)
//        def msgs = (IMAPMessage) l.getMessages(1, 1)[0]
//
//        def dms = new FsDms(){
//            FileInfo write(String uuidId, String fileName, String contentType, Consumer<OutputStream> data) {
//                println(uuidId +'/'+ fileName)
//                data.accept(new ByteArrayOutputStream())
//            }
//        }
//        dms.rootPath = '/home/user/'
//        dms.afterPropertiesSet()
//
//        new InboxMessage(msgs, dms)

    }

    /* @Test
    void test01() {
        def r = new InboxReader(new InboxMessageHandler() {

            @Override
            void add(String msgId, InboxMessage msg) {
                println(msgId)
                println(msg.contents.head().content)
                println(msg.attachments.head().content)
            }

            boolean done = false

            @Override
            boolean isDone(String msgId) {
                if(done) return true

                done = true
                return false
            }
        }, [

                'mail.imaps.ssl.trust' : '*'
        ], 'test-in', 'test-out', null)

        r.run()
        //r.run()

    } */

}
