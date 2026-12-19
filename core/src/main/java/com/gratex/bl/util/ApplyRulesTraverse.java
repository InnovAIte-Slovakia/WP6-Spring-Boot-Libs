// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import com.gratex.bl.context.CoreRuleContext;
import com.gratex.bl.dsl.DslFunction;
import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslRuleType;
import com.gratex.bl.exception.FrameworkException;
import com.gratex.bl.exception.code.InfrastructureExceptions;
import com.gratex.bl.interfaces.EntityContext;
import com.gratex.bl.interfaces.RuleContext;
import com.gratex.bl.interfaces.persistence.EntityRepository;
import com.gratex.bl.utils.Pair;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Traversal that applies the DSL rules of a selected {@link DslRuleType} while walking an entity
 * and, optionally, invokes a per-node callback.
 *
 * <p>The actual walking is delegated to {@link ObjectTraverse}. For every visited node this
 * traversal resolves the rules declared on the node's metadata, applies them through
 * {@link RuleUtils}, and then invokes the optional block. The block runs for every visited node,
 * including nodes whose metadata is missing.</p>
 *
 * <p>Rule selection is kept separate from the inherited {@code ruleType} property: the constructor
 * argument is used only to select and apply rules, while the inherited property stays unset.
 * Consequently, the traversal does not prune nodes by rule presence, and exception hints built in
 * {@link #apply(EntityContext, Map)} report the inherited value.</p>
 *
 * <p>The closure installed by the constructor returns the node's current value only when a rule or
 * the block changed it ({@link RuleContext#isNewValue()}); otherwise it returns {@code null}, which
 * tells {@link ObjectTraverse} that the node should not be replaced.</p>
 */
@Getter
@Setter
public class ApplyRulesTraverse extends ObjectTraverse {

    /**
     * Repository name used in exception hints; {@code null} when no repository was supplied.
     */
    private String repositoryName;

    /**
     * Creates a traversal for the given model and rule type.
     *
     * <p>The traversal closure is installed immediately. The supplied {@code block} is invoked
     * after the rules for each visited node and may be {@code null}.</p>
     *
     * @param model          root DSL model used for the traversal
     * @param repository     repository providing entity id and name context; may be {@code null}
     * @param ruleType       rule type whose rules are selected and applied; not stored in the
     *                       inherited {@code ruleType} property
     * @param removeNullFlag whether null properties should be removed during the traversal
     * @param block          optional per-node callback invoked after the rules; may be {@code null}
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    public ApplyRulesTraverse(DslObject model,
                              EntityRepository repository,
                              DslRuleType ruleType,
                              boolean removeNullFlag,
                              Consumer<RuleContext> block) {
        super(model);
        removeNull(removeNullFlag);
        installClosure(ruleType, block);
        setRepository(repository);
        this.repositoryName = repository != null ? repository.getName() : null;
    }

    /**
     * Installs the closure that {@link ObjectTraverse} executes for every visited node.
     *
     * @param ruleType rule type used to select and apply rules
     * @param block    optional per-node callback invoked after the rules; may be {@code null}
     */
    private void installClosure(DslRuleType ruleType, Consumer<RuleContext> block) {
        closure(ctx -> applyRulesAndBlock(ctx, ruleType, block));
    }

    /**
     * Applies the selected rules to the current node and then invokes the optional block.
     *
     * <p>Rules are skipped when the node has no metadata; the block is still invoked. The returned
     * value follows the {@link ObjectTraverse} closure contract: the node's current value when it
     * changed, otherwise {@code null} to leave the node untouched.</p>
     *
     * @param ctx      current rule context
     * @param ruleType rule type used to select and apply rules
     * @param block    optional per-node callback invoked after the rules; may be {@code null}
     * @return the replacement value when the node changed, otherwise {@code null}
     */
    private static Object applyRulesAndBlock(RuleContext ctx, DslRuleType ruleType, Consumer<RuleContext> block) {
        DslModelItem meta = ctx.getMeta();
        if (meta != null) {
            boolean isRoot = ctx.getEntity() == ctx.getValue();
            Map<String, Pair<DslFunction, Consumer<RuleContext>>> rules =
                    resolveRules(meta, ruleType, isRoot, ctx);
            if (rules != null && shouldApplyRules(ruleType, isRoot, ctx)) {
                RuleUtils.applyRules(ctx, rules);
            }
        }

        if (block != null) {
            block.accept(ctx);
        }

        return ctx.isNewValue() ? ctx.getValue() : null;
    }

    /**
     * Resolves the rules to apply for the current node.
     *
     * <p>When the requested rule type is {@link DslRuleType#inputRule} and the node is a non-root
     * node with no original value, the framework treats the node as a newly added array item and
     * evaluates init rules. When init rules exist they form the base map and input rules are merged
     * into it, so input rules win on key conflicts. In all other cases the requested rule type is
     * used directly.</p>
     *
     * @param meta     metadata of the current node
     * @param ruleType requested rule type
     * @param isRoot   whether the current node is the root entity
     * @param ctx      current rule context
     * @return the rules to apply, or {@code null} when none are declared
     */
    private static Map<String, Pair<DslFunction, Consumer<RuleContext>>> resolveRules(
            DslModelItem meta, DslRuleType ruleType, boolean isRoot, RuleContext ctx) {
        if (!usesInitRuleFallback(ruleType, isRoot, ctx)) {
            return meta.getRules(ruleType);
        }

        Map<String, Pair<DslFunction, Consumer<RuleContext>>> initRules = meta.getRules(DslRuleType.initRule);
        if (initRules == null) {
            return meta.getRules(ruleType);
        }

        Map<String, Pair<DslFunction, Consumer<RuleContext>>> inputRules = meta.getRules(ruleType);
        if (inputRules != null) {
            initRules.putAll(inputRules);
        }
        return initRules;
    }

    /**
     * Returns whether init rules should be used as a fallback for the current node.
     *
     * <p>This is the special case where the framework evaluates init rules on array items added
     * during an update: the requested rule type is {@link DslRuleType#inputRule}, the node has no
     * original value, and it is not the root entity.</p>
     *
     * @param ruleType requested rule type
     * @param isRoot   whether the current node is the root entity
     * @param ctx      current rule context
     * @return {@code true} when init rules are used as the base rule map
     */
    private static boolean usesInitRuleFallback(DslRuleType ruleType, boolean isRoot, RuleContext ctx) {
        // special case when on update FW evaluates init rules on array items added.
        return ruleType == DslRuleType.inputRule && ctx.getOriginalValue() == null && !isRoot;
    }

    /**
     * Returns whether the resolved rules should be applied to the current node.
     *
     * <p>All rule types except {@link DslRuleType#deleteRule} always apply. Delete rules apply
     * when the entity is being deleted or when a non-root node has no original value, which is how
     * newly added children are handled on delete.</p>
     *
     * @param ruleType requested rule type
     * @param isRoot   whether the current node is the root entity
     * @param ctx      current rule context
     * @return {@code true} when the rules should be applied
     */
    private static boolean shouldApplyRules(DslRuleType ruleType, boolean isRoot, RuleContext ctx) {
        if (ruleType != DslRuleType.deleteRule) {
            return true;
        }
        if (ctx.isDelete()) {
            return true;
        }
        return !isRoot && ctx.getOriginalValue() == null;
    }

    /**
     * Runs the traversal and validates the resulting context.
     *
     * <p>Errors collected in the context are thrown before the context is returned. When the
     * context requests it, the save operation is dismissed on the entity context. Error handling
     * distinguishes three cases:</p>
     * <ul>
     *   <li>{@link ResponseStatusException} is rethrown unchanged.</li>
     *   <li>{@link FrameworkException} is rethrown after any missing {@code ruleType},
     *       {@code entityId} and {@code repository} hints are added.</li>
     *   <li>Any other exception is wrapped in a {@link FrameworkException} carrying
     *       {@link InfrastructureExceptions#RULE_EXECUTION_ERROR} and the same hints.</li>
     * </ul>
     *
     * <p>The transaction save mode is reset to {@code false} in a {@code finally} block in every
     * case.</p>
     *
     * @param ectx   entity context of the operation
     * @param entity entity data being traversed
     * @return the resulting rule context
     * @throws ResponseStatusException if the traversal propagates one unchanged
     * @throws FrameworkException      if rule validation fails or an unexpected exception occurs
     */
    @Override
    public CoreRuleContext apply(EntityContext ectx, Map entity) {
        try {
            CoreRuleContext ctx = (CoreRuleContext) super.apply(ectx, entity);
            ctx.throwIfErrors();
            if (ctx.getDismissSave()) {
                ectx.dismissSave();
            }
            return ctx;
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (FrameworkException ex) {
            throw extendWithHints(ex, ectx);
        } catch (Exception ex) {
            throw wrapAsRuleExecutionError(ex, ectx);
        } finally {
            ectx.getTransactionContext().setSaveMode(false);
        }
    }

    /**
     * Adds context hints to an existing framework exception.
     *
     * <p>If the exception carries no hints, a new mutable map is assigned first. The
     * {@code ruleType} hint always uses the inherited {@code ruleType} value; the
     * {@code entityId} and {@code repository} hints are added only when available. The supplied
     * exception instance is returned unchanged apart from its hints.</p>
     *
     * @param ex   framework exception to extend
     * @param ectx entity context providing the entity id
     * @return the supplied exception, extended with hints
     */
    private FrameworkException extendWithHints(FrameworkException ex, EntityContext ectx) {
        // extending exception with context hints
        if (ex.getHints() == null || ex.getHints().isEmpty()) {
            ex.setHints(new HashMap<>());
        }
        ex.getHints().put("ruleType", getRuleType());
        if (ectx.getEntityId() != null) {
            ex.getHints().put("entityId", ectx.getEntityId());
        }
        if (repositoryName != null) {
            ex.getHints().put("repository", repositoryName);
        }
        return ex;
    }

    /**
     * Wraps an unexpected exception into a framework exception for rule execution failures.
     *
     * @param ex   unexpected exception
     * @param ectx entity context providing the entity id
     * @return a new {@link FrameworkException} with
     * {@link InfrastructureExceptions#RULE_EXECUTION_ERROR} and context hints
     */
    private FrameworkException wrapAsRuleExecutionError(Exception ex, EntityContext ectx) {
        Map<String, Object> hints = new HashMap<>();
        hints.put("ruleType", getRuleType());
        hints.put("repository", repositoryName);
        hints.put("entityId", ectx.getEntityId());
        return new FrameworkException(InfrastructureExceptions.RULE_EXECUTION_ERROR, hints, ex);
    }
}
