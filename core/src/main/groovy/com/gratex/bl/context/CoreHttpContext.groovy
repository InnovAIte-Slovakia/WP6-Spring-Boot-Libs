package com.gratex.bl.context

import com.gratex.bl.interfaces.http.HttpContext
import com.gratex.bl.rql.RqlRequest
import com.gratex.bl.util.Assert
import com.gratex.rqlAntlr.model.ITraverse
import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse

@CompileStatic
class CoreHttpContext implements HttpContext{

    final HttpServletRequest httpServletRequest
    final HttpServletResponse httpServletResponse

    CoreHttpContext(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        Assert.notNull(httpServletRequest)?.message( "HttpServletRequest")
        Assert.notNull(httpServletResponse)?.message( "HttpServletResponse")

        this.httpServletRequest = httpServletRequest
        this.httpServletResponse = httpServletResponse
    }

    @Override
    HttpServletRequest request() {
        return httpServletRequest
    }

    @Override
    HttpServletResponse response() {
        return httpServletResponse
    }

    RqlRequest rqlRequest = null

    @Override
    RqlRequest rqlRequest() {
        if(rqlRequest == null)
            rqlRequest = new RqlRequest(httpServletRequest, httpServletResponse)
        return rqlRequest
    }

    boolean rqlQueryOverride = false
    ITraverse rqlQuery = null

    ITraverse getRqlQuery() {
        if(rqlQueryOverride) return rqlQuery
        return rqlRequest().getTraverse()
    }

    void setRqlQuery(ITraverse rql) {
        rqlQueryOverride = true
        this.rqlQuery = rql
    }
}
