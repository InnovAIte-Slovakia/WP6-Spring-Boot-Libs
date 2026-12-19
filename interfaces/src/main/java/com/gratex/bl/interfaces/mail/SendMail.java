// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.mail;

import java.util.List;

/**
 * Fluent builder for an outbound email.
 *
 * <p>Created via {@link MailService#newMail}. Recipients, subject, text/html body, attachments
 * and retry count are configured before sending.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface SendMail {

    String getFrom();

    /**
     * @param fr sender address
     * @return this builder
     */
    SendMail from(String fr);

    List<String> getTo();

    /**
     * @param to recipient address
     * @return this builder
     */
    SendMail to(String to);

    List<String> getCc();

    /**
     * @param cc cc address
     * @return this builder
     */
    SendMail cc(String cc);

    List<String> getBcc();

    /**
     * @param bcc bcc address
     * @return this builder
     */
    SendMail bcc(String bcc);

    String getSubject();

    /**
     * @param s subject text
     * @return this builder
     */
    SendMail subject(String s);

    String getText();

    /**
     * @param txt plain-text body
     * @return this builder
     */
    SendMail text(String txt);

    String getHtml();

    /**
     * @param html HTML body
     * @return this builder
     */
    SendMail html(String html);

    /**
     * @param date sent date as a string
     * @return this builder
     */
    SendMail date(String date);

    /**
     * @return identifiers of attached DMS documents
     */
    List<String> getAttachments();

    /**
     * Adds a DMS document as an attachment.
     *
     * @param attachmentId DMS document identifier
     * @return this builder
     */
    SendMail attachment(String attachmentId);

    /**
     * Uses a DMS document as the plain-text body of the email.
     *
     * @param attachmentId DMS document identifier
     * @return this builder
     */
    SendMail textFromDms(String attachmentId);

    /**
     * Uses a DMS document as the HTML body of the email.
     *
     * @param attachmentId DMS document identifier
     * @return this builder
     */
    SendMail htmlFromDms(String attachmentId);

    /**
     * @param count maximum number of delivery retries
     * @return this builder
     */
    SendMail retryCount(int count);

    /**
     * @return maximum number of delivery retries
     */
    int getRetryCount();
}
