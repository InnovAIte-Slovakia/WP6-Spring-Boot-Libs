// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.service;

import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.rqlAntlr.model.ITraverse;

/**
 * Validates RQL queries executed against the database layer before they are applied.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface RqlValidator {

    /**
     * Validates the RQL query that will be executed on the database, failing the call when the query is not allowed.
     *
     * @param rqlQuery the parsed RQL query to validate
     * @param options  find options carrying the RQL configuration
     * @param ctx      transaction context of the call
     */
    void validate(ITraverse rqlQuery, FindOptions options, TransactionContext ctx);
}
