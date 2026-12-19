// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.http;

import com.gratex.bl.rql.RqlRequest;
import com.gratex.rqlAntlr.model.ITraverse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Per-call HTTP context carrying the servlet request, response and the parsed RQL query of the current call.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface HttpContext {

    /**
     * Returns the underlying servlet request.
     *
     * @return the servlet request, never {@code null}
     */
    HttpServletRequest request();

    /**
     * Returns the underlying servlet response.
     *
     * @return the servlet response, never {@code null}
     */
    HttpServletResponse response();

    /**
     * Lazily builds and returns the RQL request helper from the servlet request and response.
     *
     * @return RQL request, never {@code null}
     */
    RqlRequest rqlRequest();

    /**
     * Returns the parsed RQL query, preferring an explicit override set via {@link #setRqlQuery(ITraverse)}.
     *
     * @return the RQL query traversal
     */
    ITraverse getRqlQuery();

    /**
     * Overrides the RQL query for the current call.
     *
     * @param t the RQL query traversal to use instead of the one parsed from the request
     */
    void setRqlQuery(ITraverse t);
}
