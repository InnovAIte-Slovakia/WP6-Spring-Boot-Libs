package com.gratex.bl.mail.send

import com.fasterxml.jackson.annotation.JsonProperty
import com.gratex.bl.interfaces.mail.SendMail
import com.gratex.bl.interfaces.persistence.dms.FileInfo
import com.gratex.bl.interfaces.persistence.dms.FileStorageService
import com.gratex.bl.mail.DmsMailService
import com.gratex.bl.util.Assert
import com.sun.mail.smtp.SMTPMessage
import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.util.StreamUtils

import javax.activation.DataHandler
import javax.mail.Address
import javax.mail.BodyPart
import javax.mail.Session
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeBodyPart
import javax.mail.internet.MimeMessage
import javax.mail.internet.MimeMultipart
import java.nio.charset.StandardCharsets

@CompileStatic
class SendMailDms implements SendMail {
    private final static Logger log = LoggerFactory.getLogger(SendMail.class)

    @JsonProperty
    String from

    SendMailDms from(String fr){
        from = fr
        this
    }

    @JsonProperty
    String subject

    @JsonProperty
    String envelopeFrom

    SendMailDms subject(String s){
        subject = s
        this
    }

    @JsonProperty
    List<String> to

    SendMailDms to(String a){
        if ( to == null )
            to = []

        if ( a)
            to.add(a)
        this
    }

    @JsonProperty
    List<String> cc = []

    SendMailDms cc(String a){
        if ( cc == null )
            cc = []
        if ( a)
            cc.add(a)
        this
    }

    @JsonProperty
    List<String> bcc = []

    SendMailDms bcc(String a){
        if ( bcc == null )
            bcc = []
        if ( a)
            bcc.add(a)
        this
    }

    @JsonProperty
    String text

    SendMailDms text(String txt){
        this.text = txt
        textFromDms = null
        this
    }

    @JsonProperty
    String textFromDms
    SendMailDms textFromDms(String attachmentId){
        this.textFromDms = attachmentId
        text = null
        this
    }


    @JsonProperty
    String html

    SendMailDms html(String html){
        this.html = html
        htmlFromDms = null
        this
    }

    @JsonProperty
    String date

    SendMailDms date(String date){
        this.date = date
        this
    }

    @JsonProperty
    String htmlFromDms
    SendMailDms htmlFromDms(String attachmentId){
        this.htmlFromDms = attachmentId
        html = null
        this
    }

    @JsonProperty
    List<String> attachments

    SendMailDms attachment(String attachmentId){
        if ( attachments == null )
            attachments = []

        attachments.add(attachmentId)
        this
    }

    int retryCount = 10

    SendMail retryCount(int count) {
        retryCount = count
        this
    }

    List<SendAttachment> dmsAttachments
    void readDmsAttachments (FileStorageService fs) {

        if (textFromDms ) {
            FileInfo fi = fs.readFileInfo(textFromDms)
            Assert.notNull (fi)?.message( "Attachment not available $textFromDms" )
            InputStream is = fs.read(fi.fileId())
            text = StreamUtils.copyToString(is, StandardCharsets.UTF_8)
        }

        if (htmlFromDms ) {
            FileInfo fi = fs.readFileInfo(htmlFromDms)
            Assert.notNull (fi)?.message( "Attachment not available $htmlFromDms" )
            InputStream is = fs.read(fi.fileId())
            html = StreamUtils.copyToString(is, StandardCharsets.UTF_8)
        }

        dmsAttachments=[]
        if ( !attachments)
            return

        for (id in attachments) {
            FileInfo fi = fs.readFileInfo(id)
            def a = new SendAttachment()
            dmsAttachments.add(a)

            a.name(fi.fileName())
            a.contentType(fi.contentType())
            a.inputStream { fs.read(fi.fileId()) }
        }
    }

    MimeMultipart mixed(Session session, BodyPart p){
        MimeMultipart m = new MimeMultipart('mixed')
        m.addBodyPart(p)

        for(a in dmsAttachments){
            MimeBodyPart attachment = new MimeBodyPart()

            if(a.name) attachment.setFileName(a.name)

            if ("MESSAGE/RFC822".equalsIgnoreCase(a.getContentType())) {
                MimeMessage forward = new MimeMessage(session, a.getInputStream())
                attachment.setContent(forward, "MESSAGE/RFC822")
            }else{
                attachment.setDataHandler(new DataHandler(a))
            }

            m.addBodyPart(attachment)
        }

        m
    }

    MimeMessage create(DmsMailService mailService, Session session, FileStorageService fileStorageService){
        try {
            MimeMessage msg
            if(envelopeFrom) {
                msg = new SMTPMessage(session)
                msg.setEnvelopeFrom(envelopeFrom)
            }else if(mailService.sameEnvelopeFrom){
                msg = new SMTPMessage(session)
                msg.setEnvelopeFrom(from)
            }else {
                msg = new MimeMessage(session)
            }

            if(date){
                msg.setHeader('Date', date)
            }

            if (from) msg.setFrom(from)
            if (to) msg.setRecipients(MimeMessage.RecipientType.TO, to.findResults {
                it?InternetAddress.parse(it):null
            }.flatten().toArray(new Address[0]))
            if (cc) msg.setRecipients(MimeMessage.RecipientType.CC, cc.findResults {
                it?InternetAddress.parse(it):null
            }.flatten().toArray(new Address[0]))
            if (bcc) msg.setRecipients(MimeMessage.RecipientType.BCC, bcc.findResults {
                it?InternetAddress.parse(it):null
            }.flatten().toArray(new Address[0]))
            if (subject) msg.setSubject(subject, 'UTF-8')

            MimeMultipart mm = null

            if (html) {
                def htmlPart = new HtmlPart(html)
                if (htmlPart.isMultipart()) {
                    MimeMultipart mp = htmlPart.multipart(fileStorageService)
                    if (text) {
                        MimeBodyPart textAlt = new MimeBodyPart()
                        textAlt.setContent(text, "text/plain; charset=utf-8")

                        MimeBodyPart htmlAlt = new MimeBodyPart()
                        htmlAlt.setContent(mp)

                        MimeMultipart alt = new MimeMultipart("alternative")
                        alt.addBodyPart(htmlAlt)
                        alt.addBodyPart(textAlt)

                        mm = alt
                    } else {
                        mm = mp
                    }

                    if (dmsAttachments) {
                        MimeBodyPart bp = new MimeBodyPart()
                        bp.setContent(mm)

                        mm = mixed(session, bp)
                    }
                } else {
                    if (dmsAttachments) {
                        MimeBodyPart bp = new MimeBodyPart()
                        bp.setContent(html, 'text/html; charset=utf-8')

                        mm = mixed(session, bp)
                    } else {
                        msg.setContent(html, 'text/html; charset=utf-8')
                    }
                }
            } else if (text) {
                if (dmsAttachments) {
                    MimeBodyPart bp = new MimeBodyPart()
                    bp.setContent(text, 'text/plain; charset=utf-8')

                    mm = mixed(session, bp)
                } else {
                    msg.setContent(text, 'text/plain; charset=utf-8')
                }
            }

            if (mm)
                msg.setContent(mm)

            msg.saveChanges()

            return msg
        } catch ( Exception ex ) {
            log.error("Error while sending mail with subject: $subject , to: $to , cc: $cc , bcc : $bcc", ex)
            throw ex
        }
    }

    void send(DmsMailService mailService, Session session, FileStorageService fileStorageService){
        try {
            def msg = create(mailService, session, fileStorageService)
            mailService.sendMessage(msg, msg.getAllRecipients())
        } catch ( Exception ex ) {
            log.error("Error while sending mail with subject: $subject , to: $to , cc: $cc , bcc : $bcc", ex)
            throw ex
        }
    }

}
