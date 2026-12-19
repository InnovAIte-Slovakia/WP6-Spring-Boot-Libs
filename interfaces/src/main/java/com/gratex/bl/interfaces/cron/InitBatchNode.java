// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.cron;

/**
 * Lifecycle hook for initializing and destroying a batch processing node.
 *
 * <p>Implementations set up resources such as connections or thread pools in
 * {@link #initBatchNode} and release them in {@link #destroyBatchNode}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface InitBatchNode {

    /**
     * Initializes the batch node, allocating resources needed for processing.
     */
    void initBatchNode();

    /**
     * Destroys the batch node, releasing any allocated resources.
     */
    void destroyBatchNode();
}
