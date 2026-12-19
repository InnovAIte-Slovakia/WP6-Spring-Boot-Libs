package com.gratex.bl.context

import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.dsl.DslReference
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.EntityVersionedRepository
import com.gratex.bl.interfaces.persistence.EnumCacheRepository
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.object.SetModelMode
import com.gratex.bl.util.FastUtils
import com.mongodb.client.model.Projections
import groovy.transform.CompileStatic

import java.time.temporal.Temporal

@CompileStatic
class CoreRuleContext extends CoreEntityContext implements RuleContext {

    class RuleContextValue {
        RuleContextValue(Object value, Object original, DslModelItem meta, String name, JsonSchemaGenerator.SchemaType schemaType, boolean calculated) {
            this.value = value
            this.original = original
            this.meta = meta
            this.name = name
            this.schemaType = schemaType
            this.calculated = calculated
   //         this.additionalProperties = additionalProperties
        }
        Object value
        boolean newValue
        Object original
        DslModelItem meta
        boolean calculated

        String name
        JsonSchemaGenerator.SchemaType schemaType
   //     boolean additionalProperties
        MapExt refEntity
        Object refEntityId
        void setMeta( DslModelItem meta ) { this.meta = meta }
    //    boolean getAdditionalProperties() { return this.additionalProperties }
    }

    List<RuleContextValue> stack = []

    RuleContextValue current
    boolean additionalPropertiesAny
    Map rootPatch
    MapExt rootRequest

    CoreRuleContext () {
    }

    CoreRuleContext (TransactionContext ctx, EntityRepository repository, DslObject model) {
        super.setTransactionContext(ctx)
        super.repository = repository
        super.model = model
    }

    CoreRuleContext (EntityContext ctx ) {
        super.setTransactionContext(ctx.transactionContext)
        repository = ctx.repository
        service = ctx.service
        rootEntity = ctx.rootEntity
        entity = ctx.entityMap
        super.original = ctx.original
        options = ctx.options
        warnings = ctx.warnings
        rootPatch = ctx.patch
        rootRequest = ctx.request
        model = ctx.model
        super.delete = ctx.isDelete()
        // entity level save rules read the running workflow (action, transition), e.g. the sla-bridge event
        // Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
        workflow = ctx.workflow

        setExtensions(ctx.extensions())
    }



    @Override
    MapExt getRequest() {
        return rootRequest
    }

    @Override
    Object getValue() {
        current.value
    }

    @Override
    Map getPatch() {
        //TODO: get local patch value by evluating path, path is stored in this.stack
        return rootPatch
    }


    @Override
    void setValue(Object value) {
        current.newValue = (value!=current.value)
        current.value = value
    }

    @Override
    boolean isNewValue() {
        current.newValue
    }


    @Override
    boolean isCalculated() {
        current.calculated
    }

    @Override
    //TODO: name clash with entity context, interface broken
    Object getOriginalValue() {
        current.original
    }

    @Override
    //TODO: name clash with entity context, interface broken
    MapExt getOriginalValueMap() {
        (MapExt)current.original
    }

    @Override
    MapExt getOriginalEntity() {
        super.original
    }

    MapExt getOriginal() {
        return super.original
    }

    @Override
    Object getParent() {
        parent(1)
    }

    @Override
    Object getOriginalParent() {
        originalParent(1)
    }

    @Override
    MapExt getOriginalParentMap() {
        return (MapExt)getOriginalParent()
    }

    @Override
    String getName() {
        current.name
    }

    @Override
    String getPath() {
        StringBuilder path = new StringBuilder()
        for ( item in stack ) {
            if ( item.name == null)
                continue
            if ( path.length() > 0 && item.name[0] != '[')
                path.append('.')
            path.append(item.name)
        }
        path
    }

    @Override
    String getConditionalPath() {
        StringBuilder path = new StringBuilder()
        for ( item in stack) {
            if (item.name != null) {
                if (path.length() > 0 && item.name[0] != '[')
                    path.append('.')
                path.append(item.name)
            }
            if (item.meta instanceof DslObject && item.meta.asObject().oneOfIdProperty != null) {
                path.append(item.meta.asObject().oneOfIdProperty.enumValues)
            }
        }
        path
    }

    @Override
    Object parent(int levelUp) {
        int level = stack.size() - 1 - levelUp
        if ( level < 0)
            return null
        return stack[level].value
    }

    @Override
    MapExt parentMap(int levelUp) {
        return (MapExt)parent(levelUp)
    }

    @Override
    Object originalParent(int levelUp) {
        int level = stack.size() - 1 - levelUp
        if ( level < 0)
            return null
        return stack[level].original
    }

    @Override
    MapExt originalParentMap(int levelUp) {
        return (MapExt)originalParent(levelUp)
    }

    @Override
    DslModelItem getMeta() {
        return current.meta
    }

    @Override
    JsonSchemaGenerator.SchemaType getSchemaType(){
        return current.schemaType
    }

    @Override
    DslModelItem meta(int levelUp) {
        int level = stack.size() - 1 - levelUp
        if ( level < 0)
            return null
        return stack[level].meta
    }

    @Override
    String name(int levelUp) {
        int level = stack.size() - 1 - levelUp
        if ( level < 0)
            return null
        return stack[level].name
    }

    @Override
    boolean isChanged() {
        return !FastUtils.equal(getValue(),getOriginalValue())
    }


    @Override
    int size() {
        return stack.size()
    }

    void push (Object rec, Object original, DslModelItem meta, String name) {
          /*
         * This method is a hotspot, the elvis version had 2 calls to DefaultTypeTransformation.booleanUnbox(), which is too expensive in this case,
         * the 'if else' version is harder to read but faster
         */
        //String schemaType = map?.schemaType?:current?.schemaType?:'create'
        if ( current != null && current.meta instanceof DslObject && current.meta.asObject().additionalPropertiesAny && meta == null)
            additionalPropertiesAny = true

        JsonSchemaGenerator.SchemaType schemaType
        if(meta!=null && meta.schemaType != null ) {
            schemaType=meta.schemaType
        } else if(current!=null && current.schemaType!=null ) {
            schemaType=current.schemaType
        } else {
            schemaType = JsonSchemaGenerator.SchemaType.create
        }

        boolean calculated = (current == null ? false : current.calculated) || ( meta == null ? false : meta.calculated)
        RuleContextValue value = new RuleContextValue(rec, original, meta, name, schemaType , calculated)

        if ( stack.isEmpty() && rec instanceof MapExt )
            super.entity = rec

        stack.add(value)
        current = value
    }

    void pop () {
        stack.removeLast()
        if ( !stack.isEmpty())
            current = stack.last()
        if (current.meta != null )
            additionalPropertiesAny = false
    }

    @Override
    boolean isDelete() {
        return super.delete
    }

    @Override
    boolean isRead() {
        return false
    }

    @Override
    void error( String reason ) {
        if ( errors == null)
            errors = new ArrayList<>()

        Object val = current.value
        String instance
        //only simple values can be serialized
        if ( val instanceof Map || val instanceof List ) {
            instance = "instanceof: ${val.class.simpleName}"
        } else
            instance = val.toString()

        Map m = [ message : reason, path : path , value : instance ]
        errors.add(m)
    }

    @Override
    void warning( String reason , Map hints ) {
        if ( hints == null)
            hints = [:]

        hints.path = path
 //       hints.value = current.value
        super.warning(reason,hints)
    }

    @Override
    String getRefEntityId() {
        if ( current.refEntityId == null) {
            loadRefEntity(true)
        }
        return current.refEntityId
    }

    @Override
    MapExt getRefEntity() {
        if ( current.refEntity == null) {
            if ( current.refEntityId != null ) {
                current.refEntity = meta.asProperty().ref.repository.getByEntityId(current.refEntityId)
            } else
                loadRefEntity(false)
        }
        return current.refEntity
    }

/*

    @Override
    <T> T safeCall ( def closure , String closureName ){
        try {
            if ( closure instanceof Function)
                return (T)closure.apply(this)

            Assert.isTrue(closure instanceof Closure)?.message( "Rule name: $closureName must be of type Closure, path: ${this.getPath()}")
            return ((Closure<T>)closure)?.call(this)
        } catch ( Exception e) {
            throw new RuntimeException( "Rule name: $closureName thrown exception on path: ${this.getPath()}", e )
        }
    }
*/

    MapExt getByEntityId(EntityRepository repo, Object val, DslReference ref, boolean onlyId) {
        if ( val == null )
            return null

        repo.findByEntityId(val)
                .validityFilter(!ref.allowDeleted)
                .projection(onlyId? Projections.include(repo.entityIdField()) : null).first()
    }

    @Override
    MapExt safeCallSelectEntity(DslReference ref) {
        MapExt baseEntity
        try {
            Map result = ref.selectEntity.apply(this)
            if ( result instanceof MapExt )
                baseEntity = result
            else if ( result != null ) {
                baseEntity = MapExt.create( ref.selectModel, result , SetModelMode.remove, null)
            }
        } catch (Exception e) {
            throw new RuntimeException("Rule ref.selectEntity thrown exception on path: ${this.getPath()}", e)
        }

        return baseEntity
    }

    @Override
    Temporal safeCallValidOn(DslReference ref) {
        Temporal baseValidOn
        try {
            baseValidOn = ref.validOn.apply(this)
        } catch (Exception e) {
            throw new RuntimeException("Rule ref.baseValidOn thrown exception on path: ${this.getPath()}", e)
        }
        return baseValidOn
    }

    void loadRefEntity(boolean onlyId) {
        if (value == null)
            return
        DslReference ref
        Object val
        if (meta instanceof DslProperty) {
            ref = meta.asProperty().ref
            val = value
        } else if (meta instanceof DslObject) {
            ref = meta.asObject().additionalPropertiesRef
            val = name
        }

        if (ref == null || val == null)
            return

        ListExt<? extends MapExt>data = ref.data
        if (ref.selectEntity != null) {
            if ( entity.is(stack.first().value ))
            //entity is returned from rule
                current.refEntity = safeCallSelectEntity(ref)
            else
                current.refEntityId = value  // skip check if entity is not complete ( it is the patch )
        } else if (ref.repository != null) {
            // case rule returns entity id to ref repo and optional path to entity is applied
            EntityRepository repo = ref.repository
            if ( repo instanceof EntityVersionedRepository && ref.validOn != null) {
                EntityVersionedRepository versionedRepository = (EntityVersionedRepository)repo
                Temporal validOn =  safeCallValidOn(ref)
                if ( validOn != null ) {
                    if (repo instanceof EnumCacheRepository || !onlyId)
                        current.refEntity = versionedRepository.findEntityByGroupId(value, validOn, ref)
                    else
                        current.refEntityId = versionedRepository.findEntityIdByGroupId(value, validOn,ref)
                }
            } else {
                // regular case
                if (repo instanceof EnumCacheRepository)
                    onlyId = false

                MapExt baseEntity = getByEntityId(repo, value, ref, onlyId)

                if (onlyId && baseEntity != null)
                    current.refEntityId = repo.entityId(baseEntity)
                else
                    current.refEntity = baseEntity
            }
        } else if (data != null) {
            current.refEntity = data.lookupId(val)
        }


        if (current.refEntityId == null && current.refEntity != null) {
            current.refEntityId = current.refEntity.getUniqueId()
        }
    }
}
