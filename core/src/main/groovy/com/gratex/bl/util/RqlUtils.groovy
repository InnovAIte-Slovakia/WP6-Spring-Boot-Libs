package com.gratex.bl.util


import com.gratex.rqlAntlr.model.*
import groovy.transform.CompileStatic

@CompileStatic
class RqlUtils {
    ITraverse traverse

    RqlUtils(ITraverse traverse) {
        this.traverse = traverse
    }

    static from( ITraverse traverse) {
        return new RqlUtils(traverse)
    }

    ITraverse get() { return traverse }

    /**
     * Removal of all occurrences in rql
     * @param attr attribute name in rql
     * @param op operator name in rql
     * @return
     */
    RqlUtils remove (String attr, String op) {
        traverse = new Perdicate(true){
            @Override
            protected boolean doAccept() {
                return forAttrName(attr) && forType(op)
            }
        }.filterAll(traverse)
        return this
    }

    /**
     * Make replacement by calling JavaRql builder
     * e.g.
     * JavaRql.in("userRole", ['123']).build()
     * @param attr attribute name in rql
     * @param op operator name in rql
     * @param replacement rql part to be injected
     * @return
     */
    RqlUtils replace (String attr, String op, ITraverse replacement) {
        traverse = new Perdicate(true){
            @Override
            protected boolean doAccept() {
                return forAttrName(attr) && forType(op)
            }
        }.replace(traverse, replacement)

        return this
    }

    /**
     * Removal with default operator eq
     * @param attr attribute name in rql
     * @return
     */
    RqlUtils remove (String attr) {
        traverse = new Perdicate(true){
            @Override
            protected boolean doAccept() {
                return forAttrName(attr) && forType('eq')
            }
        }.filterAll(traverse)
        return this
    }

    /**
     * Make replacement by calling JavaRql builder with default operator eq
     * e.g.
     * JavaRql.in("userRole", ['123']).build()
     * @param attr attribute name in rql
     * @param replacement rql part to be injected
     * @return
     */
    RqlUtils replace (String attr, ITraverse replacement) {
        traverse = new Perdicate(true){
            @Override
            protected boolean doAccept() {
                return forAttrName(attr) && forType('eq')
            }
        }.replace(traverse, replacement)

        return this
    }

    def valueOf(String name, String op = 'eq') {
        if (traverse == null) {
            return null
        }

        List<ITraverse> fnds = traverse.lookup(new Perdicate() {
            @Override
            protected boolean doAccept() {
                return forType(op) && forAttrName(name)
            }
        })

        if (fnds.isEmpty()) {
            return null
        }

        IValue value = null

        if (fnds.get(0) instanceof ICallOperator) {
            ICallOperator tp = (ICallOperator) fnds.get(0)

            if (tp.getArguments().size() < 2) {
                return null
            }

            IArgument arg = tp.getArguments().get(1)
            if (arg instanceof IValue) {
                value = (IValue)arg
            }
        }

        if (fnds.get(0) instanceof IComparison) {
            IComparison tp = (IComparison) fnds.get(0)
            value = tp.value
        }

        if(value instanceof ITypedValue){
            return Perdicate.valueOf((ITypedValue)value)
        }

        if(value instanceof IArrayValue){
            return Perdicate.valueOf((IArrayValue)value)
        }

        return null
    }



}
