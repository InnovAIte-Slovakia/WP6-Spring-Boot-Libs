// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.dsl.DslFunction
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.dsl.DslRuleType
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.InfrastructureExceptions
import com.gratex.bl.exception.code.ValidationExceptions
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException

import java.util.function.Consumer

import static com.gratex.bl.dsl.DslFactory.*
import static org.junit.jupiter.api.Assertions.*
import static org.mockito.Mockito.*

/**
 * Characterization tests for {@link ApplyRulesTraverse}, the traversal that applies the DSL rules
 * of a given {@link DslRuleType} while walking an entity.
 *
 * QUIRK-marked tests pin non-obvious but established runtime behavior; they must survive a rewrite
 * unchanged and are not bug claims.
 */
@CompileStatic
class ApplyRulesTraverseTest {

    // =====================================================================
    // rule selection and application
    // =====================================================================

    @Test
    void saveRuleIsAppliedOnlyToNodesThatDeclareIt() {
        List<String> calls = []
        DslObject model = scalarRuleModel(DslRuleType.saveRule, { RuleContext c -> calls << c.path })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
        }

        new ApplyRulesTraverse(model, null, DslRuleType.saveRule, false, null)
                .apply(entityContext(entity), entity)

        assertEquals(['$.name'], calls)
    }

    /**
     * QUIRK: the constructor argument selects the rules, but it is not stored in the inherited
     * ObjectTraverse.ruleType property. The apply() catch blocks use that property, so exception
     * hints always carry a null ruleType.
     */
    @Test
    void constructorRuleTypeIsNotStoredInTheInheritedProperty() {
        DslObject model = scalarRuleModel(DslRuleType.saveRule, { RuleContext c -> })

        ApplyRulesTraverse traverse = new ApplyRulesTraverse(
                model, null, DslRuleType.saveRule, false, null)

        assertNull(traverse.getRuleType())
    }

    @Test
    void ruleCanReplaceAValueThroughSetValue() {
        DslObject model = scalarRuleModel(DslRuleType.saveRule, { RuleContext c -> c.setValue('Beta') })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
        }

        new ApplyRulesTraverse(model, null, DslRuleType.saveRule, false, null)
                .apply(entityContext(entity), entity)

        assertEquals('Beta', entity.get('name'))
    }

    @Test
    void settingTheSameValueDoesNotProduceAReplacement() {
        DslObject model = scalarRuleModel(DslRuleType.saveRule, { RuleContext c -> c.setValue(c.value) })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
        }

        new ApplyRulesTraverse(model, null, DslRuleType.saveRule, false, null)
                .apply(entityContext(entity), entity)

        assertEquals('Alpha', entity.get('name'))
    }

    @Test
    void allRulesOnTheSameNodeRunOnceInInsertionOrder() {
        List<String> order = []
        DslProperty name = string()
        addRule(name, DslRuleType.saveRule, 'first', { RuleContext c -> order << 'first' })
        addRule(name, DslRuleType.saveRule, 'second', { RuleContext c -> order << 'second' })
        DslObject model = object([code: string().entityId(), name: name]).json(false).build()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
        }

        new ApplyRulesTraverse(model, null, DslRuleType.saveRule, false, null)
                .apply(entityContext(entity), entity)

        assertEquals(['first', 'second'], order)
    }

    @Test
    void everyNonDeleteRuleTypeSelectsItsOwnRuleMap() {
        [
                DslRuleType.saveRule,
                DslRuleType.initRule,
                DslRuleType.inputRule,
                DslRuleType.saveValidation,
                DslRuleType.inputValidation,
                DslRuleType.readRule,
        ].each { DslRuleType type ->
            List<String> calls = []
            DslObject root = object([code: string().entityId()])
            addRule(root, type, 'r1', { RuleContext c -> calls << type.name() })
            DslObject model = root.json(false).build()
            MapExt entity = new MapExt(model).tap { put('code', 'P1') }

            new ApplyRulesTraverse(model, null, type, false, null)
                    .apply(entityContext(entity), entity)

            assertEquals([type.name()], calls, "rule type ${type}")
        }
    }

    // =====================================================================
    // inputRule special case (init rules for newly added non-root nodes)
    // =====================================================================

    @Test
    void newNonRootNodeAppliesInitRulesBeforeInputRules() {
        List<String> order = []
        DslObject details = object([id: string().itemId(), note: string()])
        addRule(details, DslRuleType.initRule, 'init', { RuleContext c -> order << 'init' })
        addRule(details, DslRuleType.inputRule, 'input', { RuleContext c -> order << 'input' })
        DslObject model = object([code: string().entityId(), details: details]).json(false).build()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('details', new MapExt(details).tap { put('id', 'D1'); put('note', 'n') })
        }

        new ApplyRulesTraverse(model, null, DslRuleType.inputRule, false, null)
                .apply(entityContext(entity, new MapExt(model).tap { put('code', 'P1') }), entity)

        assertEquals(['init', 'input'], order)
    }

    @Test
    void inputRuleSpecialCaseFallsBackToInitRulesWhenNoInputRulesExist() {
        List<String> order = []
        DslObject details = object([id: string().itemId()])
        addRule(details, DslRuleType.initRule, 'init', { RuleContext c -> order << 'init' })
        DslObject model = object([code: string().entityId(), details: details]).json(false).build()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('details', new MapExt(details).tap { put('id', 'D1') })
        }

        new ApplyRulesTraverse(model, null, DslRuleType.inputRule, false, null)
                .apply(entityContext(entity, new MapExt(model).tap { put('code', 'P1') }), entity)

        assertEquals(['init'], order)
    }

    @Test
    void inputRuleSpecialCaseFallsBackToInputRulesWhenNoInitRulesExist() {
        List<String> order = []
        DslObject details = object([id: string().itemId()])
        addRule(details, DslRuleType.inputRule, 'input', { RuleContext c -> order << 'input' })
        DslObject model = object([code: string().entityId(), details: details]).json(false).build()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('details', new MapExt(details).tap { put('id', 'D1') })
        }

        new ApplyRulesTraverse(model, null, DslRuleType.inputRule, false, null)
                .apply(entityContext(entity, new MapExt(model).tap { put('code', 'P1') }), entity)

        assertEquals(['input'], order)
    }

    @Test
    void nonRootNodeWithOriginalAppliesOnlyInputRules() {
        List<String> order = []
        DslObject details = object([id: string().itemId(), note: string()])
        addRule(details, DslRuleType.initRule, 'init', { RuleContext c -> order << 'init' })
        addRule(details, DslRuleType.inputRule, 'input', { RuleContext c -> order << 'input' })
        DslObject model = object([code: string().entityId(), details: details]).json(false).build()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('details', new MapExt(details).tap { put('id', 'D1'); put('note', 'new') })
        }
        MapExt original = new MapExt(model).tap {
            put('code', 'P1')
            put('details', new MapExt(details).tap { put('id', 'D1'); put('note', 'old') })
        }

        new ApplyRulesTraverse(model, null, DslRuleType.inputRule, false, null)
                .apply(entityContext(entity, original), entity)

        assertEquals(['input'], order)
    }

    @Test
    void rootNodeAppliesOnlyInputRules() {
        List<String> order = []
        DslObject root = object([code: string().entityId()])
        addRule(root, DslRuleType.initRule, 'init', { RuleContext c -> order << 'init' })
        addRule(root, DslRuleType.inputRule, 'input', { RuleContext c -> order << 'input' })
        DslObject model = root.json(false).build()
        MapExt entity = new MapExt(model).tap { put('code', 'P1') }

        new ApplyRulesTraverse(model, null, DslRuleType.inputRule, false, null)
                .apply(entityContext(entity, new MapExt(model).tap { put('code', 'P1') }), entity)

        assertEquals(['input'], order)
    }

    /**
     * QUIRK: the inputRule special case merges the input rule map INTO the shared init rule map of
     * the model metadata, so a later initRule traversal of the same model also runs input rules.
     */
    @Test
    void inputRuleSpecialCaseMutatesTheSharedInitRuleMap() {
        List<String> firstRun = []
        DslObject details = object([id: string().itemId()])
        addRule(details, DslRuleType.initRule, 'init', { RuleContext c -> firstRun << 'init' })
        addRule(details, DslRuleType.inputRule, 'input', { RuleContext c -> firstRun << 'input' })
        DslObject model = object([code: string().entityId(), details: details]).json(false).build()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('details', new MapExt(details).tap { put('id', 'D1') })
        }
        MapExt original = new MapExt(model).tap { put('code', 'P1') }

        new ApplyRulesTraverse(model, null, DslRuleType.inputRule, false, null)
                .apply(entityContext(entity, original), entity)

        assertEquals(['init', 'input'], firstRun)
        assertTrue(details.initRules.containsKey('input'))

        new ApplyRulesTraverse(model, null, DslRuleType.initRule, false, null)
                .apply(entityContext(entity, original), entity)

        assertEquals(['init', 'input', 'init', 'input'], firstRun)
    }

    // =====================================================================
    // deleteRule conditions
    // =====================================================================

    @Test
    void rootDeleteRuleRunsOnlyInDeleteContext() {
        List<String> calls = []
        DslObject root = object([code: string().entityId()])
        addRule(root, DslRuleType.deleteRule, 'delete', { RuleContext c -> calls << c.path })
        DslObject model = root.json(false).build()

        MapExt plain = new MapExt(model).tap { put('code', 'P1') }
        new ApplyRulesTraverse(model, null, DslRuleType.deleteRule, false, null)
                .apply(entityContext(plain), plain)

        assertTrue(calls.isEmpty())

        MapExt deleted = new MapExt(model).tap { put('code', 'P1') }
        new ApplyRulesTraverse(model, null, DslRuleType.deleteRule, false, null)
                .apply(entityContext(deleted, null, null, null, mock(TransactionContext), true), deleted)

        assertEquals(['$'], calls)
    }

    @Test
    void nonRootDeleteRuleRunsOnlyForNodesWithoutOriginalValue() {
        List<String> calls = []
        DslObject details = object([id: string().itemId()])
        addRule(details, DslRuleType.deleteRule, 'delete', { RuleContext c -> calls << c.path })
        DslObject model = object([code: string().entityId(), details: details]).json(false).build()

        MapExt newDetails = new MapExt(model).tap {
            put('code', 'P1')
            put('details', new MapExt(details).tap { put('id', 'D1') })
        }
        new ApplyRulesTraverse(model, null, DslRuleType.deleteRule, false, null)
                .apply(entityContext(newDetails, new MapExt(model).tap { put('code', 'P1') }), newDetails)

        assertEquals(['$.details'], calls)

        calls.clear()
        MapExt existingDetails = new MapExt(model).tap {
            put('code', 'P1')
            put('details', new MapExt(details).tap { put('id', 'D1') })
        }
        MapExt original = new MapExt(model).tap {
            put('code', 'P1')
            put('details', new MapExt(details).tap { put('id', 'D1') })
        }
        new ApplyRulesTraverse(model, null, DslRuleType.deleteRule, false, null)
                .apply(entityContext(existingDetails, original), existingDetails)

        assertTrue(calls.isEmpty())
    }

    // =====================================================================
    // block and meta-null handling
    // =====================================================================

    @Test
    void blockRunsForEveryNodeWithoutRules() {
        List<String> paths = []
        DslObject model = scalarRuleModel(DslRuleType.saveRule, { RuleContext c -> })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
        }

        new ApplyRulesTraverse(model, null, DslRuleType.saveRule, false, { RuleContext c -> paths << c.path })
                .apply(entityContext(entity), entity)

        assertEquals(['$.code', '$.name', '$'], paths)
    }

    @Test
    void blockCanReplaceAValue() {
        DslObject model = scalarRuleModel(DslRuleType.saveRule, { RuleContext c -> })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
        }

        new ApplyRulesTraverse(model, null, DslRuleType.saveRule, false, { RuleContext c ->
            if (c.path == '$.code')
                c.setValue('P2')
        }).apply(entityContext(entity), entity)

        assertEquals('P2', entity.get('code'))
    }

    @Test
    void nodesWithoutMetadataSkipRulesButStillRunTheBlock() {
        List<String> ruleCalls = []
        List<String> blockCalls = []
        List<DslModelItem> rawMetas = []
        DslProperty code = string().entityId()
        addRule(code, DslRuleType.saveRule, 'save', { RuleContext c -> ruleCalls << c.path })
        DslObject model = object([
                code : code,
                extra: object().additionalProperties(),
        ]).json(false).build()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('extra', [raw: [a: 1]] as Map<String, Object>)
        }

        new ApplyRulesTraverse(model, null, DslRuleType.saveRule, false, { RuleContext c ->
            blockCalls << c.path
            if (c.path == '$.extra.raw')
                rawMetas << c.meta
        }).apply(entityContext(entity), entity)

        assertEquals(['$.code'], ruleCalls)
        assertTrue(blockCalls.contains('$.extra.raw'))
        assertEquals(1, rawMetas.size())
        assertNull(rawMetas[0])
    }

    // =====================================================================
    // apply() error and post-processing contract
    // =====================================================================

    @Test
    void ruleErrorsAreReportedWithContextHintsAndResetSaveMode() {
        DslObject model = scalarRuleModel(DslRuleType.saveRule, { RuleContext c -> c.error('bad') })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
        }
        EntityRepository repository = mock(EntityRepository)
        doReturn('repo').when(repository).getName()
        TransactionContext tctx = mock(TransactionContext)

        FrameworkException error = assertThrows(FrameworkException) {
            new ApplyRulesTraverse(model, repository, DslRuleType.saveRule, false, null)
                    .apply(entityContext(entity, null, 'E1', repository, tctx, false), entity)
        }

        assertEquals(ValidationExceptions.MODEL_VALIDATION_ERROR.code, error.code)
        assertTrue(error.hints.containsKey('ruleType'))
        assertNull(error.hints.ruleType)
        assertEquals('E1', error.hints.entityId)
        assertEquals('repo', error.hints.repository)
        verify(tctx).setSaveMode(false)
    }

    @Test
    void existingFrameworkExceptionIsRethrownWithExtendedHints() {
        FrameworkException original = new FrameworkException(
                ValidationExceptions.MODEL_VALIDATION_ERROR, [keep: 'me'] as Map, null)
        DslObject model = scalarRuleModel(DslRuleType.saveRule, { RuleContext c -> throw original })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
        }
        EntityRepository repository = mock(EntityRepository)
        doReturn('repo').when(repository).getName()
        TransactionContext tctx = mock(TransactionContext)

        FrameworkException error = assertThrows(FrameworkException) {
            new ApplyRulesTraverse(model, repository, DslRuleType.saveRule, false, null)
                    .apply(entityContext(entity, null, 'E1', repository, tctx, false), entity)
        }

        assertSame(original, error)
        assertEquals('me', error.hints.keep)
        assertNull(error.hints.ruleType)
        assertEquals('E1', error.hints.entityId)
        assertEquals('repo', error.hints.repository)
        verify(tctx).setSaveMode(false)
    }

    @Test
    void frameworkExceptionWithoutHintsGetsACompleteHintMapEvenWhenContextDataIsMissing() {
        FrameworkException original = new FrameworkException(
                ValidationExceptions.MODEL_VALIDATION_ERROR, (Map) null, null)
        DslObject model = scalarRuleModel(DslRuleType.saveRule, { RuleContext c -> throw original })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
        }
        TransactionContext tctx = mock(TransactionContext)

        FrameworkException error = assertThrows(FrameworkException) {
            new ApplyRulesTraverse(model, null, DslRuleType.saveRule, false, null)
                    .apply(entityContext(entity, null, null, null, tctx, false), entity)
        }

        assertSame(original, error)
        assertTrue(error.hints.containsKey('ruleType'))
        assertNull(error.hints.ruleType)
        assertFalse(error.hints.containsKey('entityId'))
        assertFalse(error.hints.containsKey('repository'))
        verify(tctx).setSaveMode(false)
    }

    @Test
    void responseStatusExceptionIsRethrownUnchangedAndResetsSaveMode() {
        ResponseStatusException original = new ResponseStatusException(HttpStatus.BAD_REQUEST, 'bad')
        DslObject model = scalarRuleModel(DslRuleType.saveRule, { RuleContext c -> throw original })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
        }
        TransactionContext tctx = mock(TransactionContext)

        ResponseStatusException error = assertThrows(ResponseStatusException) {
            new ApplyRulesTraverse(model, null, DslRuleType.saveRule, false, null)
                    .apply(entityContext(entity, null, 'E1', null, tctx, false), entity)
        }

        assertSame(original, error)
        verify(tctx).setSaveMode(false)
    }

    @Test
    void unexpectedExceptionIsWrappedAsRuleExecutionError() {
        IllegalStateException original = new IllegalStateException('boom')
        DslObject model = scalarRuleModel(DslRuleType.saveRule, { RuleContext c -> throw original })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
        }
        TransactionContext tctx = mock(TransactionContext)

        FrameworkException error = assertThrows(FrameworkException) {
            new ApplyRulesTraverse(model, null, DslRuleType.saveRule, false, null)
                    .apply(entityContext(entity, null, null, null, tctx, false), entity)
        }

        assertEquals(InfrastructureExceptions.RULE_EXECUTION_ERROR.code, error.code)
        assertNull(error.hints.ruleType)
        assertTrue(error.hints.containsKey('entityId'))
        assertNull(error.hints.entityId)
        assertTrue(error.hints.containsKey('repository'))
        assertNull(error.hints.repository)
        assertSame(original, error.cause)
        verify(tctx).setSaveMode(false)
    }

    @Test
    void dismissSaveIsPropagatedToTheEntityContext() {
        DslObject model = scalarRuleModel(DslRuleType.saveRule, { RuleContext c -> c.dismissSave() })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
        }
        EntityContext ectx = entityContext(entity)

        new ApplyRulesTraverse(model, null, DslRuleType.saveRule, false, null).apply(ectx, entity)

        verify(ectx).dismissSave()
    }

    @Test
    void constructorRemoveNullFlagIsAppliedToTheTraversal() {
        List<String> calls = []
        DslObject model = scalarRuleModel(DslRuleType.saveRule, { RuleContext c -> calls << c.path })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', null)
        }

        new ApplyRulesTraverse(model, null, DslRuleType.saveRule, true, null)
                .apply(entityContext(entity), entity)

        assertFalse(entity.containsKey('name'))
        assertTrue(calls.isEmpty())
    }

    // =====================================================================
    // helpers and fixtures
    // =====================================================================

    private static EntityContext entityContext(MapExt entity) {
        return entityContext(entity, null, null, null, mock(TransactionContext), false)
    }

    private static EntityContext entityContext(MapExt entity, MapExt original) {
        return entityContext(entity, original, null, null, mock(TransactionContext), false)
    }

    private static EntityContext entityContext(MapExt entity,
                                               MapExt original,
                                               Object entityId,
                                               EntityRepository repository,
                                               TransactionContext tctx,
                                               boolean delete) {
        EntityContext ctx = mock(EntityContext)
        doReturn(entity).when(ctx).getEntity()
        doReturn(entity).when(ctx).getEntityMap()
        doReturn(original).when(ctx).getOriginal()
        doReturn(entity.getModel()).when(ctx).getModel()
        doReturn(tctx).when(ctx).getTransactionContext()
        doReturn(repository).when(ctx).getRepository()
        doReturn(null).when(ctx).getService()
        doReturn(null).when(ctx).getRootEntity()
        doReturn(null).when(ctx).getOptions()
        doReturn(null).when(ctx).getWarnings()
        doReturn(null).when(ctx).getPatch()
        doReturn(null).when(ctx).getRequest()
        doReturn(delete).when(ctx).isDelete()
        doReturn(new HashMap<String, Object>()).when(ctx).extensions()
        doReturn(false).when(ctx).isUpdate()
        doReturn(entityId).when(ctx).getEntityId()
        return ctx
    }

    private static DslObject scalarRuleModel(DslRuleType type, Consumer<RuleContext> rule) {
        DslProperty name = string()
        addRule(name, type, 'r1', rule)
        return object([code: string().entityId(), name: name]).json(false).build()
    }

    private static void addRule(DslModelItem item,
                                DslRuleType type,
                                String name,
                                Consumer<RuleContext> rule) {
        DslFunction function = new DslFunction().name(name)
        switch (type) {
            case DslRuleType.saveRule:
                item.addSaveRule(function, rule)
                break
            case DslRuleType.saveValidation:
                item.addSaveValidation(function, rule)
                break
            case DslRuleType.inputRule:
                item.addInputRule(function, rule)
                break
            case DslRuleType.inputValidation:
                item.addInputValidation(function, rule)
                break
            case DslRuleType.initRule:
                item.addInitRule(function, rule)
                break
            case DslRuleType.deleteRule:
                item.addDeleteRule(function, rule)
                break
            case DslRuleType.readRule:
                item.addReadRule(function, rule)
                break
        }
    }
}
