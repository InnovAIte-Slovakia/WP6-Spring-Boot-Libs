// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

/**
 * Generates monotonically increasing sequence values, optionally formatted.
 *
 * <p>Used by repositories to produce business identifiers and by bulk processors to allocate
 * ranges of sequence numbers.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface SequenceService {

    /**
     * create new sequence number
     * @param name sequence name
     * @return new sequence value as number
     */
    Long getNextSequence(String name);

    /**
     * create new sequence number and format
     * @param name sequence name
     * @param formatString standard format string for new sequence number e.g. 'PREF-%06d'
     * @return formatted string with sequence number
     */
    String getNextSequence(String name, String formatString);

    /**
     * allocates given amount of next sequence numbers
     * @param name sequence name
     * @param size amount of allocated numbers
     * @return next sequence value in the allocated range
     */
    Long allocateNextRange(String name, int size);
}
