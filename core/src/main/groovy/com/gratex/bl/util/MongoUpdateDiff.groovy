package com.gratex.bl.util


import com.mongodb.client.model.UpdateOptions
import groovy.transform.CompileStatic
import org.bson.Document

@CompileStatic
class MongoUpdateDiff {

    def static protected addClause ( Document clause , def value, Stack stack ) {
        String path = stack.join('.')
        clause.append(path, value )
    }

    static protected Document getClause (  Document clause , Stack stack ) {
        String path = stack.join('.')
        (Document )clause.get(path)
    }

    static Document create (def diff, def historyItem, UpdateOptions options) {
        Document updateClause = new Document()
        Document setClause = new Document()
        Document unsetClause = new Document()
        Document pushClause = new Document()
        ArrayList arrayFilters = new ArrayList()
        Document pullClause = new Document()
        def stack = new Stack()
        if (historyItem) {
            stack.add('_history')
            addClause(pushClause, historyItem, stack)
            stack.removeLast()
        }
        create ( setClause, unsetClause, pushClause, pullClause, arrayFilters, diff, stack )
        if ( setClause )
            updateClause.append('$set', setClause)
        if ( unsetClause )
            updateClause.append('$unset', unsetClause)
        if ( pushClause )
            updateClause.append('$push', pushClause)
        if ( pullClause )
            updateClause.append('$pull', pullClause)

        options.arrayFilters( arrayFilters)
        return updateClause

    }

    static Document relative ( String operation , def diff ) {
        Document updateClause = new Document()
        Document setClause = new Document()
        def stack = new Stack()

        create ( setClause, null, null, null, null, diff, stack )
        if ( setClause )
            updateClause.append('$' + operation, setClause)
        return updateClause

    }

    def static protected create ( Document setClause , Document unsetClause ,Document pushClause , Document pullClause , ArrayList arrayFilters, def diff, Stack stack  ) {
        if ( diff instanceof Map ) {
            Map map = (Map)diff
            map.each {
                def k,v ->
                    stack.add(k)
                    create(setClause, unsetClause, pushClause, pullClause, arrayFilters, v, stack)
                    stack.removeLast()
            }

        } else if ( diff instanceof Collection) {
            Collection col = (Collection)diff
            if ( col ) {
                def first = col.first()
                if ( first instanceof Map && ((Map)first)._action) {
                    col.each {
                        Map map = (Map)it
                        switch ( map._action ) {
                            case 'delete':
                                Document removeClause = getClause(pullClause, stack)
                                if ( removeClause) {
                                    List orClause = (List)removeClause.get('$or')
                                    orClause.add(map._keys)
                                }
                                else {
                                    addClause (pullClause, new Document('$or' , [ map._keys ] ) , stack)
                                }
                                break
                            case 'update':
                                map.remove('_action')
                                Map keys = (Map)map.remove('_keys')
                                String filterName = "\$[f${arrayFilters.size()}]"
                                stack.add(filterName)
                                Document filter = new Document()
                                keys.each { k, v ->
                                    filter.append ( "f${arrayFilters.size()}.${k}" , v)
                                }
                                arrayFilters.add ( filter )
                                create(setClause, unsetClause, pushClause, pullClause, arrayFilters, map, stack)
                                stack.removeLast()
                                break
                            case  'create':
                                //case create
                                map.remove('_action')
                                Document createClause = getClause(pushClause, stack)
                                if ( createClause ) {
                                    List eachClause = (List)createClause.get('$each')
                                    eachClause.add(map)
                                } else {
                                    addClause(pushClause, new Document('$each', [map]), stack)
                                }
                                break
                            default:
                                throw new RuntimeException ( 'Unknown action')
                        }
                    }
                } else {
                    col?addClause ( setClause, col, stack):addClause ( unsetClause, col, stack)
                }
            }
        } else {
            diff!==ObjectTraverse.ReturnValue.REMOVE?addClause ( setClause, diff, stack):addClause ( unsetClause, true, stack)
        }
    }
}
