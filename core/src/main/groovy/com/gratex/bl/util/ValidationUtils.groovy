package com.gratex.bl.util

import com.gratex.bl.context.CoreRuleContext
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.dsl.DslReference
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ValidationExceptions
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic

import java.text.MessageFormat
import java.util.concurrent.Callable

@CompileStatic
class ValidationUtils {

    static void validateAdditionalPropertyEnum(RuleContext rctx, DslReference ref, boolean isInput) {
        Object oldVal = rctx.value
        rctx.value = rctx.name
        validateEnum(rctx,ref,isInput)
        rctx.value = oldVal
    }

    static Object withEnumValidationInProgress(TransactionContext tctx, Callable<Object> closure) {
        try {
            tctx.set('enumValidationInProgress', true)
            return closure.call()
        } finally {
            tctx.set('enumValidationInProgress', false)
        }
    }


    static void validateEnum(RuleContext rctx, DslReference ref, boolean isInput) {
        if ( rctx.value == null)
            return

        if (ref == null || !ref.checkConstraint || !rctx.transactionContext.isValidateMode())
            return

        if (ref.checkConstraintDiff && rctx.value.equals(rctx.originalValue ))
            return

        withEnumValidationInProgress(rctx.transactionContext, () -> {

            EntityRepository repo = ref.repository
            boolean refFound
            String refEntityId
            MapExt refEntity

            if ( ref.predicates==null && ref.filter == null &&
                    repo?.filter==null ) {
                refEntityId = rctx.refEntityId
                refFound = refEntityId != null
            } else {
                refEntity = rctx.refEntity
                refFound = refEntity != null
            }
            //TODO: optimize with required projection fields

            String falsePredicate

            if (refFound && ref.predicates != null ) {
                falsePredicate = RuleUtils.applyPredicates(rctx, ref.predicates)
                if (falsePredicate!=null)
                    refFound = false
            }

            if (!refFound) {
                LocalizedString errorMessage = ref.errorMessage
                String emsg = errorMessage != null?
                    errorMessage.toString():
                        ValidationExceptions.REFERENCE_NOT_FOUND.message

                throw new FrameworkException( ValidationExceptions.REFERENTIAL_INTEGRITY_ERROR,
                        [
                                ruleContext: isInput ? 'input' : 'save',
                                path : rctx.path,
                                entityId: rctx.entityId,
                                predicate: falsePredicate,
                                repository: repo ? repo.getName() : rctx.name + '.data'
                        ],null,
                        MessageFormat.format(emsg, rctx.meta.propertyId , rctx.value, rctx.entityId, rctx.path ))
            }

        })
    }

    static void validateByModel(Map data, DslObject model,  EntityContext context, boolean validateRequiredProperties ) {

        List<String> reasons = null
        ObjectTraverse validateTraverse = new ObjectTraverse(model).closure( rctx -> {
            DslModelItem meta = rctx.meta
            if (meta == null && rctx.name != '_delete' && !rctx.additionalPropertiesAny) {
                if ( reasons == null )
                    reasons = []
                reasons << (new FrameworkException(ValidationExceptions.MODEL_UNWANTED_PROPERTY_ERROR, null, rctx.name, rctx.path)).getLocalizedMessage().toString()
            }

            if ( meta?.additionalPropertiesRef != null )
                validateAdditionalPropertyEnum (rctx, meta.additionalPropertiesRef ,true)
            if ( meta instanceof DslProperty)
                validateEnum(rctx, meta.ref, true)
            if ( validateRequiredProperties)
                validateRequired( rctx, context.repository, true)
            return null
        })

        validateTraverse.repository = context.repository
        validateTraverse.apply(context.transactionContext, data, context.entityMap)

        if (reasons!=null)
            throw new FrameworkException(ValidationExceptions.MODEL_VALIDATION_ERROR, [
                            reasons: reasons,
                            repository: context.repository.name,
                            entityId: context.entityId
                ],null)
    }

    static void validateRequired(RuleContext rctx, EntityRepository repository, boolean ignoreCalculated) {
        //do not validate for batch processes
        if ( !rctx.transactionContext.isValidateMode())
            return

        DslModelItem meta = rctx.meta

        if (meta == null || rctx.schemaType == JsonSchemaGenerator.SchemaType.update)
            return

        if (meta instanceof DslObject && !meta.additionalPropertiesAny) {
            Map map = (Map)rctx.value

            Map<String, DslModelItem> properties = meta.objectProperties
            if (properties == null)
                return

            for (e in properties) {
                String name = e.key
                DslModelItem prop = e.value

                if ( ( prop.calculated || rctx.isCalculated() ) && ignoreCalculated)
                    continue

                if (!prop.persistent)
                    continue

                if (prop.schemaType == JsonSchemaGenerator.SchemaType.update)
                    continue

                if (rctx.schemaType == JsonSchemaGenerator.SchemaType.create && prop.revisionId)
                    continue

                if ( prop instanceof DslProperty && (prop.parentId || prop.generated ))
                    continue

                boolean propRequired = prop.required || ( rctx.transactionContext.isSaveMode() && prop instanceof DslProperty && prop.dbRequired)

                def value = map[name]
                boolean isNullOrEmpty = value == null || (value instanceof String && ((String) value).isEmpty())

                if (propRequired && isNullOrEmpty) {

                    boolean throwRequired = true
                    //special case when entity is selected with projection for data transfer optimization
                    if (rctx.options != null && rctx.options.isProjection() && rctx.original[name] == null)
                        throwRequired = false

                    if (throwRequired)
                        throw new FrameworkException(ValidationExceptions.MODEL_REQUIRED_PROPERTY_ERROR, repository ? [
                                ruleContext: ignoreCalculated ? 'input ' : 'save',
                                repository : repository.name,
                                entityId   : repository.entityId((MapExt)rctx.entity),
                                entity     : map] : null, null, name, rctx.path)
                }
            }
        }

    }

    protected static void throwDuplicateExc (def keys, CoreRuleContext rctx, boolean isInput ) {
        throw new FrameworkException(ValidationExceptions.MODEL_DUPLICATE_ITEM_ERROR, rctx.repository ? [
                ruleContext:isInput?'input':'save',
                repository: rctx.repository.name,
                entityId: rctx.repository.entityId((MapExt)rctx.entity)
        ] : null , null , keys?.toString(), rctx.path)
    }

  /*  static void validateUniqueItemId(CoreRuleContext rctx, boolean isInput) {
        Map meta = (Map) rctx.meta
        if (meta == null)
            return

        if (meta.type == 'array' && rctx.value instanceof List) {
            List list = (List)rctx.value
            if ( list.size() <= 1 || meta.uniqueItems == false)
                return

            Map metaMap = (Map)meta
            def items = metaMap?.get('items')
            def itemsType = items instanceof List?items:((Map)items)?.type

            Set existing = new HashSet()
            list.each{ def row->
                if ( row instanceof Map) {
                    Map map = (Map)row
                    Map typeMap = itemsType instanceof List?MapUtils.findOneOf(map,itemsType):(Map)items
                    Map keys = MapUtils.objectKeys(map, typeMap ) {rctx.path}

                    if ( !existing.add(keys) ) {
                        throwDuplicateExc( keys, rctx, isInput)
                    }

                } else {
                    if (  !existing.add ( row ) ) {
                        throwDuplicateExc( row, rctx, isInput)

                    }

                }

            }

        }
    }*/

}
