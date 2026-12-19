package com.gratex.bl.rql

import com.gratex.bl.rql.mongo.Rql2Mongo
import com.gratex.rqlAntlr.model.ITraverse
import com.gratex.rqlAntlr.model.Perdicate
import com.gratex.rqlAntlr.model.Type
import com.gratex.rqlAntlr.xpath.XType
import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.junit.jupiter.api.Test

@CompileStatic
class RangeTest {

    @Test
    void test00(){
        def req = org.mockito.Mockito.mock(HttpServletRequest)
        org.mockito.Mockito.when(req.getQueryString()).thenReturn('eq(a,1)')

        //HttpServletRequest req
        HttpServletResponse res = null

        RqlRequest rqlRequest = new RqlRequest(req, res)
        Rql2Mongo rql2Mongo = Rql2Mongo.call(rqlRequest)

        def filter = rql2Mongo.getFilter()
        assert filter.getAt('a') == '1'
    }

    @Test
    void test01(){
        def req = org.mockito.Mockito.mock(HttpServletRequest)
        org.mockito.Mockito.when(req.getQueryString()).thenReturn('limit(10,30)')

        def r = new RqlRequest(req, null)
        def m = Rql2Mongo.call(r)

        assert m.getSkip() == 30
        assert m.getLimit(-1) == 10
    }

    @Test
    void test02(){
        def req = org.mockito.Mockito.mock(HttpServletRequest)

        // Range:items=0-14
        org.mockito.Mockito.when(req.getHeader('Range')).thenReturn('items=0-14')

        def r = new RqlRequest(req, null)
        def m = Rql2Mongo.call(r)

        assert m.getSkip() == 0
        assert m.getLimit(-1) == 15
    }

    @Test
    void test03(){
        def req = org.mockito.Mockito.mock(HttpServletRequest)

        org.mockito.Mockito.when(req.getHeader('Range')).thenReturn('items=15-29')

        def r = new RqlRequest(req, null)
        def m = Rql2Mongo.call(r)

        assert m.getSkip() == 15
        assert m.getLimit(-1) == 15
    }

    static ITraverse toTraverse(String q){
        def req = org.mockito.Mockito.mock(HttpServletRequest)
        org.mockito.Mockito.when(req.getQueryString()).thenReturn(q)
        new RqlRequest(req, null).traverse
    }

    @Test
    void test04(){
        def hasSelect = new Perdicate(true){
            @Override
            protected boolean doAccept() {
                return forType(Type.select) || forType(XType.xSelect)
            }
        }

        assert hasSelect.filterAll(toTraverse('select(a)')) != null
        assert hasSelect.filterAll(toTraverse('select(a)&c=x')) != null

        assert hasSelect.filterAll(toTraverse('a=b')) == null
        assert hasSelect.filterAll(toTraverse('a=b&c=x')) == null
    }

}
