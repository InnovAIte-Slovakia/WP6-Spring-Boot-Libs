package com.gratex.bl.dsl

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.EntityVersionedRepository
import com.gratex.bl.interfaces.persistence.EnumCacheRepository
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.type.LocalizedString
import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic
import org.bson.conversions.Bson
import org.springframework.util.Assert

import java.time.temporal.Temporal
import java.util.function.Function
import java.util.function.Predicate
import java.util.function.Supplier

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Object type. Object contains named properties
 */
@CompileStatic
class DslReference extends DslBase {
    static DslObject simpleEnumModel = object([
            code: string().itemId().entityId(),
            name: string().localized().resolve()
    ]).additionalProperties(true)

    static DslArray simpleArrayModel = array(simpleEnumModel)

    static {
        simpleArrayModel.build()
    }
    EntityRepository repository
    String repositoryName

  //  boolean repositoryVersioned
 //   boolean repositoryCached
    String entityIdField
    String versionGroupIdField

    boolean checkConstraint = true
    boolean checkConstraintDiff = true

    String constraintProperty
    boolean cascadeDelete
    ListExt<? extends MapExt> data
    boolean constData
    List<String> resolve
    boolean overrideResolve
    Map<String,DslModelItem> resolvedProperties

    Map<String, Pair<DslFunction, Predicate<RuleContext>>> predicates
  //  String selectPath
    Function<RuleContext, Temporal> validOn
    Function<Temporal, Bson> filterByValidOn
    Supplier<Bson> filter
    Supplier<Bson> projection

    Function<RuleContext, Map> selectEntity
    DslObject selectModel

    boolean allowDeleted
    LocalizedString errorMessage


    boolean isRepositoryVersioned() {
        return getRepository() instanceof EntityVersionedRepository
    }

    boolean isRepositoryCached() {
        return getRepository() instanceof EnumCacheRepository
    }

    String getEntityIdField() {
        if (this.entityIdField == null) {
            synchronized (this) {
                if ( selectModel != null ) {
                    this.entityIdField = selectModel.entityIdProperty?selectModel.entityIdProperty.propertyId:selectModel.itemIdProperties?.first()?.propertyId
                } else if (getRepository() == null)
                    this.entityIdField = 'code'
                else {
                    this.entityIdField = getRepository().entityIdField()
                }
            }
        }
        return this.entityIdField
    }

    String getVersionGroupIdField() {
        if ( this.isRepositoryVersioned() && this.versionGroupIdField == null) {
            synchronized (this) {
                this.versionGroupIdField = ((EntityVersionedRepository) getRepository() ).versionGroupIdField()
            }
        }
        return this.versionGroupIdField
    }

    DslReference repository(EntityRepository value) {
        this.repository = value
        return this
    }

    DslReference repository(String value) {
        this.repositoryName = value
        return this
    }

    DslReference data(List<Map> value, boolean constData = true, DslObject model=null) {
        Assert.notNull(value,"Param value is null")
        this.constData = constData
        if ( model != null )
            selectModel(model)

        if ( value instanceof ListExt) {
            DslModelItem itemsModel = value.getModel()
            if ( ! itemsModel.is(simpleArrayModel.items)) {
                selectModel(itemsModel.asObject())
                this.entityIdField = this.selectModel.entityIdProperty.propertyId
            }
            this.data = value
            this.entityIdField = 'code'
            return this
        }

        DslObject modelItem = model != null? model : simpleArrayModel.items.asObject()
        this.entityIdField = modelItem.entityIdProperty.propertyId
        this.data = new ListExt(modelItem, value)
        return this
    }

    DslReference checkConstraint(boolean value = true) {
        this.checkConstraint = value
        return this
    }

    DslReference resolve(List<String> resolve, overrideResolve = false) {
        this.resolve = resolve
        this.overrideResolve = overrideResolve
        return this
    }

    DslReference constraintProperty(String value) {
        this.constraintProperty = value
        return this
    }

    /**
     * String thrown as err validation message.
     * You can use optionally {0} to inject dsl property.name and {1} to inject wrong value
     * e.g.  errorMessage("Property {0} containing value: {1} is not valid ...")
     * @param value
     * @return
     */
    DslReference errorMessage(String value) {
        this.errorMessage = new LocalizedString(value)
        return this
    }

    DslReference errorMessage(Map value) {
        this.errorMessage = new LocalizedString(value)
        return this
    }

    DslReference cascadeDelete(boolean value = true) {
        this.cascadeDelete = value
        return this
    }

    DslReference allowDeleted(boolean value = true) {
        this.allowDeleted = value
        return this
    }

    DslReference predicate(String name, Predicate<RuleContext> predicate) {
        if (predicates == null)
            predicates = [:]
        this.predicates.put(name, new Pair<>(new DslFunction().name(name), predicate))
        return this
    }

    DslReference predicate(DslFunction closure, Predicate<RuleContext> predicate) {
        if (predicates == null)
            predicates = [:]
        this.predicates.put(closure.name, new Pair<>(closure, predicate))
        return this
    }

    DslReference validOn(Function<RuleContext, Temporal> validOn) {
        this.validOn = validOn
        return this
    }

    DslReference filterByValidOn(Function<Temporal, Bson> filterByValidOn) {
        this.filterByValidOn = filterByValidOn
        return this
    }

    DslReference filter(Supplier<Bson> filter) {
        this.filter = filter
        return this
    }

    DslReference projection(Supplier<Bson> projection) {
        this.projection = projection
        return this
    }

    DslReference selectEntity(Function<RuleContext, Map> entity) {
        selectEntity = entity
        return this
    }

    EntityRepository getRepository() {
        if (this.repository == null && this.repositoryName != null) {
            synchronized (this) {
                this.repository = (EntityRepository) ApplicationEnvironment.applicationContext.getBean(this.repositoryName)
            }
        }
        return this.repository
    }

    Map<String,DslModelItem> getResolvedProperties () {
        if (this.resolvedProperties == null) {
            DslObject model = selectModel ?: (getRepository()?.model() ?: simpleEnumModel)
            synchronized (this) {
                if (this.resolvedProperties == null) {

                    this.resolvedProperties = [:]

                    if (resolve != null) {
                        for (item in resolve) {
                            DslModelItem prop = model.path(item)
                            if (ApplicationEnvironment.schemaEnumMode == ApplicationEnvironment.SchemaEnumMode.object || (prop instanceof DslProperty && model.isSimplePath(item)))
                                resolvedProperties.put(item, prop)
                        }
                    }

                    if (overrideResolve)
                        return

                    Map<String, DslModelItem> props = model.findItems(prop ->
                            prop.resolve
                    )
                    for (entry in props) {
                        if (ApplicationEnvironment.schemaEnumMode == ApplicationEnvironment.SchemaEnumMode.object || (entry.value instanceof DslProperty && model.isSimplePath(entry.key)))
                            resolvedProperties.put(entry.key, entry.value)
                    }
                }

            }
        }
        return this.resolvedProperties
    }

    DslReference selectModel (DslObject model) {
        this.selectModel = model.build()
        return this
    }

    DslObject getModel() {
        if ( selectModel != null )
            return selectModel
        if ( repository != null )
            return repository.model()
        return simpleEnumModel
    }

    Map saveModel() {
        Map result = [:]

        if (repository != null)
            result.repository = repository
        if (repositoryName != null)
            result.repositoryName = repositoryName
        if (checkConstraint)
            result.checkConstraint = checkConstraint
        if (checkConstraintDiff)
            result.checkConstraintDiff = checkConstraintDiff
        if (errorMessage != null)
            result.errorMessage = errorMessage.getValue()
        if (constraintProperty!=null )
            result.constraintProperty = constraintProperty
        if (cascadeDelete )
            result.cascadeDelete = cascadeDelete
        if (data != null)
            result.data = data
        if (resolve != null)
            result.resolve = resolve
        if (predicates != null)
            result.predicates = predicates
        if (allowDeleted)
            result.allowDeleted = allowDeleted
        if (overrideResolve)
            result.overrideResolve = overrideResolve
        if ( this.constData )
            result.constData = true

        if ( this.selectEntity != null)
            result.selectEntity = selectEntity
        if ( this.projection != null)
            result.projection = projection
        if ( this.filter != null)
            result.filter = filter
        if ( this.filterByValidOn != null)
            result.filterByValidOn = filterByValidOn
        if ( this.validOn != null)
            result.validOn = validOn
        if ( this.selectModel != null)
            result.model = selectModel?.saveModel()

        return result
    }
    @Override
    DslBase copy(DslCopyFlag... flags) {
        DslReference result = new DslReference()

        if (this.predicates != null)
            result.predicates = new LinkedHashMap<>(this.predicates)
        result.repository = repository
        result.repositoryName = repositoryName
        result.resolvedProperties = resolvedProperties
        result.data = data
        result.constData = constData
        result.checkConstraint = checkConstraint
        result.checkConstraintDiff = checkConstraintDiff
        result.errorMessage = errorMessage
        result.allowDeleted = allowDeleted
        if (resolve != null)
            result.resolve = new LinkedList<>(resolve)
        result.validOn = validOn
        result.selectEntity = selectEntity
        result.selectModel = selectModel
        result.projection = projection
        result.filter = filter
        result.filterByValidOn = filterByValidOn

        return result
    }
}