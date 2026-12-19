// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.dms.fs;

/**
 * Unchecked exception raised by the file-system document store when a requested document is in an
 * unusable state, for example when it has already been marked as deleted.
 */
public class FsException extends RuntimeException {

    /**
     * Creates the exception with a human-readable description of the violated document store state.
     *
     * @param message detail message describing why the document operation failed
     */
    public FsException(String message) {
        super(message);
    }
}
