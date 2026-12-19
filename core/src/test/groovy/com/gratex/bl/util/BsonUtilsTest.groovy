// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.boot.utils.Mode
import com.gratex.bl.dsl.DslObject
import groovy.transform.CompileStatic
import org.bson.BsonDocument
import org.bson.BsonInt32
import org.bson.BsonInt64
import org.bson.BsonNumber
import org.bson.BsonString
import org.bson.BsonValue
import org.bson.codecs.configuration.CodecRegistry
import org.bson.conversions.Bson
import org.bson.types.BasicBSONObject
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.*

/**
 * Behavior-pinning tests for {@link BsonUtils} in the repository's configured SQL driver mode
 * ({@code mongoImpl = driver-postgresql}, so {@link Mode#isSql} is true and the shared default
 * projection is null).
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * Models come from the shared {@link DslTestModels} fixtures. Projection-model fields are set
 * directly because the production model extension populates them after Spring initialization.
 * Projection documents are built directly so the suite does not depend on which bson driver
 * implementation is first on the classpath.
 */
@CompileStatic
class BsonUtilsTest {

    // =====================================================================
    // defaultProjection (shared field and factory method)
    // =====================================================================

    @Test
    void defaultProjectionFieldIsNullInSqlMode() {
        assertTrue(Mode.isSql)

        assertNull(BsonUtils.defaultProjection)
    }

    @Test
    void defaultProjectionIsNullWhenTheModelHasNoExcludeLists() {
        DslObject model = DslTestModels.projectModel()

        assertNull(BsonUtils.defaultProjection(model, false))
        assertNull(BsonUtils.defaultProjection(model, true))
    }

    @Test
    void defaultProjectionUsesExcludePropertiesForWrites() {
        DslObject model = DslTestModels.projectModel()
        model.projectionExcludeProperties = ['secret'] as List<String>

        assertEquals(['secret': 0], projectionValues(BsonUtils.defaultProjection(model, false)))
    }

    @Test
    void defaultProjectionUsesExcludeReadPropertiesForReads() {
        DslObject model = DslTestModels.projectModel()
        model.projectionExcludeProperties = ['writeOnly'] as List<String>
        model.projectionExcludeReadProperties = ['readOnly'] as List<String>

        assertEquals(['readOnly': 0], projectionValues(BsonUtils.defaultProjection(model, true)))
        assertEquals(['writeOnly': 0], projectionValues(BsonUtils.defaultProjection(model, false)))
    }

    @Test
    void defaultProjectionReadFallsBackToNullWhenReadListIsMissing() {
        DslObject model = DslTestModels.projectModel()
        model.projectionExcludeProperties = ['writeOnly'] as List<String>

        assertNull(BsonUtils.defaultProjection(model, true))
    }

    /**
     * QUIRK: an EMPTY exclude list is not treated as "no configuration": it produces an empty
     * projection document, which this driver reads as "return every field".
     */
    @Test
    void defaultProjectionEmptyExcludeListProducesAnEmptyDocument() {
        DslObject model = DslTestModels.projectModel()
        model.projectionExcludeProperties = [] as List<String>

        Bson result = BsonUtils.defaultProjection(model, false)

        assertNotNull(result)
        assertEquals([:], projectionValues(result))
    }

    // =====================================================================
    // defaultIncludeProjection
    // =====================================================================

    @Test
    void defaultIncludeProjectionIncludesOnlyTheEntityIdProperty() {
        DslObject model = DslTestModels.projectModel()

        assertEquals(['code': 1], projectionValues(BsonUtils.defaultIncludeProjection(model)))
    }

    @Test
    void defaultIncludeProjectionAddsConfiguredIncludeProperties() {
        DslObject model = DslTestModels.projectModel()
        model.projectionIncludeProperties = ['name'] as List<String>

        assertEquals(['code': 1, 'name': 1], projectionValues(BsonUtils.defaultIncludeProjection(model)))
    }

    /**
     * QUIRK: without an entityId property the projection document is empty; an empty projection
     * means "include everything", not "include nothing".
     */
    @Test
    void defaultIncludeProjectionIsEmptyWithoutEntityIdProperty() {
        DslObject model = DslTestModels.skillModel()

        assertNull(model.entityIdProperty)
        assertEquals([:], projectionValues(BsonUtils.defaultIncludeProjection(model)))
    }

    @Test
    void defaultIncludeProjectionDoesNotMutateTheConfiguredList() {
        DslObject model = DslTestModels.projectModel()
        List<String> configured = ['name'] as List<String>
        model.projectionIncludeProperties = configured

        projectionValues(BsonUtils.defaultIncludeProjection(model))
        projectionValues(BsonUtils.defaultIncludeProjection(model))

        assertEquals(['name'], configured)
    }

    // =====================================================================
    // projectionToMap
    // =====================================================================

    @Test
    void projectionToMapReturnsTheSameInstanceForBsonDocument() {
        BsonDocument projection = bsonDoc(['_history': new BsonInt32(0)] as Map<String, BsonValue>)

        Map<String, Object> result = BsonUtils.projectionToMap(projection)

        assertSame(projection, result)
    }

    @Test
    void projectionToMapReturnsMapProjectionsAsIs() {
        BsonDocument projection = bsonDoc(['code': new BsonInt32(1), 'name': new BsonInt32(0)] as Map<String, BsonValue>)

        Map<String, Object> result = BsonUtils.projectionToMap(projection)

        assertSame(projection, result)
        assertEquals(['code': 1, 'name': 0], projectionValues(projection))
    }

    @Test
    void projectionToMapConvertsNonMapBsonToBsonDocument() {
        Bson projection = new NonMapBson()

        Map<String, Object> result = BsonUtils.projectionToMap(projection)

        assertTrue(result instanceof BsonDocument)
        assertEquals(['code': 1], flatten(result))
    }

    // =====================================================================
    // propertyListFromBson
    // =====================================================================

    @Test
    void propertyListFromBsonReturnsNullForNullProjection() {
        assertNull(BsonUtils.propertyListFromBson(DslTestModels.projectModel(), false, null))
    }

    /**
     * QUIRK: in SQL mode the shared default is null, so a caller-supplied exclusion document is a
     * REAL projection and yields an empty include set for a model without sub-collections.
     */
    @Test
    void propertyListFromBsonTreatsACallerSuppliedExclusionAsRealProjection() {
        DslObject model = DslTestModels.projectModel()
        Bson copy = bsonDoc(['_history': new BsonInt32(0)] as Map<String, BsonValue>)

        assertEquals(['_history': 0], projectionValues(copy))
        assertEquals([] as Set, BsonUtils.propertyListFromBson(model, false, copy))
    }

    @Test
    void propertyListFromBsonReturnsIncludedProperties() {
        DslObject model = DslTestModels.projectModel()

        Set<String> result = BsonUtils.propertyListFromBson(model, false,
                bsonDoc(['code': new BsonInt32(1), 'name': new BsonInt32(1)] as Map<String, BsonValue>))

        assertEquals(['code', 'name'] as Set, result)
    }

    /** An include projection has no excludes, so sub-collections are not complemented in. */
    @Test
    void propertyListFromBsonIncludeProjectionIgnoresSubCollectionComplement() {
        DslObject model = DslTestModels.dbProjectModel()

        Set<String> result = BsonUtils.propertyListFromBson(model, false, bsonDoc(['code': new BsonInt32(1)] as Map<String, BsonValue>))

        assertEquals(['code'] as Set, result)
    }

    @Test
    void propertyListFromBsonReturnsExcludedSubCollectionsAsIncluded() {
        DslObject model = DslTestModels.dbProjectModel()
        assertEquals(['teams'], model.subCollectionProperties as List)

        Set<String> result = BsonUtils.propertyListFromBson(model, false, bsonDoc(['name': new BsonInt32(0)] as Map<String, BsonValue>))

        assertEquals(['teams'] as Set, result)
    }

    @Test
    void propertyListFromBsonOmitsSubCollectionsThatAreExplicitlyExcluded() {
        DslObject model = DslTestModels.dbProjectModel()
        Bson projection = bsonDoc(['name': new BsonInt32(0), 'teams': new BsonInt32(0)] as Map<String, BsonValue>)

        Set<String> result = BsonUtils.propertyListFromBson(model, false, projection)

        assertEquals([] as Set, result)
    }

    @Test
    void propertyListFromBsonReturnsEmptySetForAnExcludeProjectionWithoutSubCollections() {
        DslObject model = DslTestModels.projectModel()

        assertEquals([] as Set,
                BsonUtils.propertyListFromBson(model, false, bsonDoc(['name': new BsonInt32(0)] as Map<String, BsonValue>)))
    }

    @Test
    void propertyListFromBsonReadsBsonInt64Values() {
        DslObject model = DslTestModels.dbProjectModel()

        assertEquals(['teams'] as Set,
                BsonUtils.propertyListFromBson(model, false, bsonDoc(['name': new BsonInt64(0L)] as Map<String, BsonValue>)))
        assertEquals(['name'] as Set,
                BsonUtils.propertyListFromBson(model, false, bsonDoc(['name': new BsonInt64(1L)] as Map<String, BsonValue>)))
    }

    @Test
    void propertyListFromBsonRejectsExpressionValues() {
        DslObject model = DslTestModels.projectModel()
        Bson projection = bsonDoc(['calc': new BsonString('$price')] as Map<String, BsonValue>)

        IllegalArgumentException error = assertThrows(IllegalArgumentException) {
            BsonUtils.propertyListFromBson(model, false, projection)
        }

        assertTrue(error.message.startsWith(
                'Expressions in projection are not supported by entity cache, property: calc , value: '))
    }

    /**
     * QUIRK: with model-level projection lists configured, defaultProjection() builds a NEW Bson
     * on every call, so the identity check inside propertyListFromBson never matches and the
     * model's own default is reported as a real projection.
     */
    @Test
    void propertyListFromBsonDoesNotShortCircuitModelLevelDefaultProjections() {
        DslObject model = DslTestModels.projectModel()
        model.projectionExcludeProperties = ['secret'] as List<String>

        Bson defaultForModel = BsonUtils.defaultProjection(model, false)

        assertNotSame(defaultForModel, BsonUtils.defaultProjection(model, false))
        assertEquals([] as Set, BsonUtils.propertyListFromBson(model, false, defaultForModel))
    }

    // =====================================================================
    // isInclude
    // =====================================================================

    @Test
    void isIncludeTreatsAnEmptyProjectionAsInclude() {
        assertTrue(BsonUtils.isInclude(new BsonDocument()))
    }

    @Test
    void isIncludeRecognizesPositiveAndZeroIntegers() {
        assertTrue(BsonUtils.isInclude(bsonDoc(['code': new BsonInt32(1)] as Map<String, BsonValue>)))
        assertFalse(BsonUtils.isInclude(bsonDoc(['code': new BsonInt32(0)] as Map<String, BsonValue>)))
    }

    /** Plain java.lang.Number values (BasicBSONObject projections) take the Number branch. */
    @Test
    void isIncludeReadsPlainNumberValues() {
        assertFalse(BsonUtils.isInclude(new BasicBSONObject('code', 0)))
        assertTrue(BsonUtils.isInclude(new BasicBSONObject('code', 1)))
    }

    @Test
    void isIncludeIsFalseWhenAnyIntegerValueIsZero() {
        assertFalse(BsonUtils.isInclude(bsonDoc(['a': new BsonInt32(0), 'b': new BsonInt32(1)] as Map<String, BsonValue>)))
        assertFalse(BsonUtils.isInclude(bsonDoc(['a': new BsonInt32(1), 'b': new BsonInt32(0)] as Map<String, BsonValue>)))
        assertTrue(BsonUtils.isInclude(bsonDoc(['a': new BsonInt32(1), 'b': new BsonInt32(2)] as Map<String, BsonValue>)))
    }

    @Test
    void isIncludeIgnoresNonInt32BsonValues() {
        assertFalse(BsonUtils.isInclude(
                bsonDoc(['a': new BsonInt32(0), 'b': new BsonString('$x')])))
        assertTrue(BsonUtils.isInclude(
                bsonDoc(['a': new BsonInt32(1), 'b': new BsonString('$x')])))
    }

    /**
     * QUIRK: only Int32 is inspected; a zero-valued BsonInt64 leaves the include flag untouched,
     * so such a projection is reported as an INCLUDE projection.
     */
    @Test
    void isIncludeIgnoresInt64Values() {
        assertTrue(BsonUtils.isInclude(bsonDoc(['a': new BsonInt64(0L)] as Map<String, BsonValue>)))
    }

    // =====================================================================
    // local helpers
    // =====================================================================

    private static BsonDocument bsonDoc(Map<String, BsonValue> values) {
        new BsonDocument(values)
    }

    /** Flattens a projection to plain Integer values for exact-shape assertions. */
    private static Map<String, Integer> projectionValues(Bson projection) {
        flatten(BsonUtils.projectionToMap(projection))
    }

    private static Map<String, Integer> flatten(Map<String, Object> raw) {
        Map<String, Integer> result = new LinkedHashMap<>()
        for (Map.Entry<String, Object> entry : raw.entrySet()) {
            Object value = entry.value
            if (value instanceof BsonNumber)
                result.put(entry.key, ((BsonNumber) value).intValue())
            else if (value instanceof Number)
                result.put(entry.key, ((Number) value).intValue())
            else
                result.put(entry.key, null)
        }
        return result
    }

    /** Minimal Bson that is not a Map, exercising the toBsonDocument conversion branch. */
    private static class NonMapBson implements Bson {
        @Override
        BsonDocument toBsonDocument(Class documentClass, CodecRegistry codecRegistry) {
            new BsonDocument('code', new BsonInt32(1))
        }
    }
}
