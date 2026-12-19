// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.mail;

import com.gratex.bl.interfaces.EntityContext;

import java.util.Map;
import java.util.Set;

/**
 * Service for sending emails and managing inbox readers.
 *
 * <p>Two send paths are available: {@link #send(SendMail, EntityContext)} persists the mail as
 * an entity event for guaranteed delivery with retry, while {@link #send(SendMail)} sends
 * directly to the mail API without retry.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface MailService {

    /**
     * @return a fresh mail builder instance
     */
    SendMail newMail();

    /**
     * Sends a message with guaranteed delivery using an event on the entity.
     *
     * @param mail mail to send
     * @param ctx  entity context used to queue the mail event
     */
    void send(SendMail mail, EntityContext ctx);

    /**
     * Sends a basic message directly to the mail API.
     *
     * <p>No retry mechanism takes place.</p>
     *
     * @param mail mail to send
     */
    void send(SendMail mail);

    /**
     * Builds the underlying mail message object.
     *
     * @param mail mail to convert
     * @return the message object
     */
    Object getMessage(SendMail mail);

    /**
     * @param connectionName inbox reader connection name
     * @return runnable that polls the inbox, or {@code null} if not registered
     */
    Runnable getInboxReader(String connectionName);

    /**
     * Registers a new inbox reader with the given connection properties.
     *
     * @param connectionName connection name
     * @param properties     mail server properties
     * @return runnable that polls the inbox
     */
    Runnable addInboxReader(String connectionName, Map<String, Object> properties);

    /**
     * Removes the inbox reader with the given connection name.
     *
     * @param connectionName connection name
     * @return runnable that stops the reader, or {@code null} if not registered
     */
    Runnable removeInboxReader(String connectionName);

    /**
     * Removes all registered inbox readers.
     */
    void removeAllInboxReaders();

    /**
     * @return names of all registered inbox readers
     */
    Set<String> getInboxReaderNames();
}
