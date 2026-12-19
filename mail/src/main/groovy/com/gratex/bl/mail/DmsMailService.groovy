package com.gratex.bl.mail

import com.fasterxml.jackson.databind.ObjectMapper
import com.gratex.bl.config.EnvironmentProperties
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.cron.CronService
import com.gratex.bl.interfaces.events.Event
import com.gratex.bl.interfaces.events.RepositoryEventHandler
import com.gratex.bl.interfaces.mail.MailService
import com.gratex.bl.interfaces.mail.SendMail
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.dms.FileStorageService
import com.gratex.bl.mail.inbox.IMAPMailHandler
import com.gratex.bl.mail.inbox.InboxMessageHandler
import com.gratex.bl.mail.inbox.InboxReader
import com.gratex.bl.mail.send.SendMailDms
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.Assert
import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.BeanNameAware
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.ApplicationContext
import org.springframework.context.event.EventListener
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.stereotype.Component

import javax.mail.*

/**
 * https://javaee.github.io/javamail/docs/api/com/sun/mail/imap/package-summary.html
 **/
@Component
@CompileStatic
class DmsMailService implements InitializingBean, MailService, BeanNameAware, RepositoryEventHandler, Runnable{

    protected final static Logger log = LoggerFactory.getLogger(DmsMailService.class)
    //private void logi(msg){log.info(msg);}

    @Autowired
    ApplicationContext applicationContext

    @Autowired
    FileStorageService fileStorageService

    @Autowired
    MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter

    @Autowired
    EnvironmentProperties environmentProperties

    Session smtpSession

    protected Map<String, InboxReader> inboxReaders = Collections.synchronizedMap([:])

    String beanName

    @Autowired CronService cronService

    @Value('${mail.imap.batch.enable:false}')
    boolean imapBatchEnable

    @Value('${mail.sameEnvelopeFrom:false}')
    boolean sameEnvelopeFrom

    @Value('${mail.imap.batch.cron:0 0/1 * * * ?}')
    String imapBatchCron

    @Value('${mail.store.protocol:imaps}')
    String imapStoreProtocol

    @Value('${mail.debug:false}')
    boolean mailDebug

    @Value('${mail.disable:false}')
    private boolean disable = false

    @Override
    void afterPropertiesSet(){
        Properties props = environmentProperties.properties('mail')
        for(entry in props.entrySet()){
            String val=entry.getValue()
            String key=entry.getKey()
            if(key.contains('password')||key.contains('pwd')) val="*****"
            log.info("config {key:'"+key+"',value:'"+val+"'}")
        }

        //read all smtp properties
        props = environmentProperties.properties('mail.smtp')
        props['mail.debug'] = mailDebug

        def smtpAuth = Boolean.parseBoolean(String.valueOf(props.getProperty('mail.smtp.auth')))

        smtpSession = smtpAuth?Session.getInstance(props, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(
                            String.valueOf(props.getProperty('mail.smtp.username')),
                            String.valueOf(props.getProperty('mail.smtp.password')))
                }
            }): Session.getInstance(props)

    }

    @EventListener(ApplicationReadyEvent.class)
    void init(){
        if ( imapBatchEnable) {
            Thread.start {
                initImapReaders()
            }
        }
    }

    private Transport transport

    synchronized Transport getTransport() throws Exception {
        if (transport == null || !transport.isConnected()) {
            transport = smtpSession.getTransport("smtp")
            Properties props = environmentProperties.properties('mail.smtp')

            String s = "|"
            for(Object tmp in props.keys()){
                def v = props.getProperty(tmp.toString())
                s += ""+tmp+" "+tmp.getClass()+"="+v+"|"
            }

            String smtpAuthKey = 'mail.smtp.auth'
            String ap = props.getProperty(smtpAuthKey)
            String a = null

            String smtpUsernameKey = 'mail.smtp.username'
            String  u = null

            String smtpPasswordKey = 'mail.smtp.password'
            String  p = null

            for(entry in props.entrySet()){
                String val=entry.getValue()
                String key=entry.getKey()

                if(smtpAuthKey.equals(key)) a = val
                if(smtpUsernameKey.equals(key)) u = val
                if(smtpPasswordKey.equals(key)) p = val

                if(key.contains('password')||key.contains('pwd')) val="*****"

                List chars = new ArrayList()
                for(char c in val.toCharArray()) chars.add((int)c)

                List charsKey = new ArrayList()
                for(char c in key.toCharArray()) charsKey.add((int)c)
                log.info("configTransport {key:'"+key+"',value:'"+val+"' "+(key.length())+"/"+(val.length())+" "+charsKey+"/"+chars+" } ")
            }

            log.info("configTransport {key:'smtpAuth' :'"+a+" "+u+" "+p+"' "+a?.getClass()+" "+ u?.getClass() + " "+ p?.getClass() +" } "+ap+" "+s)

            def smtpAuth = Boolean.parseBoolean(String.valueOf(a).trim())

            log.info("configTransport {key:'smtpAuth': '"+smtpAuth+"'}")

            if(smtpAuth){
                transport.connect(
                        String.valueOf(u),
                        String.valueOf(p)
                    )
            }else {
                transport.connect()
            }
        }
        return transport
    }

    void sendMessage(Message msg, Address[] addresses) {

        if(disable) {
            log.info("Mail sent disabled by configuration (mail.disable=true). subject: ${msg.subject} , to: ${msg.getRecipients(Message.RecipientType.TO)} , cc: ${msg.getRecipients(Message.RecipientType.CC)} , bcc : ${msg.getRecipients(Message.RecipientType.BCC)}")
        }else {
            getTransport().sendMessage(msg, addresses)
            log.info("Mail sent with subject: ${msg.subject} , to: ${msg.getRecipients(Message.RecipientType.TO)} , cc: ${msg.getRecipients(Message.RecipientType.CC)} , bcc : ${msg.getRecipients(Message.RecipientType.BCC)}")
        }
    }

    def initImapReaders() {
        //read all imap properties. imap properties must be named
        //e.g. mail.imap.myconnection.timeout
        Properties imapProps = environmentProperties.properties('mail.imap')

        imapProps.remove('mail.imap.batch.enable')
        imapProps.remove('mail.imap.batch.cron')
        imapProps.remove('mail.imap.batch.maxItems')

        String imapPrefix = 'mail.imap'
        int prefixLen = imapPrefix.length()

        Map<String, Map<String,Object>> imapSettings = [:]

        if ( imapSettings && !imapBatchEnable ) {
            log.warn( "IMAP settings are not empty but mail batch is not enabled")
        }

        imapProps.each { def k, def v ->
            String afterPrefix = k.toString().substring(prefixLen)
            int indexVal1 = afterPrefix.indexOf('.')
            Assert.isTrue(indexVal1 >= 0)?.message( "IMAP mail properties require connection logical name. Bad property pattern $k")
            String infix = afterPrefix.substring(0,indexVal1+1)
            afterPrefix = afterPrefix.substring(indexVal1+1)
            int indexVal = afterPrefix.indexOf('.')
            Assert.isTrue(indexVal > 0)?.message( "IMAP mail properties require connection logical name. Bad property pattern $k")
            String suffixVal = afterPrefix.substring(indexVal + 1)
            String connectionName = afterPrefix.substring(0, indexVal)

            Map<String, Object> connectionVals = imapSettings[connectionName]
            if (connectionVals == null) {
                connectionVals = [:]
                imapSettings[connectionName] = connectionVals
            }

            connectionVals[imapPrefix + infix + suffixVal] = v
        }

        imapSettings.each{ String k,  Map<String,Object> v ->
            //check imap reader is enabled
            def enable = v.remove ( 'mail.imap.enable')
            if ( enable == false )
                return

            try {
                inboxReaders[k] = initInboxReader(k, v)
            } catch (Exception e) {
                log.error("failed to initialize inbox reader ${k}", e)
            }
        }

        if ( imapBatchEnable ) {
            cronService.add( "inboxReader", imapBatchCron, this )
        }
    }

    protected InboxReader initInboxReader ( String k, Map<String,Object> v) {
        String handlerName = v.remove ( 'mail.imap.handler')
        Assert.notNull( handlerName)?.message( "IMAP handler bean name required, please specify mail.imap.${k}.handler")

        InboxMessageHandler handler = applicationContext.getBean( handlerName, InboxMessageHandler.class )

        v['mail.store.protocol'] = imapStoreProtocol
        v['mail.debug'] = mailDebug
        IMAPMailHandler mailHandler = applicationContext.getBean(IMAPMailHandler.class, v)
        InboxReader result = applicationContext.getBean(InboxReader.class, k, handler, v, fileStorageService, mailHandler)
        inboxReaders[k] = result
        return result

    }

    @Override
    SendMail newMail(){
        new SendMailDms()
    }

    TransactionContext tctx() {
        applicationContext.getBean(TransactionContext.class)
    }


    protected void sendInternal(SendMail mail, MapExt entity, EntityRepository repo, TransactionContext tctx){

        ObjectMapper mapper = mappingJackson2HttpMessageConverter.objectMapper
        Map mailMap = mapper.convertValue ( mail, Map.class)

        Assert.notNull(repo)?.message("Mail must be sent within entity transaction, primary repo is null")

        repo.addEvent( entity,
                new Event (
                        beanName:  beanName,
                        parameters : mailMap,
                        maxRetryCount: mail.getRetryCount()
                )
                ,  tctx)

    }

    @Override
    void send(SendMail mail, EntityContext ctx) {
        sendInternal (mail, (MapExt) ctx.entity, ctx.repository, ctx.transactionContext)
    }

    @Override
    void send(SendMail mail) {
        ((SendMailDms)mail).send(this, smtpSession, fileStorageService)
    }

    @Override
    void eval(MapExt event, EntityContext ctx) {
        Map params = (Map) event.parameters
        ObjectMapper mapper = mappingJackson2HttpMessageConverter.objectMapper
        SendMailDms mail = mapper.convertValue ( params, SendMailDms.class)
        mail.readDmsAttachments(fileStorageService)
        mail.send(this, smtpSession, fileStorageService)
    }

    @Override
    Object getMessage(SendMail m) {
        SendMailDms mail = (SendMailDms)m
        mail.readDmsAttachments(fileStorageService)
        return mail.create(this, smtpSession, fileStorageService)
    }

    @Override
    boolean isOrdered() {
        return false
    }

    @Override
    boolean isEager() {
        return false
    }

    @Override
    Runnable getInboxReader(String connectionName) {
        return inboxReaders.get(connectionName)
    }

    @Override
    Runnable addInboxReader(String connectionName, Map<String,Object> properties) {
        initInboxReader(connectionName, properties)
    }

    @Override
    Runnable removeInboxReader(String connectionName) {
        inboxReaders.remove(connectionName)
    }

    @Override
    void removeAllInboxReaders() {
        inboxReaders.clear()
    }

    @Override
    Set<String> getInboxReaderNames() {
        return inboxReaders.keySet()
    }

    @Override
    void setBeanName(String name) {
        beanName = name
    }

    /**
     * Executed in batch if batch for imap inbox is configured
     */
    @Override
    void run() {
        inboxReaders.values().each {
            it.run()
        }
    }
}
