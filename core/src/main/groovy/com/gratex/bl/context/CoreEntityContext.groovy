package com.gratex.bl.context

import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ValidationExceptions
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.EntityOptions
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.events.Event
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.interfaces.service.FindOptions
import com.gratex.bl.interfaces.service.GetOptions
import com.gratex.bl.interfaces.workflow.WorkflowInstance
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.type.LocalizedString
import com.gratex.bl.util.FastUtils
import groovy.transform.CompileStatic
import org.bson.types.ObjectId

@CompileStatic
abstract class CoreEntityContext extends CoreExecutionContext implements EntityContext{

    MapExt entity

    Object entityId

    String subEntityProperty

    MapExt original

    EntityOptions options

    MapExt rootEntity

    EntityRepository repository

    EntityService service

    boolean delete

    DslObject model

    boolean subEntityMode

    boolean dismissSave

    WorkflowInstance workflow

    @Override
    MapExt getRequest() {
        return null
    }

    @Override
    boolean isEmptyRequest() {
        return getRequest() == null || getRequest().isEmpty() ||
                ( getRequest().size() == 1 && getRequest().containsKey('_revision'))
    }

    Object getValue() {
        return entity
    }

    Object getOriginalValue() {
        return original
    }

    MapExt getValueMap() {
        return (MapExt)getValue()
    }

    MapExt getOriginalValueMap() {
        return (MapExt)getOriginalValue()
    }
    
    @Override
    MapExt getParentMap() {
        return (MapExt)getParent()
    }

    String getPath() {
        return null
    }

    @Override
    boolean isNew() {
        return repository==null?false:repository.isNew(entity, transactionContext)
    }

    @Override
    boolean isUpdate() {
        return !isNew()
    }

    @Override
    boolean isFind() {
        return options instanceof FindOptions
    }

    @Override
    boolean isRead() {
        return options instanceof GetOptions
    }

    @Override
    MapExt addEvent(Event event){
        repository.addEvent(entity, event, transactionContext)
    }

    @Override
    ListExt<MapExt>events(TransactionContext tctx) {
        repository.events(entity,tctx)
    }

    @Override
    MapExt getEvent (ObjectId eventId , TransactionContext tctx) {
        repository.getEvent(entity, eventId, tctx)
    }

    @Override
    boolean removeEvent ( ObjectId eventId , TransactionContext tctx) {
        repository.removeEvent(entity, eventId, tctx)

    }

    @Override
    DslModelItem getMeta() {
        return entity.getModel()
    }

    @Override
    void processEvents() {

    }

    @Override
    void clearAndProcessEvents() {

    }

    void dismissSave() {
        dismissSave = true
    }

    @Override
    boolean isChanged(String ... propertyNames) {
        isChanged(Arrays.asList(propertyNames))
    }

    @Override
    boolean isChanged(Collection<String> propertyNames) {
        Object val = getValue()
        if ( val instanceof MapExt ) {

            MapExt mapExt = (MapExt)val
            MapExt orig = originalValueMap

            for ( propertyName in propertyNames ) {
                Object valMap = mapExt[propertyName]
                Object valOrig = orig!=null?orig[propertyName]:null
                if ( !FastUtils.equal(valMap, valOrig))
                    return true
            }
        }

        return false

    }


    @Override
    void assertChanged(String ... propertyNames) {
        if ( isChanged( propertyNames )) {
            throw new FrameworkException(ValidationExceptions.INVALID_ARGUMENT , null, "Properties are read only: $propertyNames")
        }

    }

    @Override
    boolean isEmpty(Collection<String> propertyNames) {
        Object val = getValue()
        if ( val instanceof MapExt ) {
            MapExt mapExt = (MapExt)val
            for ( propertyName in propertyNames ) {
                Object valMap = mapExt[propertyName]
                 if ( valMap == null )
                    return true
            }
        }

        return false

    }

    @Override
    void assertRequired(Collection<String> propertyNames) {
        assertRequiredInternal(propertyNames)
    }

    @Override
    void assertRequired(String ... propertyNames) {
        if (propertyNames == null)
            return
        assertRequiredInternal(Arrays.asList(propertyNames))
    }

    private void assertRequiredInternal(Collection<String> propertyNames) {
        if (propertyNames == null)
            return

        Collection<String> empty = propertyNames.findAll ( prop -> isEmpty([prop]))
        if ( !empty.isEmpty() ) {
            List<String> emptyLabels = []
            if ( getValue() instanceof MapExt ) {
                MapExt valueMap = getValueMap()
                DslObject mdl = valueMap.getModel()
                if ( mdl != null ) {
                    // try find all persistent:false props. If there are some, eval readRules and evaluate again

                    if ( valueMap.is(this.entityMap) ) {
                        String nonPersistentProperty = empty.find(prop -> {
                            DslModelItem item = mdl.path(prop)
                            return item != null && !item.persistent
                        })

                        if (nonPersistentProperty != null) {
                            this.repository.applyReadRules(valueMap, new GetOptions(), transactionContext)
                            empty = propertyNames.findAll ( prop -> isEmpty([prop]))
                        }
                        if ( empty.isEmpty())
                            return
                    }

                    // Avoid closure-captured Object by using strongly-typed locals
                    for (String prop : empty) {
                        DslModelItem item = mdl.path(prop)
                        LocalizedString nm = item != null ? item.name : null
                        emptyLabels.add(nm != null ? nm.toString() : prop)
                    }
                }

            }
            Map hints = [
                    requiredProperties: emptyLabels
            ]

            throw new FrameworkException(ValidationExceptions.REQUIRED_ARGUMENT , hints , null, empty)
        }
    }
}
