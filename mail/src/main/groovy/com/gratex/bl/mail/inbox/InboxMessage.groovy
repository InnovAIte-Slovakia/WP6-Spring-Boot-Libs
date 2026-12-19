package com.gratex.bl.mail.inbox

import com.gratex.bl.interfaces.persistence.dms.FileInfo
import com.gratex.bl.interfaces.persistence.dms.FileStorageService
import com.sun.mail.imap.IMAPBodyPart
import com.sun.mail.imap.IMAPMessage
import com.sun.mail.imap.IMAPNestedMessage
import groovy.transform.CompileStatic
import org.apache.commons.io.IOUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import javax.mail.Address
import javax.mail.BodyPart
import javax.mail.Multipart
import javax.mail.Part
import javax.mail.internet.MimeMessage
import javax.mail.internet.MimeUtility
import java.time.LocalDateTime
import java.time.ZoneId

@CompileStatic
class InboxMessage {
    private final static Logger log = LoggerFactory.getLogger(InboxMessage.class)

    class MsgHeader {
        final String name
        final String value

        MsgHeader(String name, String value) {
            this.name = name
            this.value = value
        }
    }

    class MsgAttachment {
        final List<MsgHeader> headers = []
        final FileInfo dmsFile

        final String contentId
 //       final String fileName
 //       final String contentType
        final String description
        final String disposition
        final int lineCount
  //      final int size

        MsgAttachment(BodyPart bodyPart, InputStream s, FileStorageService fileStorageService) {
            for(h in bodyPart.getAllHeaders()) {
                headers.add(new MsgHeader(h.name, h.value))
            }

            contentId = (bodyPart instanceof IMAPBodyPart) ? ((IMAPBodyPart) bodyPart).getContentID() : null

            if('message/rfc822'.equalsIgnoreCase(bodyPart.contentType)){
                ByteArrayOutputStream os = new ByteArrayOutputStream()
                IOUtils.copy(s, os)
                def bytes = os.toByteArray()
                def inMsg = new MimeMessage(root.getSession(), new ByteArrayInputStream(bytes))
                def subject = inMsg.getSubject()

                dmsFile = fileStorageService.write(fixUtf8(bodyPart.fileName?.replaceFirst('msg$', 'eml')) ?: subject+'.eml', bodyPart.contentType, new ByteArrayInputStream(bytes))
            }else {
                dmsFile = fileStorageService.write(fixUtf8(bodyPart.fileName) ?: '', bodyPart.contentType, s)
            }

            description = bodyPart.description
            disposition = bodyPart.disposition
            lineCount = bodyPart.lineCount
            // bodyPart.size is unused as stream size is taken
        }
    }

    class MsgContent{
        final String content
        final String type

        MsgContent(String content, String type) {
            this.content = content
            this.type = type
        }
    }

    final List<MsgAttachment> attachments = []
    final List<MsgContent> contents = []
    final List<InboxMessage> messages = []

    final List<MsgHeader> headers = []

    final String msgId
    final List<String> references = [] // references to previous emails when FW and RE functions are used

    final long size
    final int lineCount

    final String inReplyTo
    final String filename
    final String contentType
    final String description
    final String disposition

    final List<String> contentLanguage

    final List<String> adrFrom
    final List<String> adrReplyTo
    final String subject

    final String adrSender
    final List<String> adrTo
    final List<String> adrCc
    final List<String> adrBcc

    final LocalDateTime sentDate
    final LocalDateTime receivedDate
    final FileStorageService fileStorageService

    final IMAPMessage root

    InboxMessage(IMAPMessage message, FileStorageService fileStorageService) {
        this.root = message
        this.fileStorageService = fileStorageService
        for(h in message.getAllHeaders())headers.add(new MsgHeader(h.name, h.value))

        msgId = message.getMessageID()
        String referenceString = message.getHeader("References")?.inject("") { ret, it -> ret + it } ?: ""
        references = referenceString.findAll(/<[^>]*>/)

        subject = fixUtf8(message.subject)

        adrSender = fixUtf8(message.sender?.toString())
        adrFrom = fixUtf8(message.from)
        adrReplyTo = fixUtf8(message.replyTo)
        adrTo = fixUtf8(message.getRecipients(MimeMessage.RecipientType.TO))
        adrCc = fixUtf8(message.getRecipients(MimeMessage.RecipientType.CC))
        adrBcc = fixUtf8(message.getRecipients(MimeMessage.RecipientType.BCC))

        sentDate = message.sentDate == null ? null : LocalDateTime.ofInstant(message.sentDate.toInstant(), ZoneId.systemDefault() )
        receivedDate = message.receivedDate == null ? null : LocalDateTime.ofInstant(message.receivedDate.toInstant(), ZoneId.systemDefault())

        size = message.sizeLong
        lineCount = message.lineCount
        contentLanguage = (List)(message.contentLanguage == null ? Collections.emptyList() : message.contentLanguage.toList())
        inReplyTo = fixUtf8(message.inReplyTo)

        filename = fixUtf8(message.fileName)
        contentType = message.contentType
        description = message.description
        disposition = message.disposition

        stack.add(message)
        resolve(message.getContent())
        stack.removeLast()

        stack = null
    }

    private List stack = []

    void resolve(Object content){

        if (content instanceof Multipart) {
            Multipart mp = (Multipart)content
            stack.add(mp)
            for (int j = 0; j < mp.getCount(); j++) resolve(mp.getBodyPart(j))
            stack.removeLast()
        } else if (content instanceof BodyPart) {
            BodyPart part = (BodyPart)content
            def disp = part.disposition
            if (disp != null && disp.equalsIgnoreCase(Part.ATTACHMENT)) {
                attachments.add(new MsgAttachment(part, part.getInputStream(),fileStorageService ))
            }else if (disp != null && disp.equalsIgnoreCase(Part.INLINE)) {
                attachments.add(new MsgAttachment(part, part.getInputStream(),fileStorageService ))
            }else {
                stack.add(part)
                resolve(part.content)
                stack.removeLast()
            }
        } else if (content instanceof String) {
            def p = stack.last()
            if(p instanceof Part){
                Part pt = (Part)p
                contents.add(new MsgContent((String)content, pt.contentType))
            }else{
                contents.add(new MsgContent((String)content, null))
            }
        } else if (content instanceof InputStream) {
            def p = stack.last()
            if(p instanceof BodyPart){
                BodyPart pt = (BodyPart)p
                attachments.add(new MsgAttachment(pt, (InputStream)content,fileStorageService ) )
            }else{
                String txt = ((InputStream)content).withCloseable { s ->
                    s.text
                }
                contents.add(new MsgContent(txt, null))
            }
        } else if (content instanceof IMAPNestedMessage) {
            messages.add(new InboxMessage((IMAPNestedMessage)content, fileStorageService))
        }else{
            log.warn('unrecognized '+content+" / "+content.getClass()+' in: '+stack)
        }
    }

    static String fixUtf8(final String s) {
        if (s != null && s.startsWith("=?")) MimeUtility.decodeText(s)
        else  s
    }

    static List<String> fixUtf8(Address[] p){
        if(p == null) return []
        p.toList().collect { r -> fixUtf8(r.toString()) }
    }

}
