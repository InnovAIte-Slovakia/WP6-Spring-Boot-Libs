// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.service;

import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.interfaces.EntityContext;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.doc.DocumentationModuleInfo;
import com.gratex.bl.interfaces.persistence.EntityRepository;
import com.gratex.bl.object.MapExt;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Service contract for CRUD and query operations on a single entity type.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface EntityService extends DocumentationModuleInfo {

    /**
     * @return repository backing this service
     */
    EntityRepository getRepository();

    /**
     * Loads a single entity by id without options.
     *
     * @param entityId id of the entity
     * @return entity map, or {@code null} when not found
     */
    MapExt getByEntityId(Object entityId);

    /**
     * Loads a single entity by id, applying a transform closure on the entity context.
     *
     * @param entityId  id of the entity
     * @param transform closure executed on the read context
     * @return entity map, or {@code null} when not found
     */
    MapExt getByEntityId(Object entityId, Consumer<EntityContext> transform);

    /**
     * Loads a single entity by id with options and an optional transform.
     *
     * @param entityId  id of the entity
     * @param options   get options
     * @param transform closure executed on the read context
     * @return entity map, or {@code null} when not found
     */
    MapExt getByEntityId(Object entityId, GetOptions options, Consumer<EntityContext> transform);

    /**
     * Finds entities matching the RQL query of the current call.
     *
     * @return query result (list or paginated map)
     */
    Object findRql();

    /**
     * Finds entities matching the RQL query, applying a transform on the entity context.
     *
     * @param transform closure executed on the read context
     * @return query result (list or paginated map)
     */
    Object findRql(Consumer<EntityContext> transform);

    /**
     * Finds entities matching the RQL query with options.
     *
     * @param options find options
     * @return query result (list or paginated map)
     */
    Object findRql(FindOptions options);

    /**
     * Finds entities matching the RQL query with options and a transform.
     *
     * @param options   find options
     * @param transform closure executed on the read context
     * @return query result (list or paginated map)
     */
    Object findRql(FindOptions options, Consumer<EntityContext> transform);

    /**
     * Creates an entity with default options.
     *
     * @param entity input entity map
     * @return created entity
     */
    MapExt create(Map entity);

    /**
     * Creates an entity with options.
     *
     * @param entity  input entity map
     * @param options create options
     * @return created entity
     */
    MapExt create(Map entity, CreateOptions options);

    /**
     * Creates an entity with options and a custom closure.
     *
     * @param entity   input entity map
     * @param options  create options
     * @param closure  custom business logic executed on the create context
     * @return created entity
     */
    MapExt create(Map entity, CreateOptions options, Consumer<EntityContext> closure);

    /**
     * Creates an entity with a custom closure.
     *
     * @param entity   input entity map
     * @param closure  custom business logic executed on the create context
     * @return created entity
     */
    MapExt create(Map entity, Consumer<EntityContext> closure);

    @Deprecated
    MapExt createPrimary(Map entity);

    @Deprecated
    MapExt createPrimary(Map entity, Consumer<EntityContext> closure);

    @Deprecated
    MapExt createPrimary(Map entity, CreateOptions options);

    @Deprecated
    MapExt createPrimary(Map entity, CreateOptions options, Consumer<EntityContext> closure);

    MapExt updatePrimary(Object entityId, Consumer<EntityContext> closure);

    @Deprecated
    MapExt updatePrimary(Object entityId, Map patch);

    @Deprecated
    MapExt updatePrimary(Object entityId, Map patch, Consumer<EntityContext> closure);

    @Deprecated
    MapExt updatePrimary(Object entityId, Map patch, UpdateOptions options);

    @Deprecated
    MapExt updatePrimary(Object entityId, Map patch, UpdateOptions options, Consumer<EntityContext> closure);

    /**
     * Updates an entity by id with options.
     *
     * @param entityId id of the entity
     * @param options  update options
     * @return updated entity
     */
    MapExt update(Object entityId, UpdateOptions options);

    /**
     * Updates an entity by id with options and a custom closure.
     *
     * @param entityId id of the entity
     * @param options  update options
     * @param closure  custom business logic executed on the update context
     * @return updated entity
     */
    MapExt update(Object entityId, UpdateOptions options, Consumer<EntityContext> closure);

    /**
     * Updates an entity by id with a patch.
     *
     * @param entityId id of the entity
     * @param patch    patch map to apply
     * @return updated entity
     */
    MapExt update(Object entityId, Map patch);

    /**
     * Updates an entity by id with a patch and a custom closure.
     *
     * @param entityId id of the entity
     * @param patch    patch map to apply
     * @param closure  custom business logic executed on the update context
     * @return updated entity
     */
    MapExt update(Object entityId, Map patch, Consumer<EntityContext> closure);

    /**
     * Updates an entity by id with a patch and options.
     *
     * @param entityId id of the entity
     * @param patch    patch map to apply
     * @param options  update options
     * @return updated entity
     */
    MapExt update(Object entityId, Map patch, UpdateOptions options);

    /**
     * Updates an entity by id with a patch, options and a custom closure.
     *
     * @param entityId id of the entity
     * @param patch    patch map to apply
     * @param options  update options
     * @param closure  custom business logic executed on the update context
     * @return updated entity
     */
    MapExt update(Object entityId, Map patch, UpdateOptions options, Consumer<EntityContext> closure);

    /**
     * Updates an entity by its map.
     *
     * @param entity entity map to update
     * @return updated entity
     */
    MapExt update(MapExt entity);

    /**
     * Updates an entity by its map with options.
     *
     * @param entity  entity map to update
     * @param options update options
     * @return updated entity
     */
    MapExt update(MapExt entity, UpdateOptions options);

    /**
     * Updates an entity by its map with options and a custom closure.
     *
     * @param entity  entity map to update
     * @param options update options
     * @param closure custom business logic executed on the update context
     * @return updated entity
     */
    MapExt update(MapExt entity, UpdateOptions options, Consumer<EntityContext> closure);

    /**
     * Updates an entity by its map with a custom closure.
     *
     * @param entity  entity map to update
     * @param closure custom business logic executed on the update context
     * @return updated entity
     */
    MapExt update(MapExt entity, Consumer<EntityContext> closure);

    @Deprecated
    MapExt deletePrimary(Object entityId, DeleteOptions options);

    @Deprecated
    MapExt deletePrimary(Object entityId, DeleteOptions options, Consumer<EntityContext> closure);

    /**
     * Deletes an entity by id with options.
     *
     * @param entityId id of the entity
     * @param options  delete options
     * @return deleted entity, or {@code null} when already deleted
     */
    MapExt delete(Object entityId, DeleteOptions options);

    /**
     * Deletes an entity by id with options and a custom closure.
     *
     * @param entityId id of the entity
     * @param options  delete options
     * @param closure  custom business logic executed on the delete context
     * @return deleted entity, or {@code null} when already deleted
     */
    MapExt delete(Object entityId, DeleteOptions options, Consumer<EntityContext> closure);

    /**
     * Deletes an entity by its map with options.
     *
     * @param entity  entity map to delete
     * @param options delete options
     * @return deleted entity, or {@code null} when already deleted
     */
    MapExt delete(MapExt entity, DeleteOptions options);

    /**
     * Deletes an entity by its map with options and a custom closure.
     *
     * @param entity  entity map to delete
     * @param options delete options
     * @param closure custom business logic executed on the delete context
     * @return deleted entity, or {@code null} when already deleted
     */
    MapExt delete(MapExt entity, DeleteOptions options, Consumer<EntityContext> closure);

    @Deprecated
    MapExt purgePrimary(Object entityId, DeleteOptions options);

    @Deprecated
    MapExt purgePrimary(Object entityId, DeleteOptions options, Consumer<EntityContext> closure);

    /**
     * Permanently removes an entity by id, bypassing soft-delete.
     *
     * @param entityId id of the entity
     * @param options  delete options
     * @return purged entity, or {@code null} when not found
     */
    MapExt purge(Object entityId, DeleteOptions options);

    /**
     * Permanently removes an entity by id with a custom closure.
     *
     * @param entityId id of the entity
     * @param options  delete options
     * @param closure  custom business logic executed on the delete context
     * @return purged entity, or {@code null} when not found
     */
    MapExt purge(Object entityId, DeleteOptions options, Consumer<EntityContext> closure);

    /**
     * Permanently removes an entity by its map with options.
     *
     * @param entity  entity map to purge
     * @param options delete options
     * @return purged entity, or {@code null} when not found
     */
    MapExt purge(MapExt entity, DeleteOptions options);

    /**
     * Permanently removes an entity by its map with options and a custom closure.
     *
     * @param entity  entity map to purge
     * @param options delete options
     * @param closure custom business logic executed on the delete context
     * @return purged entity, or {@code null} when not found
     */
    MapExt purge(MapExt entity, DeleteOptions options, Consumer<EntityContext> closure);

    /**
     * Marks a newly created entity context as tracked for sub-entity initialization.
     *
     * @param ctx entity context to track
     */
    void trackNew(EntityContext ctx);

    /**
     * @return Spring bean name of this entity service
     */
    String getBeanName();

    /**
     * Returns the transaction context bean, convenient when the application context is not available in the calling code.
     *
     * @return transaction context bean
     */
    TransactionContext tctx();

    /**
     * @return entity model describing properties editable by the calling user
     */
    DslObject getModelUpdate();

    /**
     * Parses a JSON string to a map.
     *
     * @param jsonString JSON text to parse
     * @return parsed map
     */
    Map parseMap(String jsonString);

    /**
     * Builds create metadata for the given entity.
     *
     * @param entity  entity identifier map
     * @param options get options
     * @return create metadata map
     */
    Map createInfo(Map<String, String> entity, GetOptions options);
}
